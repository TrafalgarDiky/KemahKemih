package com.kelompok2.kemahkemih.service;

import com.kelompok2.kemahkemih.dto.PengembalianForm;
import com.kelompok2.kemahkemih.model.Akun;
import com.kelompok2.kemahkemih.model.Barang;
import com.kelompok2.kemahkemih.model.DetailPenyewaan;
import com.kelompok2.kemahkemih.model.Pengembalian;
import com.kelompok2.kemahkemih.model.Penyewaan;
import com.kelompok2.kemahkemih.model.Staff;
import com.kelompok2.kemahkemih.repository.AkunRepository;
import com.kelompok2.kemahkemih.repository.PengembalianRepository;
import com.kelompok2.kemahkemih.repository.PenyewaanRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/*
 * Denda telat : hari terlambat x harga sewa per hari semua barang di pesanan
 * Denda rusak : jumlah denda tiap barang + biaya lain, diisi staff sesuai kondisi barang.
 *               rinciannya ditulis otomatis ke kolom keterangan_kerusakan
 */
@Service
public class PengembalianService {

    private static final String BELUM_BAYAR = "Belum Bayar";
    private static final String DICEK = "Menunggu Verifikasi";

    private final PengembalianRepository pengembalianRepository;
    private final PenyewaanRepository penyewaanRepository;
    private final PenyewaanService penyewaanService;
    private final KomplainService komplainService;
    private final AkunRepository akunRepository;
    private final FotoService fotoService;
    private final NotifikasiService notifikasiService;
    private final FormatRupiah formatRupiah;
    private final EntityManager entityManager;

    public PengembalianService(PengembalianRepository pengembalianRepository,
                               PenyewaanRepository penyewaanRepository,
                               PenyewaanService penyewaanService,
                               KomplainService komplainService,
                               AkunRepository akunRepository,
                               FotoService fotoService,
                               NotifikasiService notifikasiService,
                               FormatRupiah formatRupiah,
                               EntityManager entityManager) {
        this.pengembalianRepository = pengembalianRepository;
        this.penyewaanRepository = penyewaanRepository;
        this.penyewaanService = penyewaanService;
        this.komplainService = komplainService;
        this.akunRepository = akunRepository;
        this.fotoService = fotoService;
        this.notifikasiService = notifikasiService;
        this.formatRupiah = formatRupiah;
        this.entityManager = entityManager;
    }

    // barang yang masih di pelanggan, yang paling dulu harus kembali di atas
    public List<Penyewaan> belumKembali() {
        return penyewaanRepository.findByStatus("Disewa").stream()
                .sorted(Comparator.comparing(Penyewaan::getTglRencanaKembali))
                .toList();
    }

    // riwayat, bisa dicari lewat ID pengembalian, ID pesanan, atau nama pelanggan
    public List<Pengembalian> cari(String kataKunci, boolean hanyaBelumLunas) {
        String kunci = kataKunci.trim().toLowerCase();
        return pengembalianRepository.findAll().stream()
                .filter(k -> !hanyaBelumLunas || BELUM_BAYAR.equals(k.getStatusBayarDenda())
                        || DICEK.equals(k.getStatusBayarDenda()))
                .filter(k -> k.getIdPengembalian().toLowerCase().contains(kunci)
                        || k.getPenyewaan().getIdPenyewaan().toLowerCase().contains(kunci)
                        || k.getPenyewaan().getPelanggan().getNamaPelanggan().toLowerCase().contains(kunci))
                .sorted(Comparator.comparing(Pengembalian::getTglKembali)
                        .thenComparing(k -> nomor(k.getIdPengembalian())).reversed())
                .toList();
    }

    public Optional<Pengembalian> ambil(String id) {
        return pengembalianRepository.findById(id);
    }

    // sisa hari sampai harus kembali. minus = sudah terlambat
    public long sisaHari(Penyewaan p) {
        return ChronoUnit.DAYS.between(LocalDate.now(), p.getTglRencanaKembali());
    }

    // harga sewa semua barang untuk satu hari, dasar hitungan denda telat
    public long sewaPerHari(Penyewaan p) {
        return p.getDetails().stream().mapToLong(d -> (long) d.getJumlah() * d.getHargaPerHari()).sum();
    }

    public record PerkiraanDenda(long hari, long denda) {}

    // denda telat sampai hari ini untuk barang yang belum kembali. null = tidak telat
    public PerkiraanDenda perkiraanDenda(Penyewaan p) {
        long hari = -sisaHari(p);
        if (!"Disewa".equals(p.getStatus()) || hari <= 0) return null;
        return new PerkiraanDenda(hari, hari * sewaPerHari(p));
    }

    // kosong kalau barang pesanan ini belum kembali
    public Optional<Pengembalian> dariPesanan(Penyewaan p) {
        return pengembalianRepository.findByPenyewaanIdPenyewaan(p.getIdPenyewaan());
    }

    // pengembalian, status pesanan, dan stok tersimpan bersamaan, atau tidak sama sekali
    @Transactional
    public String catat(PengembalianForm form, String usernameStaff) {
        Penyewaan p = penyewaanService.selesaikan(form.getIdPenyewaan(), form.getHilang(), usernameStaff);
        komplainService.pastikanTidakAdaPenggantiDiantar(p);

        Pengembalian k = new Pengembalian();
        k.setPenyewaan(p);
        k.setStaff(cariStaff(usernameStaff));
        isi(k, form);
        k.setIdPengembalian(buatIdBaru());
        entityManager.persist(k);
        return k.getIdPengembalian();
    }

    // ================= MENGUBAH DENDA =================

    // setelah bukti dikirim atau dendanya lunas, angkanya tidak boleh berubah lagi.
    // unitHilang kosong = dicatat sebelum rincian per barang disimpan, jadi formnya tidak bisa diisi ulang
    public boolean bisaDiubah(Pengembalian k) {
        return (k.getStatusBayarDenda() == null || BELUM_BAYAR.equals(k.getStatusBayarDenda()))
                && k.getPenyewaan().getDetails().stream().allMatch(d -> d.getUnitHilang() != null);
    }

    // mengisi form dengan data yang sudah tersimpan. angka 0 dikosongkan supaya mudah diisi
    public PengembalianForm formUbah(Pengembalian k) {
        PengembalianForm form = new PengembalianForm();
        form.setIdPenyewaan(k.getPenyewaan().getIdPenyewaan());
        form.setTglKembali(k.getTglKembali());
        for (DetailPenyewaan d : k.getPenyewaan().getDetails()) {
            String id = d.getBarang().getIdBarang();
            form.getHilang().put(id, kosongkanNol(d.getUnitHilang()));
            form.getDenda().put(id, kosongkanNol(d.getDenda()));
            form.getCatatan().put(id, d.getCatatanKembali());
        }
        form.setDendaLain(kosongkanNol(k.getBiayaLain()));
        form.setKeteranganLain(k.getKeteranganBiayaLain());
        if (k.getMetodeBayarDenda() != null) form.setMetodeBayarDenda(k.getMetodeBayarDenda());
        return form;
    }

    @Transactional
    public void ubah(String id, PengembalianForm form) {
        Pengembalian k = kunci(id);
        List<DetailPenyewaan> details = k.getPenyewaan().getDetails();
        details.forEach(d -> entityManager.refresh(d, LockModeType.PESSIMISTIC_WRITE)); // data terbaru, bukan salinan lama
        pastikan(bisaDiubah(k), "Denda ini sudah tidak bisa diubah");

        // stok dikoreksi sebesar selisihnya: hilang 1 diubah menjadi 0 = stok bertambah 1
        details.stream().sorted(Comparator.comparing(d -> d.getBarang().getIdBarang())).forEach(d -> {
            Barang barang = d.getBarang();
            int hilang = angka(form.getHilang().get(barang.getIdBarang()));
            pastikan(hilang >= 0 && hilang <= d.getJumlah(),
                    "Unit hilang " + barang.getNamaBarang() + " harus antara 0 dan " + d.getJumlah());
            int selisih = d.getUnitHilang() - hilang;
            if (selisih == 0) return;
            entityManager.refresh(barang, LockModeType.PESSIMISTIC_WRITE);
            pastikan(barang.getStok() + selisih >= 0, "Stok " + barang.getNamaBarang() + " tinggal " + barang.getStok()
                    + " karena sudah disewa lagi, jadi unit hilangnya tidak bisa ditambah");
            barang.setStok(barang.getStok() + selisih);
        });
        isi(k, form);
    }

    // dipakai saat mencatat maupun mengubah, jadi hitungannya selalu sama
    private void isi(Pengembalian k, PengembalianForm form) {
        Penyewaan p = k.getPenyewaan();
        int hariTerlambat = (int) Math.max(0,
                ChronoUnit.DAYS.between(p.getTglRencanaKembali(), form.getTglKembali()));
        long dendaTelat = hariTerlambat * sewaPerHari(p);
        long dendaRusak = dendaRusak(p, form);
        long total = dendaTelat + dendaRusak;
        pastikan(total <= Integer.MAX_VALUE, "Total denda terlalu besar");

        for (DetailPenyewaan d : p.getDetails()) {
            String id = d.getBarang().getIdBarang();
            d.setUnitHilang(angka(form.getHilang().get(id)));
            d.setDenda(angka(form.getDenda().get(id)));
            d.setCatatanKembali(rapikan(form.getCatatan().get(id)));
        }
        k.setBiayaLain(angka(form.getDendaLain()));
        k.setKeteranganBiayaLain(rapikan(form.getKeteranganLain()));

        k.setTglKembali(form.getTglKembali());
        k.setHariTerlambat(hariTerlambat);
        k.setDendaKeterlambatan((int) dendaTelat);
        k.setKeteranganKerusakan(susunKeterangan(p, form));
        k.setDendaKerusakan((int) dendaRusak);
        k.setTotalDenda((int) total);
        // tanpa denda: metode dan status bayar dibiarkan kosong
        k.setStatusBayarDenda(total > 0 ? BELUM_BAYAR : null);
        k.setMetodeBayarDenda(total > 0 ? form.getMetodeBayarDenda() : null);
    }

    // ================= PEMBAYARAN DENDA =================
    // Belum Bayar -> (Menunggu Verifikasi, kalau pelanggan mengirim bukti) -> Lunas

    // yang ditampilkan ke pelanggan: bayar / toko / dicek / lunas, atau teks kosong kalau tidak ada denda
    public String tahapDenda(Pengembalian k) {
        if (k == null || k.getStatusBayarDenda() == null) return "";
        if ("Lunas".equals(k.getStatusBayarDenda())) return "lunas";
        if (DICEK.equals(k.getStatusBayarDenda())) return "dicek";
        return "Transfer".equals(k.getMetodeBayarDenda()) || "QRIS".equals(k.getMetodeBayarDenda()) ? "bayar" : "toko";
    }

    // denda orang lain dianggap tidak ada, walaupun ID pesanannya ditebak lewat URL
    public Optional<Pengembalian> dendaMilik(String idPenyewaan, String usernamePelanggan) {
        return penyewaanService.ambilMilik(idPenyewaan, usernamePelanggan)
                .flatMap(p -> pengembalianRepository.findByPenyewaanIdPenyewaan(p.getIdPenyewaan()))
                .filter(k -> k.getTotalDenda() > 0);
    }

    @Transactional
    public void kirimBukti(String idPenyewaan, MultipartFile file, String totalDilihat, String usernamePelanggan) {
        String id = dendaMilik(idPenyewaan, usernamePelanggan)
                .orElseThrow(() -> new PesananException("Denda tidak ditemukan")).getIdPengembalian();
        Pengembalian k = kunci(id);
        pastikan("bayar".equals(tahapDenda(k)), "Denda ini tidak menunggu bukti pembayaran");
        pastikan(String.valueOf(k.getTotalDenda()).equals(totalDilihat),
                "Total denda baru saja berubah. Periksa lagi totalnya sebelum mengirim bukti");

        String namaFile = fotoService.simpanBukti(file, k.getIdPengembalian());
        try {
            k.setBuktiBayarDenda(namaFile);
            k.setStatusBayarDenda(DICEK);
            notifikasiService.buktiDenda(k);
            entityManager.flush();
        } catch (RuntimeException e) {
            fotoService.hapusBukti(namaFile); // data gagal tersimpan, jadi filenya tidak ditinggalkan
            throw e;
        }
    }

    @Transactional
    public void ubahMetode(String id, String metode) {
        Pengembalian k = kunci(id);
        pastikan(BELUM_BAYAR.equals(k.getStatusBayarDenda()), "Metode bayar hanya bisa diubah sebelum dendanya dibayar");
        pastikan(List.of("Cash", "Transfer", "QRIS").contains(metode), "Metode bayar tidak dikenal");
        k.setMetodeBayarDenda(metode);
    }

    // dipakai untuk bukti yang benar maupun denda yang dibayar langsung di toko
    @Transactional
    public void terimaDenda(String id) {
        Pengembalian k = kunci(id);
        pastikan(BELUM_BAYAR.equals(k.getStatusBayarDenda()) || DICEK.equals(k.getStatusBayarDenda()),
                "Tidak ada denda yang perlu dibayar");
        if (k.getMetodeBayarDenda() == null) k.setMetodeBayarDenda("Cash"); // data lama belum punya metode
        k.setStatusBayarDenda("Lunas");
    }

    @Transactional
    public void tolakBukti(String id) {
        Pengembalian k = kunci(id);
        pastikan(DICEK.equals(k.getStatusBayarDenda()), "Tidak ada bukti bayar yang perlu dicek");
        String buktiLama = k.getBuktiBayarDenda();
        k.setStatusBayarDenda(BELUM_BAYAR);
        k.setBuktiBayarDenda(null);
        entityManager.flush(); // pastikan database menerima perubahan sebelum file dihapus
        fotoService.hapusBukti(buktiLama);
    }

    // ================= PEMBANTU =================

    // ambil data terbaru dan kunci barisnya, supaya klik dua kali tidak diproses dua kali
    private Pengembalian kunci(String id) {
        Pengembalian k = entityManager.find(Pengembalian.class, id);
        if (k == null) throw new PesananException("Pengembalian tidak ditemukan");
        entityManager.refresh(k, LockModeType.PESSIMISTIC_WRITE);
        return k;
    }

    private void pastikan(boolean syarat, String pesan) {
        if (!syarat) throw new PesananException(pesan);
    }

    private Integer kosongkanNol(Integer nilai) {
        return nilai == null || nilai == 0 ? null : nilai;
    }

    private String rapikan(String teks) {
        return teks == null || teks.isBlank() ? null : teks.trim();
    }

    // hanya barang yang benar-benar ada di pesanan ini yang dihitung
    private long dendaRusak(Penyewaan p, PengembalianForm form) {
        long jumlah = angka(form.getDendaLain());
        for (DetailPenyewaan d : p.getDetails()) {
            jumlah += angka(form.getDenda().get(d.getBarang().getIdBarang()));
        }
        return jumlah;
    }

    // satu baris per barang yang bermasalah, contoh:
    // "Tenda Dome: 1 unit tidak kembali ke stok, denda Rp 150.000. Frame patah"
    private String susunKeterangan(Penyewaan p, PengembalianForm form) {
        List<String> baris = new ArrayList<>();
        for (DetailPenyewaan d : p.getDetails()) {
            String id = d.getBarang().getIdBarang();
            int hilang = angka(form.getHilang().get(id));
            tambahBaris(baris, d.getBarang().getNamaBarang(),
                    hilang > 0 ? hilang + " unit tidak kembali ke stok" : "",
                    angka(form.getDenda().get(id)), form.getCatatan().get(id));
        }
        tambahBaris(baris, "Biaya lain", "", angka(form.getDendaLain()), form.getKeteranganLain());
        return baris.isEmpty() ? null : String.join("\n", baris);
    }

    private void tambahBaris(List<String> baris, String nama, String unit, int denda, String catatan) {
        List<String> angka = new ArrayList<>();
        if (!unit.isEmpty()) angka.add(unit);
        if (denda > 0) angka.add("denda " + formatRupiah.tulis(denda));

        List<String> isi = new ArrayList<>();
        if (!angka.isEmpty()) isi.add(String.join(", ", angka));
        if (catatan != null && !catatan.isBlank()) isi.add(catatan.trim());
        if (!isi.isEmpty()) baris.add(nama + ": " + String.join(". ", isi));
    }

    private int angka(Integer isian) {
        return isian == null ? 0 : isian;
    }

    private Staff cariStaff(String username) {
        return akunRepository.findByUsername(username).map(Akun::getStaff)
                .orElseThrow(() -> new PesananException("Akun ini tidak terhubung ke data staff"));
    }

    // nomor terbesar + 1, contoh: KB004 -> KB005
    private String buatIdBaru() {
        int terbesar = pengembalianRepository.findAll().stream()
                .mapToInt(k -> nomor(k.getIdPengembalian()))
                .max()
                .orElse(0);
        return String.format("KB%03d", terbesar + 1);
    }

    private int nomor(String id) {
        return id.matches("KB\\d{1,8}") ? Integer.parseInt(id.substring(2)) : 0;
    }
}
