package com.kelompok2.kemahkemih.service;

import com.kelompok2.kemahkemih.dto.PengembalianForm;
import com.kelompok2.kemahkemih.model.Akun;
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
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/*
 * Denda telat : hari terlambat x harga sewa per hari semua barang di pesanan
 * Denda rusak : diisi staff sesuai kondisi barang
 */
@Service
public class PengembalianService {

    private final PengembalianRepository pengembalianRepository;
    private final PenyewaanRepository penyewaanRepository;
    private final PenyewaanService penyewaanService;
    private final KomplainService komplainService;
    private final AkunRepository akunRepository;
    private final EntityManager entityManager;

    public PengembalianService(PengembalianRepository pengembalianRepository,
                               PenyewaanRepository penyewaanRepository,
                               PenyewaanService penyewaanService,
                               KomplainService komplainService,
                               AkunRepository akunRepository,
                               EntityManager entityManager) {
        this.pengembalianRepository = pengembalianRepository;
        this.penyewaanRepository = penyewaanRepository;
        this.penyewaanService = penyewaanService;
        this.komplainService = komplainService;
        this.akunRepository = akunRepository;
        this.entityManager = entityManager;
    }

    // barang yang masih di pelanggan, yang paling dulu harus kembali di atas
    public List<Penyewaan> belumKembali() {
        return penyewaanRepository.findByStatus("Disewa").stream()
                .sorted(Comparator.comparing(Penyewaan::getTglRencanaKembali))
                .toList();
    }

    // riwayat, bisa dicari lewat ID pengembalian, ID pesanan, atau nama pelanggan
    public List<Pengembalian> cari(String kataKunci, boolean hanyaBelumBayar) {
        String kunci = kataKunci.trim().toLowerCase();
        return pengembalianRepository.findAll().stream()
                .filter(k -> !hanyaBelumBayar || "Belum Bayar".equals(k.getStatusBayarDenda()))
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

    // pengembalian, status pesanan, dan stok tersimpan bersamaan, atau tidak sama sekali
    @Transactional
    public String catat(PengembalianForm form, String usernameStaff) {
        Penyewaan p = penyewaanService.selesaikan(form.getIdPenyewaan(), form.getHilang(), usernameStaff);
        komplainService.pastikanTidakAdaPenggantiDiantar(p);

        int hariTerlambat = (int) Math.max(0,
                ChronoUnit.DAYS.between(p.getTglRencanaKembali(), form.getTglKembali()));
        long dendaTelat = hariTerlambat * sewaPerHari(p);
        int dendaRusak = form.getDendaKerusakan() == null ? 0 : form.getDendaKerusakan();
        long total = dendaTelat + dendaRusak;
        if (total > Integer.MAX_VALUE) throw new PesananException("Total denda terlalu besar");

        Pengembalian k = new Pengembalian();
        k.setPenyewaan(p);
        k.setStaff(cariStaff(usernameStaff));
        k.setTglKembali(form.getTglKembali());
        k.setHariTerlambat(hariTerlambat);
        k.setDendaKeterlambatan((int) dendaTelat);
        k.setKeteranganKerusakan(susunKeterangan(form.getKeteranganKerusakan(), p, form.getHilang()));
        k.setDendaKerusakan(dendaRusak);
        k.setTotalDenda((int) total);
        if (total > 0) { // tanpa denda: metode dan status bayar dibiarkan kosong
            k.setStatusBayarDenda(form.isDendaDibayar() ? "Lunas" : "Belum Bayar");
            k.setMetodeBayarDenda(form.isDendaDibayar() ? form.getMetodeBayarDenda() : null);
        }

        k.setIdPengembalian(buatIdBaru());
        entityManager.persist(k);
        return k.getIdPengembalian();
    }

    @Transactional
    public void bayarDenda(String id, String metode) {
        Pengembalian k = entityManager.find(Pengembalian.class, id);
        if (k == null) throw new PesananException("Pengembalian tidak ditemukan");
        entityManager.refresh(k, LockModeType.PESSIMISTIC_WRITE); // klik dua kali tidak diproses dua kali
        if (!"Belum Bayar".equals(k.getStatusBayarDenda())) {
            throw new PesananException("Tidak ada denda yang perlu dibayar");
        }
        if (!List.of("Cash", "Transfer", "QRIS").contains(metode)) {
            throw new PesananException("Metode bayar tidak dikenal");
        }
        k.setMetodeBayarDenda(metode);
        k.setStatusBayarDenda("Lunas");
    }

    // unit yang hilang ikut ditulis di keterangan, supaya alasan stok berkurang tetap tercatat
    private String susunKeterangan(String keterangan, Penyewaan p, Map<String, Integer> hilang) {
        List<String> bagian = new ArrayList<>();
        if (keterangan != null && !keterangan.isBlank()) bagian.add(keterangan.trim());

        List<String> unitHilang = new ArrayList<>();
        for (DetailPenyewaan d : p.getDetails()) {
            Integer jumlah = hilang.get(d.getBarang().getIdBarang());
            if (jumlah != null && jumlah > 0) unitHilang.add(jumlah + " " + d.getBarang().getNamaBarang());
        }
        if (!unitHilang.isEmpty()) bagian.add("Tidak kembali ke stok: " + String.join(", ", unitHilang));
        return bagian.isEmpty() ? null : String.join("\n", bagian);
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
