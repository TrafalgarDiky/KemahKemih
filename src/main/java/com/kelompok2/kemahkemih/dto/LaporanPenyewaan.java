package com.kelompok2.kemahkemih.dto;

import com.kelompok2.kemahkemih.model.Penyewaan;
import java.util.List;

// hasil hitungan Laporan Penyewaan. semua angka uang tidak termasuk pesanan yang dibatalkan
public record LaporanPenyewaan(
        List<Penyewaan> daftar,          // semua pesanan di periode ini, termasuk yang dibatalkan
        long jumlahPesanan,
        long jumlahBatal,
        long nilaiPesanan,
        long sudahDibayar,
        List<BarangTerlaris> terlaris) {

    public long belumDibayar() {
        return nilaiPesanan - sudahDibayar;
    }
}
