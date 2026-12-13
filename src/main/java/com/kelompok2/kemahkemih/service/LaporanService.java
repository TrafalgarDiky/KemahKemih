package com.kelompok2.kemahkemih.service;

import com.kelompok2.kemahkemih.dto.BarangTerlaris;
import com.kelompok2.kemahkemih.dto.JumlahPerJenis;
import com.kelompok2.kemahkemih.dto.LabaPerBulan;
import com.kelompok2.kemahkemih.dto.LaporanLaba;
import com.kelompok2.kemahkemih.dto.LaporanPengeluaran;
import com.kelompok2.kemahkemih.dto.LaporanPenyewaan;
import com.kelompok2.kemahkemih.dto.Periode;
import com.kelompok2.kemahkemih.model.DetailPenyewaan;
import com.kelompok2.kemahkemih.model.Pengeluaran;
import com.kelompok2.kemahkemih.model.Pengembalian;
import com.kelompok2.kemahkemih.model.Penyewaan;
import com.kelompok2.kemahkemih.repository.PengeluaranRepository;
import com.kelompok2.kemahkemih.repository.PengembalianRepository;
import com.kelompok2.kemahkemih.repository.PenyewaanRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

// menghitung isi halaman laporan
@Service
@Transactional(readOnly = true)
public class LaporanService {

    private static final int MAKS_TERLARIS = 5;

    private final PenyewaanRepository penyewaanRepository;
    private final PengeluaranRepository pengeluaranRepository;
    private final PengembalianRepository pengembalianRepository;

    public LaporanService(PenyewaanRepository penyewaanRepository, PengeluaranRepository pengeluaranRepository,
                          PengembalianRepository pengembalianRepository) {
        this.penyewaanRepository = penyewaanRepository;
        this.pengeluaranRepository = pengeluaranRepository;
        this.pengembalianRepository = pengembalianRepository;
    }

    // ================= PENYEWAAN =================

    // pesanan masuk ke periode berdasarkan tanggal pesan
    public LaporanPenyewaan penyewaan(Periode periode) {
        List<Penyewaan> daftar = penyewaanRepository.findAll(Sort.by("tglPesan")).stream()
                .filter(p -> periode.berisi(p.getTglPesan().toLocalDate()))
                .toList();
        List<Penyewaan> jadi = daftar.stream().filter(p -> !"Dibatalkan".equals(p.getStatus())).toList();
        List<Penyewaan> lunas = jadi.stream().filter(p -> "Lunas".equals(p.getStatusBayar())).toList();

        // id pesanan -> pengembaliannya, hanya untuk pesanan di periode ini yang didenda
        Set<String> idPesanan = daftar.stream().map(Penyewaan::getIdPenyewaan).collect(Collectors.toSet());
        Map<String, Pengembalian> denda = pengembalianRepository.findAll().stream()
                .filter(k -> k.getTotalDenda() > 0 && idPesanan.contains(k.getPenyewaan().getIdPenyewaan()))
                .collect(Collectors.toMap(k -> k.getPenyewaan().getIdPenyewaan(), k -> k));
        long totalDenda = denda.values().stream().mapToLong(Pengembalian::getTotalDenda).sum();
        long dendaLunas = denda.values().stream()
                .filter(k -> "Lunas".equals(k.getStatusBayarDenda()))
                .mapToLong(Pengembalian::getTotalDenda).sum();

        return new LaporanPenyewaan(daftar, jadi.size(), daftar.size() - jadi.size(),
                jumlahkan(jadi), jumlahkan(lunas), denda, totalDenda, dendaLunas, terlaris(jadi));
    }

    private long jumlahkan(List<Penyewaan> daftar) {
        return daftar.stream()
                .filter(p -> p.getTotalBiaya() != null)
                .mapToLong(Penyewaan::getTotalBiaya)
                .sum();
    }

    // jumlah unit per barang, paling banyak disewa di atas
    private List<BarangTerlaris> terlaris(List<Penyewaan> daftar) {
        Map<String, Long> unitPerBarang = daftar.stream()
                .flatMap(p -> p.getDetails().stream())
                .collect(Collectors.groupingBy(d -> d.getBarang().getNamaBarang(),
                        Collectors.summingLong(DetailPenyewaan::getJumlah)));
        return unitPerBarang.entrySet().stream()
                .map(isi -> new BarangTerlaris(isi.getKey(), isi.getValue()))
                .sorted(Comparator.comparingLong(BarangTerlaris::unit).reversed()
                        .thenComparing(BarangTerlaris::nama))
                .limit(MAKS_TERLARIS)
                .toList();
    }

    // ================= PENGELUARAN =================

    public LaporanPengeluaran pengeluaran(Periode periode) {
        List<Pengeluaran> daftar = pengeluaranRepository
                .findByTglPengeluaranBetween(periode.dari(), periode.sampai()).stream()
                .sorted(Comparator.comparing(Pengeluaran::getTglPengeluaran)
                        .thenComparing(Pengeluaran::getIdPengeluaran))
                .toList();
        long total = daftar.stream().mapToLong(Pengeluaran::getJumlah).sum();
        return new LaporanPengeluaran(daftar, total, perJenis(daftar, total));
    }

    // jumlah uang per jenis, terbesar di atas
    private List<JumlahPerJenis> perJenis(List<Pengeluaran> daftar, long total) {
        Map<String, Long> uangPerJenis = daftar.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getJenisPengeluaran() == null ? "Tanpa jenis" : p.getJenisPengeluaran(),
                        Collectors.summingLong(Pengeluaran::getJumlah)));
        return uangPerJenis.entrySet().stream()
                .map(isi -> new JumlahPerJenis(isi.getKey(), isi.getValue(), persen(isi.getValue(), total)))
                .sorted(Comparator.comparingLong(JumlahPerJenis::jumlah).reversed()
                        .thenComparing(JumlahPerJenis::jenis))
                .toList();
    }

    private int persen(long bagian, long total) {
        return total == 0 ? 0 : (int) Math.round(bagian * 100.0 / total);
    }

    // ================= LABA =================

    // uang dihitung saat diterima: sewa memakai tanggal bayar, denda memakai tanggal barang kembali
    public LaporanLaba laba(Periode periode) {
        List<Penyewaan> sewa = penyewaanRepository.findAll().stream()
                .filter(p -> "Lunas".equals(p.getStatusBayar()) && !"Dibatalkan".equals(p.getStatus()))
                .filter(p -> p.getTglBayar() != null && periode.berisi(p.getTglBayar().toLocalDate()))
                .filter(p -> p.getTotalBiaya() != null)
                .toList();
        List<Pengembalian> denda = pengembalianRepository.findAll().stream()
                .filter(k -> "Lunas".equals(k.getStatusBayarDenda()) && periode.berisi(k.getTglKembali()))
                .toList();
        LaporanPengeluaran pengeluaran = pengeluaran(periode);

        return new LaporanLaba(
                jumlahkan(sewa), sewa.size(),
                denda.stream().mapToLong(Pengembalian::getTotalDenda).sum(), denda.size(),
                pengeluaran.total(), pengeluaran.perJenis(),
                labaPerBulan(sewa, denda, pengeluaran.daftar()));
    }

    private List<LabaPerBulan> labaPerBulan(List<Penyewaan> sewa, List<Pengembalian> denda,
                                            List<Pengeluaran> pengeluaran) {
        Map<YearMonth, Long> uangSewa = sewa.stream().collect(Collectors.groupingBy(
                p -> YearMonth.from(p.getTglBayar()), Collectors.summingLong(Penyewaan::getTotalBiaya)));
        Map<YearMonth, Long> uangDenda = denda.stream().collect(Collectors.groupingBy(
                k -> YearMonth.from(k.getTglKembali()), Collectors.summingLong(Pengembalian::getTotalDenda)));
        Map<YearMonth, Long> uangKeluar = pengeluaran.stream().collect(Collectors.groupingBy(
                p -> YearMonth.from(p.getTglPengeluaran()), Collectors.summingLong(Pengeluaran::getJumlah)));

        // semua bulan yang punya catatan. TreeSet = otomatis urut dan tidak ada yang dobel
        TreeSet<YearMonth> semuaBulan = new TreeSet<>(uangSewa.keySet());
        semuaBulan.addAll(uangDenda.keySet());
        semuaBulan.addAll(uangKeluar.keySet());
        return semuaBulan.stream()
                .map(b -> new LabaPerBulan(b,
                        uangSewa.getOrDefault(b, 0L) + uangDenda.getOrDefault(b, 0L),
                        uangKeluar.getOrDefault(b, 0L)))
                .toList();
    }
}
