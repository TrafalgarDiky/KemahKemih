package com.kelompok2.kemahkemih.service;

import com.kelompok2.kemahkemih.model.Barang;
import com.kelompok2.kemahkemih.model.DetailPenyewaan;
import com.kelompok2.kemahkemih.model.Pengembalian;
import com.kelompok2.kemahkemih.model.Penyewaan;
import com.kelompok2.kemahkemih.repository.AkunRepository;
import com.kelompok2.kemahkemih.repository.BarangRepository;
import com.kelompok2.kemahkemih.repository.DetailPenyewaanRepository;
import com.kelompok2.kemahkemih.repository.PengembalianRepository;
import com.kelompok2.kemahkemih.repository.PenyewaanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// menyiapkan data yang tampil di beranda pelanggan
@Service
@Transactional(readOnly = true)
public class BerandaPelangganService {

    // satu bulatan pada garis progres pesanan. keadaan: selesai / aktif / belum
    public record Langkah(String nama, String keadaan) {
    }

    private final AkunRepository akunRepository;
    private final PenyewaanRepository penyewaanRepository;
    private final PengembalianRepository pengembalianRepository;
    private final BarangRepository barangRepository;
    private final DetailPenyewaanRepository detailPenyewaanRepository;

    public BerandaPelangganService(AkunRepository akunRepository,
                                   PenyewaanRepository penyewaanRepository,
                                   PengembalianRepository pengembalianRepository,
                                   BarangRepository barangRepository,
                                   DetailPenyewaanRepository detailPenyewaanRepository) {
        this.akunRepository = akunRepository;
        this.penyewaanRepository = penyewaanRepository;
        this.pengembalianRepository = pengembalianRepository;
        this.barangRepository = barangRepository;
        this.detailPenyewaanRepository = detailPenyewaanRepository;
    }

    // semua pesanan milik pelanggan yang sedang login, terbaru di atas
    public List<Penyewaan> pesananMilik(String username) {
        String noKtp = akunRepository.findByUsername(username).orElseThrow().getPelanggan().getNoKtp();
        return penyewaanRepository.findByPelangganNoKtpOrderByTglPesanDesc(noKtp);
    }

    // pesanan dianggap berakhir kalau sudah selesai atau dibatalkan
    public boolean sudahBerakhir(Penyewaan p) {
        return "Selesai".equals(p.getStatus()) || "Dibatalkan".equals(p.getStatus());
    }

    // tahapan pesanan. "Diantar" hanya ada kalau barangnya memang diantar
    public List<Langkah> langkahPesanan(Penyewaan p) {
        boolean selesai = "Selesai".equals(p.getStatus());
        boolean disewa = selesai || "Disewa".equals(p.getStatus()); // barang sudah sampai di pelanggan

        List<Langkah> langkah = new ArrayList<>();
        langkah.add(new Langkah("Dipesan", "selesai"));
        langkah.add(new Langkah("Dibayar", "Lunas".equals(p.getStatusBayar()) ? "selesai" : "aktif"));
        if ("Diantar".equals(p.getCaraTerima())) {
            String keadaan = disewa ? "selesai" : ("Diantar".equals(p.getStatus()) ? "aktif" : "belum");
            langkah.add(new Langkah("Diantar", keadaan));
        }
        langkah.add(new Langkah("Disewa", selesai ? "selesai" : (disewa ? "aktif" : "belum")));
        langkah.add(new Langkah("Selesai", selesai ? "selesai" : "belum"));
        return langkah;
    }

    // kosong kalau barangnya belum dikembalikan
    public Optional<Pengembalian> pengembalian(Penyewaan p) {
        return pengembalianRepository.findByPenyewaanIdPenyewaan(p.getIdPenyewaan());
    }

    // biaya sewa yang belum dibayar (yang buktinya sedang dicek staff tidak dihitung)
    public long tagihanSewa(List<Penyewaan> pesanan) {
        return pesanan.stream()
                .filter(p -> !"Dibatalkan".equals(p.getStatus()))
                .filter(p -> "Belum Bayar".equals(p.getStatusBayar()))
                .filter(p -> p.getTotalBiaya() != null)
                .mapToLong(p -> p.getTotalBiaya())
                .sum();
    }

    // denda terlambat / rusak yang belum dibayar
    public long tagihanDenda(List<Penyewaan> pesanan) {
        return pesanan.stream()
                .flatMap(p -> pengembalianRepository.findByPenyewaanIdPenyewaan(p.getIdPenyewaan()).stream())
                .filter(k -> "Belum Bayar".equals(k.getStatusBayarDenda()))
                .mapToLong(k -> k.getTotalDenda())
                .sum();
    }

    // 4 barang yang paling banyak disewa. kalau jumlahnya sama, urut id barang
    public List<Barang> barangSeringDisewa() {
        Map<String, Integer> jumlahSewa = new HashMap<>();
        for (DetailPenyewaan d : detailPenyewaanRepository.findAll()) {
            jumlahSewa.merge(d.getBarang().getIdBarang(), d.getJumlah(), Integer::sum);
        }

        Comparator<Barang> palingBanyakDisewa = Comparator.comparingInt(
                b -> -jumlahSewa.getOrDefault(b.getIdBarang(), 0));
        return barangRepository.findAll().stream()
                .sorted(palingBanyakDisewa.thenComparing(b -> b.getIdBarang()))
                .limit(4)
                .toList();
    }
}
