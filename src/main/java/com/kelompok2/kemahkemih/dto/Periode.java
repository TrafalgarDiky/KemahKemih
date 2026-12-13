package com.kelompok2.kemahkemih.dto;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

// rentang tanggal laporan, tanggal awal dan akhir ikut dihitung
public record Periode(LocalDate dari, LocalDate sampai) {

    public static Periode bulan(YearMonth bulan) {
        return new Periode(bulan.atDay(1), bulan.atEndOfMonth());
    }

    // membaca ?dari=...&sampai=... dari alamat. kosong atau salah tulis = pakai bulan ini
    public static Periode baca(String dari, String sampai) {
        Periode bulanIni = bulan(YearMonth.now());
        LocalDate awal = bacaTanggal(dari, bulanIni.dari());
        LocalDate akhir = bacaTanggal(sampai, bulanIni.sampai());
        // kalau terbalik, ditukar saja
        return akhir.isBefore(awal) ? new Periode(akhir, awal) : new Periode(awal, akhir);
    }

    private static LocalDate bacaTanggal(String tanggal, LocalDate cadangan) {
        try {
            return LocalDate.parse(tanggal);
        } catch (DateTimeParseException e) {
            return cadangan;
        }
    }

    public boolean berisi(LocalDate tanggal) {
        return !tanggal.isBefore(dari) && !tanggal.isAfter(sampai);
    }
}
