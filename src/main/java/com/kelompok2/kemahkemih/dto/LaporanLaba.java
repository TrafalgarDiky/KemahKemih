package com.kelompok2.kemahkemih.dto;

import java.util.List;

// hasil hitungan Laporan Laba: laba = (sewa + denda) - pengeluaran
public record LaporanLaba(
        long sewa,
        int jumlahSewa,
        long denda,
        int jumlahDenda,
        long pengeluaran,
        List<JumlahPerJenis> pengeluaranPerJenis,
        List<LabaPerBulan> perBulan) {

    public long pendapatan() {
        return sewa + denda;
    }

    public long laba() {
        return pendapatan() - pengeluaran;
    }
}
