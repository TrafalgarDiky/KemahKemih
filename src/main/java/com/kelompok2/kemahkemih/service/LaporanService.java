package com.kelompok2.kemahkemih.service;

import com.kelompok2.kemahkemih.dto.BarangTerlaris;
import com.kelompok2.kemahkemih.dto.JumlahPerJenis;
import com.kelompok2.kemahkemih.dto.LaporanPengeluaran;
import com.kelompok2.kemahkemih.dto.LaporanPenyewaan;
import com.kelompok2.kemahkemih.dto.Periode;
import com.kelompok2.kemahkemih.model.DetailPenyewaan;
import com.kelompok2.kemahkemih.model.Pengeluaran;
import com.kelompok2.kemahkemih.model.Penyewaan;
import com.kelompok2.kemahkemih.repository.PengeluaranRepository;
import com.kelompok2.kemahkemih.repository.PenyewaanRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// menghitung isi halaman laporan
@Service
@Transactional(readOnly = true)
public class LaporanService {

    private static final int MAKS_TERLARIS = 5;

    private final PenyewaanRepository penyewaanRepository;
    private final PengeluaranRepository pengeluaranRepository;

    public LaporanService(PenyewaanRepository penyewaanRepository, PengeluaranRepository pengeluaranRepository) {
        this.penyewaanRepository = penyewaanRepository;
        this.pengeluaranRepository = pengeluaranRepository;
    }

    // ================= PENYEWAAN =================

    // pesanan masuk ke periode berdasarkan tanggal pesan
    public LaporanPenyewaan penyewaan(Periode periode) {
        List<Penyewaan> daftar = penyewaanRepository.findAll(Sort.by("tglPesan")).stream()
                .filter(p -> periode.berisi(p.getTglPesan().toLocalDate()))
                .toList();
        List<Penyewaan> jadi = daftar.stream().filter(p -> !"Dibatalkan".equals(p.getStatus())).toList();
        List<Penyewaan> lunas = jadi.stream().filter(p -> "Lunas".equals(p.getStatusBayar())).toList();

        return new LaporanPenyewaan(daftar, jadi.size(), daftar.size() - jadi.size(),
                jumlahkan(jadi), jumlahkan(lunas), terlaris(jadi));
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
}
