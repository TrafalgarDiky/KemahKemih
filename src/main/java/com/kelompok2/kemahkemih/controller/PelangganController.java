package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.model.Penyewaan;
import com.kelompok2.kemahkemih.service.BerandaPelangganService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/pelanggan")
public class PelangganController {

    private final BerandaPelangganService berandaService;

    public PelangganController(BerandaPelangganService berandaService) {
        this.berandaService = berandaService;
    }

    @GetMapping("/beranda")
    public String beranda(Model model, Principal principal) {
        // principal = akun yang sedang login, jadi pelanggan hanya melihat pesanannya sendiri
        List<Penyewaan> pesanan = berandaService.pesananMilik(principal.getName());
        List<Penyewaan> masihBerjalan = pesanan.stream().filter(p -> !berandaService.sudahBerakhir(p)).toList();

        if (!masihBerjalan.isEmpty()) {
            Penyewaan aktif = masihBerjalan.get(0); // yang paling baru
            model.addAttribute("aktif", aktif);
            model.addAttribute("langkah", berandaService.langkahPesanan(aktif));
        }
        model.addAttribute("jumlahAktif", masihBerjalan.size());
        model.addAttribute("riwayat", pesanan.stream().filter(berandaService::sudahBerakhir).limit(3).toList());
        model.addAttribute("tagihanSewa", berandaService.tagihanSewa(pesanan));
        model.addAttribute("tagihanDenda", berandaService.tagihanDenda(pesanan));
        model.addAttribute("barangPopuler", berandaService.barangSeringDisewa());
        return "pelanggan/beranda";
    }
}
