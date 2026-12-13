package com.kelompok2.kemahkemih.dto;

import java.time.YearMonth;

// satu baris di tabel laba per bulan
public record LabaPerBulan(YearMonth bulan, long pendapatan, long pengeluaran) {

    public long laba() {
        return pendapatan - pengeluaran;
    }
}
