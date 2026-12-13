package com.kelompok2.kemahkemih.service;

import org.springframework.stereotype.Component;
import java.util.Locale;

// dipanggil langsung dari template, dipakai kalau angkanya bisa minus: ${@formatRupiah.tulis(laba)}
@Component
public class FormatRupiah {

    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");

    // 350000 -> "Rp 350.000", -350000 -> "-Rp 350.000"
    public String tulis(long nilai) {
        return (nilai < 0 ? "-" : "") + String.format(INDONESIA, "Rp %,d", Math.abs(nilai));
    }
}
