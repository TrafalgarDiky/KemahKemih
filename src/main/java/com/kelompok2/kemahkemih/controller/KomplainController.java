package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.dto.KomplainForm;
import com.kelompok2.kemahkemih.model.Komplain;
import com.kelompok2.kemahkemih.service.KomplainService;
import com.kelompok2.kemahkemih.service.PesananException;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;
import java.util.Optional;

// Transaksi Komplain sisi staff: daftar, catat komplain, dan tanggapi
@Controller
@RequestMapping("/staff/komplain")
public class KomplainController {

    private final KomplainService komplainService;

    public KomplainController(KomplainService komplainService) {
        this.komplainService = komplainService;
    }

    @GetMapping
    public String daftar(@RequestParam(defaultValue = "") String cari,
                         @RequestParam(defaultValue = "") String status, Model model) {
        model.addAttribute("daftarKomplain", komplainService.cari(cari, status));
        model.addAttribute("daftarStatus", KomplainService.STATUS);
        model.addAttribute("cari", cari);
        model.addAttribute("status", status);
        return "staff/komplain";
    }

    // ================= CATAT KOMPLAIN =================

    // idPenyewaan terisi kalau dibuka dari halaman detail pesanan
    @GetMapping("/tambah")
    public String formTambah(@RequestParam(defaultValue = "") String idPenyewaan, Model model) {
        KomplainForm form = new KomplainForm();
        form.setIdPenyewaan(idPenyewaan);
        model.addAttribute("form", form);
        return tampilkanForm(model);
    }

    @PostMapping("/tambah")
    public String prosesTambah(@Valid @ModelAttribute("form") KomplainForm form, BindingResult result,
                               Model model, RedirectAttributes pesan) {
        if (result.hasErrors()) return tampilkanForm(model);
        try {
            String id = komplainService.buat(form);
            pesan.addFlashAttribute("pesanSukses", "Komplain " + id + " tercatat");
            return "redirect:/staff/komplain/" + id;
        } catch (PesananException e) {
            model.addAttribute("pesanError", e.getMessage());
        } catch (DataIntegrityViolationException e) { // nomor KP yang sama dipakai orang lain di saat bersamaan
            model.addAttribute("pesanError", "Komplain belum tersimpan, coba simpan sekali lagi");
        }
        return tampilkanForm(model);
    }

    private String tampilkanForm(Model model) {
        model.addAttribute("daftarPesanan", komplainService.pilihanPesanan());
        return "staff/komplain-form";
    }

    // ================= DETAIL DAN TANGGAPAN =================

    @GetMapping("/{id}")
    public String detail(@PathVariable String id, Model model, RedirectAttributes pesan) {
        Optional<Komplain> komplain = komplainService.ambil(id);
        if (komplain.isEmpty()) {
            pesan.addFlashAttribute("pesanError", "Komplain tidak ditemukan");
            return "redirect:/staff/komplain";
        }
        model.addAttribute("k", komplain.get());
        model.addAttribute("p", komplain.get().getPenyewaan());
        // setelah gagal simpan, ketikan staff dikirim lewat flash attribute supaya tidak hilang
        if (!model.containsAttribute("tanggapan")) {
            model.addAttribute("tanggapan", komplain.get().getTanggapan());
        }
        return "staff/komplain-detail";
    }

    // nilai status datang dari tombol yang diklik: Diproses atau Selesai
    @PostMapping("/{id}/tanggapi")
    public String tanggapi(@PathVariable String id, @RequestParam(defaultValue = "") String tanggapan,
                           @RequestParam(defaultValue = "") String status,
                           Principal principal, RedirectAttributes pesan) {
        try {
            komplainService.tanggapi(id, tanggapan, status, principal.getName());
            pesan.addFlashAttribute("pesanSukses",
                    "Selesai".equals(status) ? "Komplain selesai" : "Tanggapan tersimpan, komplain sedang diproses");
        } catch (PesananException e) {
            pesan.addFlashAttribute("pesanError", e.getMessage());
            pesan.addFlashAttribute("tanggapan", tanggapan);
        }
        pesan.addAttribute("id", id);
        return "redirect:/staff/komplain/{id}";
    }

    @PostMapping("/{id}/buka-lagi")
    public String bukaLagi(@PathVariable String id, Principal principal, RedirectAttributes pesan) {
        try {
            komplainService.bukaLagi(id, principal.getName());
            pesan.addFlashAttribute("pesanSukses", "Komplain dibuka lagi");
        } catch (PesananException e) {
            pesan.addFlashAttribute("pesanError", e.getMessage());
        }
        pesan.addAttribute("id", id);
        return "redirect:/staff/komplain/{id}";
    }
}
