package com.kelompok2.kemahkemih.dto;

import com.kelompok2.kemahkemih.model.Pengeluaran;
import java.util.List;

// hasil hitungan Laporan Pengeluaran
public record LaporanPengeluaran(
        List<Pengeluaran> daftar,
        long total,
        List<JumlahPerJenis> perJenis) {   // terbesar di atas
}
