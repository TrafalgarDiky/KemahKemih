package com.kelompok2.kemahkemih.service;

import com.kelompok2.kemahkemih.dto.ItemKomplain;
import com.kelompok2.kemahkemih.dto.KomplainForm;
import com.kelompok2.kemahkemih.service.BerandaPelangganService.Langkah;
import com.kelompok2.kemahkemih.model.Akun;
import com.kelompok2.kemahkemih.model.Barang;
import com.kelompok2.kemahkemih.model.DetailPenyewaan;
import com.kelompok2.kemahkemih.model.Komplain;
import com.kelompok2.kemahkemih.model.Penyewaan;
import com.kelompok2.kemahkemih.repository.AkunRepository;
import com.kelompok2.kemahkemih.repository.KomplainRepository;
import com.kelompok2.kemahkemih.repository.PenyewaanRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/*
 * Alur status: Baru -> Diproses -> Pengganti Diantar -> Selesai
 * Pengganti Diantar dilewati kalau barangnya tidak perlu diganti.
 * Komplain yang selesai bisa dibuka lagi kalau masalahnya belum beres.
 */
@Service
public class KomplainService {

    public static final List<String> STATUS = List.of("Baru", "Diproses", "Pengganti Diantar", "Selesai");

    private static final String SALAH_KIRIM = "Salah kirim";
    public static final List<String> PENYEBAB = List.of("Rusak sejak diterima", SALAH_KIRIM, "Rusak karena pelanggan");

    private static final int MAKS_TANGGAPAN = 1000;

    private final KomplainRepository komplainRepository;
    private final PenyewaanRepository penyewaanRepository;
    private final AkunRepository akunRepository;
    private final PenyewaanService penyewaanService;
    private final FotoService fotoService;
    private final NotifikasiService notifikasiService;
    private final EntityManager entityManager;

    public KomplainService(KomplainRepository komplainRepository,
                           PenyewaanRepository penyewaanRepository,
                           AkunRepository akunRepository,
                           PenyewaanService penyewaanService,
                           FotoService fotoService,
                           NotifikasiService notifikasiService,
                           EntityManager entityManager) {
        this.komplainRepository = komplainRepository;
        this.penyewaanRepository = penyewaanRepository;
        this.akunRepository = akunRepository;
        this.penyewaanService = penyewaanService;
        this.fotoService = fotoService;
        this.notifikasiService = notifikasiService;
        this.entityManager = entityManager;
    }

    // cari lewat ID komplain, ID pesanan, atau nama pelanggan, terbaru di atas
    public List<Komplain> cari(String kataKunci, String status) {
        String kunci = kataKunci.trim().toLowerCase();
        return komplainRepository.findAll().stream()
                .filter(k -> status.isEmpty() || status.equals(k.getStatus()))
                .filter(k -> k.getIdKomplain().toLowerCase().contains(kunci)
                        || k.getPenyewaan().getIdPenyewaan().toLowerCase().contains(kunci)
                        || k.getPenyewaan().getPelanggan().getNamaPelanggan().toLowerCase().contains(kunci))
                .sorted(terbaruDulu())
                .toList();
    }

    // semua komplain dari satu pesanan; datanya di database tetap satu baris per barang
    public record KelompokKomplain(Penyewaan penyewaan, List<Komplain> daftar) {

        // status yang ada di kelompok ini tanpa pengulangan, urut sesuai alurnya
        public List<String> status() {
            return STATUS.stream()
                    .filter(s -> daftar.stream().anyMatch(k -> s.equals(k.getStatus())))
                    .toList();
        }
    }

    // LinkedHashMap menjaga urutan, jadi pesanan dengan komplain terbaru tetap di atas
    public List<KelompokKomplain> perPesanan(List<Komplain> daftar) {
        Map<String, KelompokKomplain> kelompok = new LinkedHashMap<>();
        for (Komplain k : daftar) {
            kelompok.computeIfAbsent(k.getPenyewaan().getIdPenyewaan(),
                    id -> new KelompokKomplain(k.getPenyewaan(), new ArrayList<>())).daftar().add(k);
        }
        return List.copyOf(kelompok.values());
    }

    private Comparator<Komplain> terbaruDulu() {
        return Comparator.comparing(Komplain::getTglKomplain)
                .thenComparing(k -> nomor(k.getIdKomplain())).reversed();
    }

    public Optional<Komplain> ambil(String id) {
        return komplainRepository.findById(id);
    }

    // pesanan yang bisa dikomplain: semua kecuali yang dibatalkan
    public List<Penyewaan> pilihanPesanan() {
        return penyewaanRepository.findAll(Sort.by("tglPesan").descending()).stream()
                .filter(this::bisaDikomplain)
                .toList();
    }

    /*
     * Satu barang = satu komplain dengan nomor sendiri, karena penanganan tiap barang bisa berbeda.
     * Semuanya dalam satu transaksi: kalau salah satu gagal, tidak ada yang tersimpan.
     * Hasilnya nomor komplain yang dibuat, contoh: [KP005, KP006]
     */
    @Transactional
    public List<String> buat(KomplainForm form) {
        Penyewaan p = penyewaanRepository.findById(form.getIdPenyewaan())
                .filter(this::bisaDikomplain)
                .orElseThrow(() -> new PesananException("Pesanan itu tidak bisa dikomplain"));

        List<String> nomorBaru = new ArrayList<>();
        List<String> fotoTersimpan = new ArrayList<>();
        try {
            form.getItem().forEach((idBarang, item) -> {
                Komplain k = isiKomplain(p, idBarang, item);
                if (fotoService.adaFile(item.getFoto())) {
                    k.setFotoBukti(fotoService.simpanBukti(item.getFoto(), k.getIdKomplain()));
                    fotoTersimpan.add(k.getFotoBukti());
                }
                entityManager.persist(k);
                entityManager.flush(); // supaya nomor komplain berikutnya melanjutkan yang ini
                nomorBaru.add(k.getIdKomplain());
            });
            return nomorBaru;
        } catch (RuntimeException e) {
            fotoTersimpan.forEach(fotoService::hapusBukti); // data gagal tersimpan, jadi fotonya tidak ditinggalkan
            if (e instanceof ConstraintViolationException) {
                // diubah ke jenis error Spring, yang ditangkap controller untuk meminta pengguna mencoba lagi
                throw new DataIntegrityViolationException("Nomor komplain sudah dipakai", e);
            }
            throw e;
        }
    }

    private Komplain isiKomplain(Penyewaan p, String idBarang, ItemKomplain item) {
        Komplain k = new Komplain();
        k.setPenyewaan(p);
        k.setTglKomplain(LocalDate.now());
        k.setIsiKomplain(item.getIsi().trim());
        k.setStatus("Baru");
        if (!KomplainForm.LAINNYA.equals(idBarang)) {
            DetailPenyewaan d = detail(p, idBarang);
            pastikan(item.getJumlah() <= d.getJumlah(),
                    d.getBarang().getNamaBarang() + " di pesanan ini hanya " + d.getJumlah() + " unit");
            k.setBarang(d.getBarang());
            k.setJumlah(item.getJumlah());
        }
        k.setIdKomplain(buatIdBaru());
        return k;
    }

    // foto dicek terpisah karena wajib atau tidaknya tergantung pengirim dan pilihan barangnya
    public void cekFoto(KomplainForm form, boolean wajib, BindingResult result) {
        form.getItem().forEach((idBarang, item) -> {
            String error = fotoService.cekFoto(item.getFoto());
            if (wajib && !KomplainForm.LAINNYA.equals(idBarang) && !fotoService.adaFile(item.getFoto())) {
                error = "Pilih foto barang yang bermasalah";
            }
            if (error != null) result.rejectValue("item[" + idBarang + "].foto", "salah", error);
        });
    }

    // barangnya harus benar-benar ada di pesanan itu
    private DetailPenyewaan detail(Penyewaan p, String idBarang) {
        return p.getDetails().stream()
                .filter(d -> d.getBarang().getIdBarang().equals(idBarang))
                .findFirst()
                .orElseThrow(() -> new PesananException("Barang itu tidak ada di pesanan ini"));
    }

    // ================= KHUSUS PELANGGAN: HANYA DATA MILIKNYA SENDIRI =================

    public List<Komplain> komplainMilik(String username) {
        String noKtp = penyewaanService.pelangganLogin(username).getNoKtp();
        return komplainRepository.findAll().stream()
                .filter(k -> milik(k.getPenyewaan(), noKtp))
                .sorted(terbaruDulu())
                .toList();
    }

    // komplain orang lain dianggap tidak ada, walaupun ID-nya ditebak lewat URL
    public Optional<Komplain> ambilMilik(String id, String username) {
        String noKtp = penyewaanService.pelangganLogin(username).getNoKtp();
        return ambil(id).filter(k -> milik(k.getPenyewaan(), noKtp));
    }

    public List<Penyewaan> pilihanPesananMilik(String username) {
        String noKtp = penyewaanService.pelangganLogin(username).getNoKtp();
        return pilihanPesanan().stream().filter(p -> milik(p, noKtp)).toList();
    }

    @Transactional
    public List<String> buatMilik(KomplainForm form, String username) {
        Penyewaan p = penyewaanService.ambilMilik(form.getIdPenyewaan(), username)
                .orElseThrow(() -> new PesananException("Pesanan tidak ditemukan"));
        List<String> nomorBaru = buat(form);
        notifikasiService.komplainBaru(p, nomorBaru.size());
        return nomorBaru;
    }

    private boolean milik(Penyewaan p, String noKtp) {
        return p.getPelanggan().getNoKtp().equals(noKtp);
    }

    // ================= TANGGAPAN STAFF =================

    // menyimpan tanggapan sekaligus memindahkan status ke Diproses atau Selesai
    @Transactional
    public void tanggapi(String id, String tanggapan, String statusBaru, String usernameStaff) {
        String isi = rapikan(tanggapan);
        pastikan("Diproses".equals(statusBaru) || "Selesai".equals(statusBaru), "Status tidak dikenal");
        pastikan(!"Selesai".equals(statusBaru) || !isi.isEmpty(), "Isi tanggapan dulu sebelum komplain diselesaikan");

        Komplain k = kunci(id);
        pastikan(!"Selesai".equals(k.getStatus()), "Komplain ini sudah selesai");
        k.setTanggapan(isi.isEmpty() ? null : isi);
        // menyimpan tanggapan saat pengganti sedang diantar tidak memundurkan statusnya
        boolean tetapDiantar = "Pengganti Diantar".equals(k.getStatus()) && "Diproses".equals(statusBaru);
        if (!tetapDiantar) k.setStatus(statusBaru);
        catatStaff(k, usernameStaff);
    }

    private String rapikan(String tanggapan) {
        String isi = tanggapan.replace("\r\n", "\n").trim();
        pastikan(isi.length() <= MAKS_TANGGAPAN, "Tanggapan maksimal " + MAKS_TANGGAPAN + " karakter");
        return isi;
    }

    // garis progres di halaman detail. langkah pengganti tidak ada kalau komplainnya selesai tanpa penggantian
    public List<Langkah> langkah(Komplain k) {
        boolean selesai = "Selesai".equals(k.getStatus());
        boolean diantar = "Pengganti Diantar".equals(k.getStatus());
        boolean sudahDikirim = k.getPenyebab() != null;

        List<Langkah> langkah = new ArrayList<>();
        langkah.add(new Langkah("Diajukan", "selesai"));
        langkah.add(new Langkah("Diproses", selesai || diantar ? "selesai" : ("Diproses".equals(k.getStatus()) ? "aktif" : "belum")));
        if (sudahDikirim || (k.getBarang() != null && !selesai)) {
            langkah.add(new Langkah("Pengganti diantar", diantar ? "aktif" : (sudahDikirim ? "selesai" : "belum")));
        }
        langkah.add(new Langkah("Selesai", selesai ? "selesai" : "belum"));
        return langkah;
    }

    // ================= BARANG PENGGANTI =================

    // penyebab terisi = penggantinya sudah pernah dikirim, jadi tidak bisa dikirim dua kali
    public boolean bisaKirimPengganti(Komplain k) {
        return k.getBarang() != null && k.getPenyebab() == null
                && ("Baru".equals(k.getStatus()) || "Diproses".equals(k.getStatus()))
                && "Disewa".equals(k.getPenyewaan().getStatus());
    }

    /*
     * Rusak       : stok berkurang, karena barang yang rusak belum bisa disewakan lagi
     * Salah kirim : stok tetap, karena barangnya hanya ditukar
     */
    @Transactional
    public void kirimPengganti(String id, String tanggapan, String penyebab, int jumlah, String usernameStaff) {
        String isi = rapikan(tanggapan);
        pastikan(PENYEBAB.contains(penyebab), "Pilih penyebab masalahnya dulu");

        // pesanan dikunci lebih dulu, supaya tidak bersamaan dengan pencatatan pengembalian
        Penyewaan p = ambil(id).orElseThrow(() -> new PesananException("Komplain tidak ditemukan")).getPenyewaan();
        entityManager.refresh(p, LockModeType.PESSIMISTIC_WRITE);
        Komplain k = kunci(id);
        pastikan(bisaKirimPengganti(k), "Pengganti untuk komplain ini tidak bisa dikirim");

        int disewa = detail(p, k.getBarang().getIdBarang()).getJumlah();
        pastikan(jumlah >= 1 && jumlah <= disewa, "Jumlah pengganti harus antara 1 dan " + disewa);
        if (!SALAH_KIRIM.equals(penyebab)) {
            Barang barang = k.getBarang();
            entityManager.refresh(barang, LockModeType.PESSIMISTIC_WRITE);
            pastikan(barang.getStok() >= jumlah,
                    "Stok " + barang.getNamaBarang() + " tinggal " + barang.getStok() + ". Tawarkan solusi lain lewat tanggapan");
            barang.setStok(barang.getStok() - jumlah);
        }

        if (!isi.isEmpty()) k.setTanggapan(isi);
        k.setPenyebab(penyebab);
        k.setJumlah(jumlah);
        k.setStatus("Pengganti Diantar");
        catatStaff(k, usernameStaff);
    }

    // komplain pesanan ini yang belum selesai, untuk diingatkan saat mencatat pengembalian
    public List<Komplain> belumSelesai(Penyewaan p) {
        return komplainRepository.findAll().stream()
                .filter(k -> !"Selesai".equals(k.getStatus()))
                .filter(k -> k.getPenyewaan().getIdPenyewaan().equals(p.getIdPenyewaan()))
                .sorted(terbaruDulu())
                .toList();
    }

    // barang di pesanan ini yang sudah diganti, untuk diingatkan saat mencatat pengembalian
    public List<Komplain> penggantian(Penyewaan p) {
        return komplainRepository.findAll().stream()
                .filter(k -> k.getPenyebab() != null)
                .filter(k -> k.getPenyewaan().getIdPenyewaan().equals(p.getIdPenyewaan()))
                .sorted(terbaruDulu())
                .toList();
    }

    // barang belum boleh dicatat kembali selama penggantinya masih di jalan
    public void pastikanTidakAdaPenggantiDiantar(Penyewaan p) {
        List<Komplain> diantar = entityManager
                .createQuery("select k from Komplain k where k.penyewaan = :p and k.status = 'Pengganti Diantar'", Komplain.class)
                .setParameter("p", p)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE) // membaca data terbaru, bukan salinan lama
                .getResultList();
        pastikan(diantar.isEmpty(), "Pengganti untuk pesanan ini masih diantar. Selesaikan komplainnya dulu");
    }

    @Transactional
    public void bukaLagi(String id, String usernameStaff) {
        Komplain k = kunci(id);
        pastikan("Selesai".equals(k.getStatus()), "Komplain ini belum selesai");
        k.setStatus("Diproses");
        catatStaff(k, usernameStaff);
    }

    private boolean bisaDikomplain(Penyewaan p) {
        return !"Dibatalkan".equals(p.getStatus());
    }

    // staff yang terakhir menangani
    private void catatStaff(Komplain k, String username) {
        akunRepository.findByUsername(username).map(Akun::getStaff).ifPresent(k::setStaff);
    }

    // ambil data terbaru dan kunci barisnya, supaya dua staff tidak mengubah bersamaan
    private Komplain kunci(String id) {
        Komplain k = entityManager.find(Komplain.class, id);
        if (k == null) throw new PesananException("Komplain tidak ditemukan");
        entityManager.refresh(k, LockModeType.PESSIMISTIC_WRITE);
        return k;
    }

    private void pastikan(boolean syarat, String pesan) {
        if (!syarat) throw new PesananException(pesan);
    }

    // nomor terbesar + 1, contoh: KP002 -> KP003
    private String buatIdBaru() {
        int terbesar = komplainRepository.findAll().stream()
                .mapToInt(k -> nomor(k.getIdKomplain()))
                .max()
                .orElse(0);
        return String.format("KP%03d", terbesar + 1);
    }

    private int nomor(String id) {
        return id.matches("KP\\d{1,8}") ? Integer.parseInt(id.substring(2)) : 0;
    }
}
