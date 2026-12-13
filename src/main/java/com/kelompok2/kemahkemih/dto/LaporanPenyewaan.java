package com.kelompok2.kemahkemih.dto;

import com.kelompok2.kemahkemih.model.Pengembalian;
import com.kelompok2.kemahkemih.model.Penyewaan;
import java.util.List;
import java.util.Map;

// hasil hitungan Laporan Penyewaan. semua angka uang tidak termasuk pesanan yang dibatalkan
public record LaporanPenyewaan(
        List<Penyewaan> daftar,          // semua pesanan di periode ini, termasuk yang dibatalkan
        long jumlahPesanan,
        long jumlahBatal,
        long nilaiPesanan,
        long sudahDibayar,               // sewa + ongkir saja, denda dihitung terpisah
        Map<String, Pengembalian> denda, // id pesanan -> pengembaliannya, hanya yang didenda
        long totalDenda,
        long dendaLunas,
        List<BarangTerlaris> terlaris) {

    public long belumDibayar() {
        return nilaiPesanan - sudahDibayar;
    }

    public long dendaBelumLunas() {
        return totalDenda - dendaLunas;
    }
}
