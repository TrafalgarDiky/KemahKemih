package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.service.DashboardService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Controller
@RequestMapping("/staff")
public class StaffController {

    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");

    private final DashboardService dashboardService;

    public StaffController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    // dipakai pemilik dan karyawan, bagian yang berbeda diatur dengan th:if di template
    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpServletRequest request) {
        int unitDisewa = dashboardService.hitungUnitDisewa();

        model.addAttribute("pesananOnline", dashboardService.hitungPesananBaru("Online"));
        model.addAttribute("pesananToko", dashboardService.hitungPesananBaru("Toko"));
        model.addAttribute("unitDisewa", unitDisewa);
        model.addAttribute("totalUnit", unitDisewa + dashboardService.hitungUnitDiToko());
        model.addAttribute("jatuhTempo", dashboardService.jatuhTempoHariIni());
        model.addAttribute("pesananTerbaru", dashboardService.pesananTerbaru());
        model.addAttribute("komplainAktif", dashboardService.komplainAktif());

        if (request.isUserInRole("PEMILIK")) {
            // data keuangan hanya dikirim ke pemilik
            model.addAttribute("pendapatan", rupiahSingkat(dashboardService.pendapatanBulanIni()));
            model.addAttribute("namaBulan", LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM", INDONESIA)));
            model.addAttribute("stokMenipis", dashboardService.stokMenipis());
        } else {
            model.addAttribute("perluVerifikasi", dashboardService.hitungPerluVerifikasi());
        }
        return "staff/dashboard";
    }

    // 8450000 -> "Rp 8,45 jt", 350000 -> "Rp 350.000"
    private String rupiahSingkat(long nilai) {
        if (nilai >= 1_000_000) {
            return String.format(INDONESIA, "Rp %.2f jt", nilai / 1_000_000.0);
        }
        return String.format(INDONESIA, "Rp %,d", nilai);
    }
}
