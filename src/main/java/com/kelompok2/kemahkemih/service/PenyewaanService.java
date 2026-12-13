package com.kelompok2.kemahkemih.service;

import com.kelompok2.kemahkemih.dto.PenyewaanForm;
import com.kelompok2.kemahkemih.dto.PesanForm;
import com.kelompok2.kemahkemih.model.Akun;
import com.kelompok2.kemahkemih.model.Barang;
import com.kelompok2.kemahkemih.model.DetailPenyewaan;
import com.kelompok2.kemahkemih.model.Pelanggan;
import com.kelompok2.kemahkemih.model.Penyewaan;
import com.kelompok2.kemahkemih.model.Staff;
import com.kelompok2.kemahkemih.repository.AkunRepository;
import com.kelompok2.kemahkemih.repository.PelangganRepository;
import com.kelompok2.kemahkemih.repository.PenyewaanRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/*
 * Alur status : Menunggu Pembayaran -> Dipesan -> (Diantar) -> Disewa -> Selesai
 * Stok        : berkurang saat pesanan dibuat, kembali saat dibatalkan atau dikembalikan
 */
@Service
public class PenyewaanService {

    public static final List<String> STATUS = List.of(
            "Menunggu Pembayaran", "Dipesan", "Diantar", "Disewa", "Selesai", "Dibatalkan");

    // aturan layanan antar, cukup diubah di sini. ongkir = (jarak - GRATIS_KM) x TARIF_PER_KM
    private static final int TARIF_PER_KM = 5000;
    private static final int GRATIS_KM = 2;
    private static final int MINIMAL_ANTAR = 10; // unit barang

    private final PenyewaanRepository penyewaanRepository;
    private final PelangganRepository pelangganRepository;
    private final AkunRepository akunRepository;
    private final FotoService fotoService;
    private final NotifikasiService notifikasiService;
    private final EntityManager entityManager;

    public PenyewaanService(PenyewaanRepository penyewaanRepository,
                            PelangganRepository pelangganRepository,
                            AkunRepository akunRepository,
                            FotoService fotoService,
                            NotifikasiService notifikasiService,
                            EntityManager entityManager) {
        this.penyewaanRepository = penyewaanRepository;
        this.pelangganRepository = pelangganRepository;
        this.akunRepository = akunRepository;
        this.fotoService = fotoService;
        this.notifikasiService = notifikasiService;
        this.entityManager = entityManager;
    }

    // cari berdasarkan ID pesanan atau nama pelanggan, terbaru di atas
    public List<Penyewaan> cari(String kataKunci, String status) {
        String kunci = kataKunci.trim().toLowerCase();
        return penyewaanRepository.findAll(Sort.by("tglPesan").descending()).stream()
                .filter(p -> status.isEmpty() || status.equals(p.getStatus()))
                .filter(p -> p.getIdPenyewaan().toLowerCase().contains(kunci)
                        || p.getPelanggan().getNamaPelanggan().toLowerCase().contains(kunci))
                .toList();
    }

    public Optional<Penyewaan> ambil(String id) {
        return penyewaanRepository.findById(id);
    }

    // ================= MEMBUAT PESANAN DI TOKO =================

    @Transactional // pesanan, detail, dan stok tersimpan bersamaan, atau tidak sama sekali
    public String buatDiToko(PenyewaanForm form, String usernameStaff) {
        Pelanggan pelanggan = pelangganRepository.findById(form.getNoKtp())
                .orElseThrow(() -> new PesananException("Pelanggan tidak ditemukan"));
        Penyewaan p = siapkan(form, pelanggan, "Toko");
        p.setStaff(cariStaff(usernameStaff));
        p.setOngkir(form.diantar() && form.getOngkir() != null ? form.getOngkir() : 0);
        if (form.isSudahBayar()) {
            p.setStatusBayar("Lunas");
            p.setTglBayar(LocalDateTime.now());
            p.setStatus("Dipesan");
        }
        return simpan(p, form);
    }

    // ================= MEMBUAT PESANAN ONLINE =================

    // ongkir masih 0 dan staff masih kosong, keduanya diisi saat staff memproses pesanan
    @Transactional
    public String buatOnline(PesanForm form, String usernamePelanggan) {
        pastikan(!form.diantar() || form.totalUnit() >= MINIMAL_ANTAR,
                "Minimal " + MINIMAL_ANTAR + " barang untuk diantar");
        Penyewaan p = siapkan(form, pelangganLogin(usernamePelanggan), "Online");
        String id = simpan(p, form);
        notifikasiService.pesananBaru(p);
        return id;
    }

    // ================= DIPAKAI PESANAN TOKO DAN ONLINE =================

    private Penyewaan siapkan(PesanForm form, Pelanggan pelanggan, String sumber) {
        Penyewaan p = new Penyewaan();
        p.setPelanggan(pelanggan);
        p.setTglPesan(LocalDateTime.now());
        p.setSumberPesanan(sumber);
        p.setCaraTerima(form.getCaraTerima());
        p.setAlamatAntar(form.diantar() ? form.getAlamatAntar().trim() : null);
        p.setTglSewa(form.getTglSewa());
        p.setTglRencanaKembali(form.getTglKembali());
        // tanggal awal dan akhir sama-sama dihitung: 18-20 Des = 3 hari
        p.setLamaSewa((int) ChronoUnit.DAYS.between(form.getTglSewa(), form.getTglKembali()) + 1);
        p.setMetodeBayar(form.getMetodeBayar());
        p.setStatusBayar("Belum Bayar");
        // cash boleh dibayar saat barang diserahkan, transfer / QRIS ditunggu dulu
        p.setStatus("Cash".equals(form.getMetodeBayar()) ? "Dipesan" : "Menunggu Pembayaran");
        return p;
    }

    private String simpan(Penyewaan p, PesanForm form) {
        long subtotalSewa = tambahBarang(p, form.getJumlah());
        long total = subtotalSewa + p.getOngkir();
        if (total > Integer.MAX_VALUE) throw new PesananException("Total biaya terlalu besar");
        p.setSubtotalSewa((int) subtotalSewa);
        p.setTotalBiaya((int) total);

        p.setIdPenyewaan(buatIdBaru());
        try {
            entityManager.persist(p); // persist: gagal kalau ID sudah dipakai, jadi tidak menimpa pesanan lain
            entityManager.flush();
        } catch (ConstraintViolationException e) {
            // diubah ke jenis error Spring, yang ditangkap controller untuk meminta pengguna mencoba lagi
            throw new DataIntegrityViolationException("Nomor pesanan sudah dipakai", e);
        }
        return p.getIdPenyewaan();
    }

    // memasukkan barang ke pesanan sekaligus mengurangi stok. hasilnya subtotal sewa
    private long tambahBarang(Penyewaan p, Map<String, Integer> jumlahPerBarang) {
        long subtotalSewa = 0;

        // TreeMap = diproses urut id, supaya dua pesanan bersamaan tidak saling mengunci
        for (Map.Entry<String, Integer> isi : new TreeMap<>(jumlahPerBarang).entrySet()) {
            Integer jumlah = isi.getValue();
            if (jumlah == null || jumlah == 0) continue;
            if (jumlah < 0) throw new PesananException("Jumlah barang tidak boleh minus");

            Barang barang = entityManager.find(Barang.class, isi.getKey());
            if (barang == null) throw new PesananException("Barang tidak ditemukan");
            // baris barang dikunci dulu supaya stok tidak diambil dua pesanan sekaligus
            entityManager.refresh(barang, LockModeType.PESSIMISTIC_WRITE);
            if (jumlah > barang.getStok()) {
                throw new PesananException("Stok " + barang.getNamaBarang() + " tinggal " + barang.getStok());
            }
            barang.setStok(barang.getStok() - jumlah);

            long subtotal = (long) jumlah * barang.getHargaSewaPerHari() * p.getLamaSewa();
            if (subtotal > Integer.MAX_VALUE) throw new PesananException("Total biaya terlalu besar");

            DetailPenyewaan detail = new DetailPenyewaan();
            detail.setPenyewaan(p);
            detail.setBarang(barang);
            detail.setJumlah(jumlah);
            detail.setHargaPerHari(barang.getHargaSewaPerHari()); // disalin, jadi tidak ikut berubah kalau harga naik
            detail.setSubtotal((int) subtotal);
            p.getDetails().add(detail);
            subtotalSewa += subtotal;
        }

        if (p.getDetails().isEmpty()) throw new PesananException("Pilih minimal satu barang");
        return subtotalSewa;
    }

    // ================= PEMBAYARAN OLEH PELANGGAN =================

    public Pelanggan pelangganLogin(String username) {
        return akunRepository.findByUsername(username).map(Akun::getPelanggan)
                .orElseThrow(() -> new PesananException("Data pelanggan tidak ditemukan"));
    }

    // pesanan orang lain dianggap tidak ada, walaupun ID-nya ditebak lewat URL
    public Optional<Penyewaan> ambilMilik(String id, String username) {
        String noKtp = pelangganLogin(username).getNoKtp();
        return ambil(id).filter(p -> p.getPelanggan().getNoKtp().equals(noKtp));
    }

    // menentukan isi halaman bayar: batal / lunas / dicek / cash / tunggu-ongkir / bayar
    public String tahapBayar(Penyewaan p) {
        if ("Dibatalkan".equals(p.getStatus())) return "batal";
        if ("Lunas".equals(p.getStatusBayar())) return "lunas";
        if ("Menunggu Verifikasi".equals(p.getStatusBayar())) return "dicek";
        if ("Cash".equals(p.getMetodeBayar())) return "cash";
        if (menungguOngkir(p)) return "tunggu-ongkir";
        return "bayar";
    }

    // tiga method ini dipanggil dari template, contoh: ${@penyewaanService.tarifPerKm()}
    public int tarifPerKm() {
        return TARIF_PER_KM;
    }

    public int gratisKm() {
        return GRATIS_KM;
    }

    public int minimalAntar() {
        return MINIMAL_ANTAR;
    }

    // staff masih kosong = belum ada yang memproses, jadi ongkirnya belum ditentukan
    public boolean menungguOngkir(Penyewaan p) {
        return "Diantar".equals(p.getCaraTerima()) && p.getStaff() == null
                && "Belum Bayar".equals(p.getStatusBayar()) && belumKeluar(p);
    }

    @Transactional
    public void kirimBukti(String id, MultipartFile file, String totalDilihat, String username) {
        pastikan(ambilMilik(id, username).isPresent(), "Pesanan tidak ditemukan");
        Penyewaan p = kunci(id);
        pastikan("bayar".equals(tahapBayar(p)), "Pesanan ini tidak menunggu bukti pembayaran");
        pastikan(String.valueOf(p.getTotalBiaya()).equals(totalDilihat),
                "Total biaya baru saja berubah. Periksa lagi totalnya sebelum mengirim bukti");

        String namaFile = fotoService.simpanBukti(file, p.getIdPenyewaan());
        try {
            p.setBuktiBayar(namaFile);
            p.setStatusBayar("Menunggu Verifikasi");
            notifikasiService.buktiBayar(p);
            entityManager.flush();
        } catch (RuntimeException e) {
            fotoService.hapusBukti(namaFile); // data gagal tersimpan, jadi filenya tidak ditinggalkan
            throw e;
        }
    }

    // pelanggan hanya boleh membatalkan pesanan yang belum dibayar dan buktinya belum dikirim
    public boolean bisaDibatalkanPelanggan(Penyewaan p) {
        return belumKeluar(p) && "Belum Bayar".equals(p.getStatusBayar());
    }

    @Transactional
    public void batalkanMilik(String id, String username) {
        pastikan(ambilMilik(id, username).isPresent(), "Pesanan tidak ditemukan");
        Penyewaan p = kunci(id);
        pastikan(bisaDibatalkanPelanggan(p), "Pesanan ini sudah tidak bisa dibatalkan. Hubungi toko kalau ada kendala");
        p.setStatus("Dibatalkan");
        kembalikanStok(p, Map.of());
    }

    // ================= MENGUBAH STATUS =================

    // dipakai untuk bukti transfer yang benar maupun pembayaran langsung di toko
    @Transactional
    public void terimaPembayaran(String id, String usernameStaff) {
        Penyewaan p = kunci(id, usernameStaff);
        pastikan(belumKeluar(p) && !"Lunas".equals(p.getStatusBayar()), "Pesanan ini tidak menunggu pembayaran");
        p.setStatusBayar("Lunas");
        p.setTglBayar(LocalDateTime.now());
        p.setStatus("Dipesan");
    }

    @Transactional
    public void tolakBukti(String id, String usernameStaff) {
        Penyewaan p = kunci(id, usernameStaff);
        pastikan("Menunggu Verifikasi".equals(p.getStatusBayar()), "Tidak ada bukti bayar yang perlu dicek");
        String buktiLama = p.getBuktiBayar();
        p.setStatusBayar("Belum Bayar");
        p.setBuktiBayar(null);
        entityManager.flush(); // pastikan database menerima perubahan sebelum file dihapus
        fotoService.hapusBukti(buktiLama);
    }

    @Transactional
    public void ubahOngkir(String id, int ongkir, String usernameStaff) {
        Penyewaan p = kunci(id, usernameStaff);
        pastikan(belumKeluar(p) && "Diantar".equals(p.getCaraTerima()) && "Belum Bayar".equals(p.getStatusBayar()),
                "Ongkir hanya bisa diubah sebelum pesanan dibayar");
        pastikan(ongkir >= 0 && ongkir <= 10_000_000, "Ongkir harus antara Rp 0 dan Rp 10.000.000");
        long total = (long) (p.getSubtotalSewa() == null ? 0 : p.getSubtotalSewa()) + ongkir;
        pastikan(total <= Integer.MAX_VALUE, "Total biaya terlalu besar");
        p.setOngkir(ongkir);
        p.setTotalBiaya((int) total);
    }

    @Transactional
    public void kirim(String id, String usernameStaff) {
        Penyewaan p = kunci(id, usernameStaff);
        pastikan("Dipesan".equals(p.getStatus()) && "Diantar".equals(p.getCaraTerima()), "Pesanan ini tidak bisa dikirim");
        pastikanLunas(p);
        p.setStatus("Diantar");
    }

    // barang sudah diterima pelanggan
    @Transactional
    public void serahkan(String id, String usernameStaff) {
        Penyewaan p = kunci(id, usernameStaff);
        boolean diambilDiToko = "Dipesan".equals(p.getStatus()) && "Ambil di Toko".equals(p.getCaraTerima());
        pastikan(diambilDiToko || "Diantar".equals(p.getStatus()), "Barang pesanan ini belum bisa diserahkan");
        pastikanLunas(p);
        p.setStatus("Disewa");
    }

    @Transactional
    public void batalkan(String id, String usernameStaff) {
        Penyewaan p = kunci(id, usernameStaff);
        pastikan(belumKeluar(p), "Pesanan ini sudah tidak bisa dibatalkan");
        p.setStatus("Dibatalkan");
        kembalikanStok(p, Map.of());
    }

    // barang sudah kembali ke toko. dipanggil PengembalianService dalam transaksi yang sama
    @Transactional
    public Penyewaan selesaikan(String id, Map<String, Integer> hilang, String usernameStaff) {
        Penyewaan p = kunci(id, usernameStaff);
        pastikan("Disewa".equals(p.getStatus()), "Pesanan ini tidak sedang disewa");
        p.setStatus("Selesai");
        kembalikanStok(p, hilang);
        return p;
    }

    // hilang: id barang -> unit yang hilang / rusak berat, jadi tidak masuk stok lagi
    private void kembalikanStok(Penyewaan p, Map<String, Integer> hilang) {
        p.getDetails().stream()
                .sorted((a, b) -> a.getBarang().getIdBarang().compareTo(b.getBarang().getIdBarang()))
                .forEach(d -> {
                    Barang barang = d.getBarang();
                    Integer isian = hilang.get(barang.getIdBarang());
                    int jumlahHilang = isian == null ? 0 : isian;
                    pastikan(jumlahHilang >= 0 && jumlahHilang <= d.getJumlah(),
                            "Unit hilang " + barang.getNamaBarang() + " harus antara 0 dan " + d.getJumlah());
                    entityManager.refresh(barang, LockModeType.PESSIMISTIC_WRITE);
                    barang.setStok(barang.getStok() + d.getJumlah() - jumlahHilang);
                });
    }

    // ================= PEMBANTU =================

    // barang masih di toko, jadi pesanan masih bisa diubah / dibatalkan
    public boolean belumKeluar(Penyewaan p) {
        return "Menunggu Pembayaran".equals(p.getStatus()) || "Dipesan".equals(p.getStatus());
    }

    // ambil data terbaru dan kunci barisnya, supaya klik dua kali tidak diproses dua kali
    private Penyewaan kunci(String id) {
        Penyewaan p = entityManager.find(Penyewaan.class, id);
        if (p == null) throw new PesananException("Pesanan tidak ditemukan");
        entityManager.refresh(p, LockModeType.PESSIMISTIC_WRITE);
        return p;
    }

    private Penyewaan kunci(String id, String usernameStaff) {
        Penyewaan p = kunci(id);
        if (p.getStaff() == null) p.setStaff(cariStaff(usernameStaff)); // staff pertama yang memproses
        return p;
    }

    private Staff cariStaff(String username) {
        return akunRepository.findByUsername(username).map(Akun::getStaff).orElse(null);
    }

    private void pastikan(boolean syarat, String pesan) {
        if (!syarat) throw new PesananException(pesan);
    }

    private void pastikanLunas(Penyewaan p) {
        pastikan("Lunas".equals(p.getStatusBayar()), "Pesanan harus lunas sebelum barang keluar dari toko");
    }

    // nomor terbesar + 1, contoh: SW014 -> SW015
    private String buatIdBaru() {
        int terbesar = penyewaanRepository.findAll().stream()
                .map(p -> p.getIdPenyewaan())
                .filter(id -> id.matches("SW\\d{1,8}"))
                .mapToInt(id -> Integer.parseInt(id.substring(2)))
                .max()
                .orElse(0);
        return String.format("SW%03d", terbesar + 1);
    }
}
