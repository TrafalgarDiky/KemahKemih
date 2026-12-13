package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.dto.Periode;
import com.kelompok2.kemahkemih.service.LaporanService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.time.YearMonth;

// Halaman laporan. Hak akses mengikuti alamatnya: /staff/** atau /pemilik/** (SecurityConfig)
@Controller
public class LaporanController {

    private final LaporanService laporanService;

    public LaporanController(LaporanService laporanService) {
        this.laporanService = laporanService;
    }

    @GetMapping("/staff/laporan-penyewaan")
    public String penyewaan(@RequestParam(defaultValue = "") String dari,
                            @RequestParam(defaultValue = "") String sampai, Model model) {
        Periode periode = siapkanPeriode(dari, sampai, model);
        model.addAttribute("laporan", laporanService.penyewaan(periode));
        return "staff/laporan-penyewaan";
    }

    @GetMapping("/pemilik/laporan-pengeluaran")
    public String pengeluaran(@RequestParam(defaultValue = "") String dari,
                              @RequestParam(defaultValue = "") String sampai, Model model) {
        Periode periode = siapkanPeriode(dari, sampai, model);
        model.addAttribute("laporan", laporanService.pengeluaran(periode));
        return "pemilik/laporan-pengeluaran";
    }

    @GetMapping("/pemilik/laporan-laba")
    public String laba(@RequestParam(defaultValue = "") String dari,
                       @RequestParam(defaultValue = "") String sampai, Model model) {
        Periode periode = siapkanPeriode(dari, sampai, model);
        model.addAttribute("laporan", laporanService.laba(periode));
        return "pemilik/laporan-laba";
    }

    // data untuk fragments/periode.html
    private Periode siapkanPeriode(String dari, String sampai, Model model) {
        Periode periode = Periode.baca(dari, sampai);
        model.addAttribute("periode", periode);
        model.addAttribute("bulanIni", Periode.bulan(YearMonth.now()));
        model.addAttribute("bulanLalu", Periode.bulan(YearMonth.now().minusMonths(1)));
        return periode;
    }
}
