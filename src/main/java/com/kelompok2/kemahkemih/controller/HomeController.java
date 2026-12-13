package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.repository.BarangRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final BarangRepository barangRepository;

    public HomeController(BarangRepository barangRepository) {
        this.barangRepository = barangRepository;
    }

    @GetMapping("/")
    public String index(Model model) {
        // 6 barang pertama (urut id) untuk section katalog di landing page
        model.addAttribute("barangPopuler",
                barangRepository.findAll(PageRequest.of(0, 6, Sort.by("idBarang"))).getContent());
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/akses-ditolak")
    public String aksesDitolak() {
        return "akses-ditolak";
    }
}