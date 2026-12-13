package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.model.Pengembalian;
import com.kelompok2.kemahkemih.model.Penyewaan;
import com.kelompok2.kemahkemih.service.BerandaPelangganService;
import com.kelompok2.kemahkemih.service.PengembalianService;
import com.kelompok2.kemahkemih.service.PenyewaanService;
import com.kelompok2.kemahkemih.service.PesananException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// Pesanan Saya: daftar, detail, dan pembatalan oleh pelanggan
@Controller
@RequestMapping("/pelanggan/pesanan")
public class PesananController {

    private final PenyewaanService penyewaanService;
    private final BerandaPelangganService berandaService;
    private final PengembalianService pengembalianService;

    public PesananController(PenyewaanService penyewaanService, BerandaPelangganService berandaService,
                             PengembalianService pengembalianService) {
        this.penyewaanService = penyewaanService;
        this.berandaService = berandaService;
        this.pengembalianService = pengembalianService;
    }

    @GetMapping
    public String daftar(@RequestParam(defaultValue = "") String kelompok, Model model, Principal principal) {
        List<Penyewaan> semua = berandaService.pesananMilik(principal.getName());

        // nama kelompok -> jumlah pesanannya, untuk angka di tombol saring
        Map<String, Long> jumlahKelompok = new LinkedHashMap<>();
        for (String nama : List.of("Menunggu bayar", "Berjalan", "Selesai", "Dibatalkan")) {
            jumlahKelompok.put(nama, semua.stream().filter(p -> nama.equals(kelompok(p))).count());
        }

        List<Penyewaan> daftarPesanan = semua.stream()
                .filter(p -> kelompok.isEmpty() || kelompok.equals(kelompok(p)))
                .toList();

        // id pesanan -> dendanya, hanya untuk pesanan yang didenda
        Map<String, Pengembalian> denda = new HashMap<>();
        for (Penyewaan p : daftarPesanan) {
            if (!"Selesai".equals(p.getStatus())) continue;
            berandaService.pengembalian(p).filter(k -> k.getTotalDenda() > 0)
                    .ifPresent(k -> denda.put(p.getIdPenyewaan(), k));
        }

        model.addAttribute("daftarPesanan", daftarPesanan);
        model.addAttribute("denda", denda);
        model.addAttribute("jumlahKelompok", jumlahKelompok);
        model.addAttribute("jumlahSemua", semua.size());
        model.addAttribute("kelompok", kelompok);
        return "pelanggan/pesanan";
    }

    // enam status di database diringkas menjadi empat kelompok supaya mudah dipilih pelanggan
    private String kelompok(Penyewaan p) {
        return switch (p.getStatus()) {
            case "Menunggu Pembayaran" -> "Menunggu bayar";
            case "Selesai", "Dibatalkan" -> p.getStatus();
            default -> "Berjalan"; // Dipesan, Diantar, Disewa
        };
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable String id, Model model, Principal principal, RedirectAttributes pesan) {
        Optional<Penyewaan> penyewaan = penyewaanService.ambilMilik(id, principal.getName());
        if (penyewaan.isEmpty()) {
            pesan.addFlashAttribute("pesanError", "Pesanan tidak ditemukan");
            return "redirect:/pelanggan/pesanan";
        }
        Penyewaan p = penyewaan.get();
        model.addAttribute("p", p);
        model.addAttribute("tahap", penyewaanService.tahapBayar(p));
        model.addAttribute("langkah", berandaService.langkahPesanan(p));
        model.addAttribute("bisaBatal", penyewaanService.bisaDibatalkanPelanggan(p));
        model.addAttribute("hariTelat", "Disewa".equals(p.getStatus())
                ? ChronoUnit.DAYS.between(p.getTglRencanaKembali(), LocalDate.now()) : 0);
        model.addAttribute("pengembalian", berandaService.pengembalian(p).orElse(null));
        model.addAttribute("perkiraan", pengembalianService.perkiraanDenda(p));
        return "pelanggan/pesanan-detail";
    }

    @PostMapping("/{id}/batalkan")
    public String batalkan(@PathVariable String id, Principal principal, RedirectAttributes pesan) {
        try {
            penyewaanService.batalkanMilik(id, principal.getName());
            pesan.addFlashAttribute("pesanSukses", "Pesanan dibatalkan");
        } catch (PesananException e) {
            pesan.addFlashAttribute("pesanError", e.getMessage());
        }
        pesan.addAttribute("id", id);
        return "redirect:/pelanggan/pesanan/{id}";
    }
}
