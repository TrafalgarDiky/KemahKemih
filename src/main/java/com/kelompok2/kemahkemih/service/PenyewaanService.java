package com.kelompok2.kemahkemih.service;

import com.kelompok2.kemahkemih.dto.PenyewaanForm;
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
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

    private final PenyewaanRepository penyewaanRepository;
    private final PelangganRepository pelangganRepository;
    private final AkunRepository akunRepository;
    private final FotoService fotoService;
    private final EntityManager entityManager;

    public PenyewaanService(PenyewaanRepository penyewaanRepository,
                            PelangganRepository pelangganRepository,
                            AkunRepository akunRepository,
                            FotoService fotoService,
                            EntityManager entityManager) {
        this.penyewaanRepository = penyewaanRepository;
        this.pelangganRepository = pelangganRepository;
        this.akunRepository = akunRepository;
        this.fotoService = fotoService;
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
        // tanggal awal dan akhir sama-sama dihitung: 18-20 Des = 3 hari
        int lamaSewa = (int) ChronoUnit.DAYS.between(form.getTglSewa(), form.getTglKembali()) + 1;
        boolean diantar = "Diantar".equals(form.getCaraTerima());

        Penyewaan p = new Penyewaan();
        p.setPelanggan(pelanggan);
        p.setStaff(cariStaff(usernameStaff));
        p.setTglPesan(LocalDateTime.now());
        p.setSumberPesanan("Toko");
        p.setCaraTerima(form.getCaraTerima());
        p.setAlamatAntar(diantar ? form.getAlamatAntar().trim() : null);
        p.setTglSewa(form.getTglSewa());
        p.setTglRencanaKembali(form.getTglKembali());
        p.setLamaSewa(lamaSewa);
        p.setOngkir(diantar && form.getOngkir() != null ? form.getOngkir() : 0);
        p.setMetodeBayar(form.getMetodeBayar());

        if (form.isSudahBayar()) {
            p.setStatusBayar("Lunas");
            p.setTglBayar(LocalDateTime.now());
            p.setStatus("Dipesan");
        } else {
            p.setStatusBayar("Belum Bayar");
            // cash boleh dibayar saat barang diserahkan, transfer / QRIS ditunggu dulu
            p.setStatus("Cash".equals(form.getMetodeBayar()) ? "Dipesan" : "Menunggu Pembayaran");
        }

        long subtotalSewa = tambahBarang(p, form.getJumlah());
        long total = subtotalSewa + p.getOngkir();
        if (total > Integer.MAX_VALUE) throw new PesananException("Total biaya terlalu besar");
        p.setSubtotalSewa((int) subtotalSewa);
        p.setTotalBiaya((int) total);

        p.setIdPenyewaan(buatIdBaru());
        entityManager.persist(p); // persist: gagal kalau ID sudah dipakai, jadi tidak menimpa pesanan lain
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
        fotoService.hapus(buktiLama);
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
    private Penyewaan kunci(String id, String usernameStaff) {
        Penyewaan p = entityManager.find(Penyewaan.class, id);
        if (p == null) throw new PesananException("Pesanan tidak ditemukan");
        entityManager.refresh(p, LockModeType.PESSIMISTIC_WRITE);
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
