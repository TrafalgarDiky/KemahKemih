package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.dto.DaftarForm;
import com.kelompok2.kemahkemih.service.BarangService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class HomeController {

    private final BarangService barangService;

    public HomeController(BarangService barangService) {
        this.barangService = barangService;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("barangPopuler", barangService.barangLanding());
        model.addAttribute("form", new DaftarForm()); // untuk pop-up daftar
        return "index";
    }

    // Spring Security mengarahkan ke sini saat pengunjung belum login.
    // form login ada di pop-up landing page
    @GetMapping("/login")
    public String login() {
        return "redirect:/?masuk";
    }

    // RequestMapping (bukan GetMapping) karena form POST yang ditolak juga diteruskan ke sini
    @RequestMapping("/akses-ditolak")
    public String aksesDitolak() {
        return "akses-ditolak";
    }
}
