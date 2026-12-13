package com.kelompok2.kemahkemih.service;

import org.springframework.stereotype.Component;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// dipanggil langsung dari template, contoh: ${@formatTanggal.rentang(p.tglSewa, p.tglRencanaKembali)}
@Component
public class FormatTanggal {

    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter LENGKAP = DateTimeFormatter.ofPattern("d MMM yyyy", INDONESIA);
    private static final DateTimeFormatter TANPA_TAHUN = DateTimeFormatter.ofPattern("d MMM", INDONESIA);
    private static final DateTimeFormatter BULAN = DateTimeFormatter.ofPattern("MMMM yyyy", INDONESIA);

    // "Baru saja", "5 menit lalu", "2 jam lalu", "3 hari lalu", atau "18 Des 2026" kalau sudah lebih dari seminggu
    public String lalu(LocalDateTime waktu) {
        Duration jarak = Duration.between(waktu, LocalDateTime.now());
        if (jarak.toMinutes() < 1) return "Baru saja";
        if (jarak.toHours() < 1) return jarak.toMinutes() + " menit lalu";
        if (jarak.toDays() < 1) return jarak.toHours() + " jam lalu";
        if (jarak.toDays() <= 7) return jarak.toDays() + " hari lalu";
        return waktu.format(LENGKAP);
    }

    // "Desember 2026"
    public String bulan(YearMonth bulan) {
        return bulan.format(BULAN);
    }

    // "18–20 Des 2026", "30 Nov – 2 Des 2026", atau "30 Des 2026 – 2 Jan 2027"
    public String rentang(LocalDate dari, LocalDate sampai) {
        if (dari.equals(sampai)) return dari.format(LENGKAP);
        if (dari.getYear() != sampai.getYear()) return dari.format(LENGKAP) + " – " + sampai.format(LENGKAP);
        if (dari.getMonth() != sampai.getMonth()) return dari.format(TANPA_TAHUN) + " – " + sampai.format(LENGKAP);
        return dari.getDayOfMonth() + "–" + sampai.format(LENGKAP);
    }
}
