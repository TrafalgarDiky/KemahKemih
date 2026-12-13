package com.kelompok2.kemahkemih.service;

import com.kelompok2.kemahkemih.dto.Periode;
import com.kelompok2.kemahkemih.model.Barang;
import com.kelompok2.kemahkemih.model.DetailPenyewaan;
import com.kelompok2.kemahkemih.model.Komplain;
import com.kelompok2.kemahkemih.model.Penyewaan;
import com.kelompok2.kemahkemih.repository.BarangRepository;
import com.kelompok2.kemahkemih.repository.KomplainRepository;
import com.kelompok2.kemahkemih.repository.PenyewaanRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// menghitung angka dan daftar yang tampil di dashboard staff
@Service
@Transactional(readOnly = true)
public class DashboardService {

    private static final int BATAS_STOK_MENIPIS = 3;

    private final PenyewaanRepository penyewaanRepository;
    private final KomplainRepository komplainRepository;
    private final BarangRepository barangRepository;
    private final LaporanService laporanService;

    public DashboardService(PenyewaanRepository penyewaanRepository,
                            KomplainRepository komplainRepository,
                            BarangRepository barangRepository,
                            LaporanService laporanService) {
        this.penyewaanRepository = penyewaanRepository;
        this.komplainRepository = komplainRepository;
        this.barangRepository = barangRepository;
        this.laporanService = laporanService;
    }

    // pesanan baru = belum diproses staff. sumber: "Online" / "Toko"
    public long hitungPesananBaru(String sumber) {
        List<Penyewaan> baru = new ArrayList<>(penyewaanRepository.findByStatus("Menunggu Pembayaran"));
        baru.addAll(penyewaanRepository.findByStatus("Dipesan"));
        return baru.stream().filter(p -> sumber.equals(p.getSumberPesanan())).count();
    }

    // pelanggan sudah kirim bukti bayar, tinggal dicek staff
    public long hitungPerluVerifikasi() {
        return penyewaanRepository.findAll().stream()
                .filter(p -> "Menunggu Verifikasi".equals(p.getStatusBayar()))
                .count();
    }

    // jumlah unit alat yang sedang dibawa pelanggan
    public int hitungUnitDisewa() {
        return hitungUnit("Disewa");
    }

    private int hitungUnit(String status) {
        return penyewaanRepository.findByStatus(status).stream()
                .flatMap(p -> p.getDetails().stream())
                .mapToInt(DetailPenyewaan::getJumlah)
                .sum();
    }

    // semua unit milik toko = stok + unit yang sedang dipesan, diantar, atau disewa
    // (stok sudah berkurang sejak pesanan dibuat)
    public int hitungTotalUnit() {
        int stok = barangRepository.findAll().stream().mapToInt(Barang::getStok).sum();
        return stok + hitungUnit("Menunggu Pembayaran") + hitungUnit("Dipesan")
                + hitungUnit("Diantar") + hitungUnit("Disewa");
    }

    // penyewaan yang harus dikembalikan hari ini
    public List<Penyewaan> jatuhTempoHariIni() {
        LocalDate hariIni = LocalDate.now();
        return penyewaanRepository.findByStatus("Disewa").stream()
                .filter(p -> hariIni.equals(p.getTglRencanaKembali()))
                .toList();
    }

    public List<Penyewaan> pesananTerbaru() {
        return penyewaanRepository
                .findAll(PageRequest.of(0, 5, Sort.by("tglPesan").descending()))
                .getContent();
    }

    // komplain yang belum selesai, terbaru di atas, maksimal 3
    public List<Komplain> komplainAktif() {
        List<Komplain> aktif = new ArrayList<>(komplainRepository.findByStatus("Baru"));
        aktif.addAll(komplainRepository.findByStatus("Diproses"));
        aktif.addAll(komplainRepository.findByStatus("Pengganti Diantar"));
        return aktif.stream()
                .sorted(Comparator.comparing(Komplain::getTglKomplain).reversed())
                .limit(3)
                .toList();
    }

    // barang dengan stok paling sedikit, maksimal 3
    public List<Barang> stokMenipis() {
        return barangRepository.findAll().stream()
                .filter(b -> b.getStok() <= BATAS_STOK_MENIPIS)
                .sorted(Comparator.comparing(Barang::getStok))
                .limit(3)
                .toList();
    }

    // pendapatan bulan ini = biaya sewa yang lunas + denda yang lunas (rumusnya sama dengan Laporan Laba)
    public long pendapatanBulanIni() {
        return laporanService.laba(Periode.bulan(YearMonth.now())).pendapatan();
    }
}
