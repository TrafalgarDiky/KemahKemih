package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.model.Barang;
import com.kelompok2.kemahkemih.service.BarangService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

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

    @GetMapping("/pelanggan/katalog/{id}")
    public String detail(@PathVariable String id, Model model, RedirectAttributes pesan) {
        Optional<Barang> barang = barangService.ambil(id);
        if (barang.isEmpty()) {
            pesan.addFlashAttribute("pesanError", "Barang tidak ditemukan");
            return "redirect:/pelanggan/katalog";
        }
        model.addAttribute("b", barang.get());
        return "pelanggan/barang-detail";
    }
}
