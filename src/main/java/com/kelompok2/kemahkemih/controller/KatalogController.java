package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.model.Barang;
import com.kelompok2.kemahkemih.service.BarangService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.Comparator;
import java.util.List;

// katalog barang untuk pelanggan: lihat, cari, dan saring per kategori
@Controller
public class KatalogController {

    private final BarangService barangService;

    public KatalogController(BarangService barangService) {
        this.barangService = barangService;
    }

    @GetMapping("/pelanggan/katalog")
    public String katalog(@RequestParam(defaultValue = "") String cari,
                          @RequestParam(defaultValue = "") String kategori,
                          Model model) {
        // barang yang stoknya habis dipindah ke urutan paling belakang (false lebih dulu dari true)
        Comparator<Barang> habisDiBelakang = Comparator.comparing(b -> b.getStok() <= 0);
        List<Barang> daftarBarang = barangService.cari(cari, kategori).stream()
                .sorted(habisDiBelakang)
                .toList();

        model.addAttribute("daftarBarang", daftarBarang);
        model.addAttribute("daftarKategori", BarangService.KATEGORI);
        model.addAttribute("cari", cari);
        model.addAttribute("kategori", kategori);
        return "pelanggan/katalog";
    }
}
