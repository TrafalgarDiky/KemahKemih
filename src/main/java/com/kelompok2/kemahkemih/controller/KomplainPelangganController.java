package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.dto.KomplainForm;
import com.kelompok2.kemahkemih.model.Komplain;
import com.kelompok2.kemahkemih.service.FotoService;
import com.kelompok2.kemahkemih.service.KomplainService;
import com.kelompok2.kemahkemih.service.PesananException;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// Komplain sisi pelanggan: daftar, ajukan, dan baca tanggapan toko
@Controller
@RequestMapping("/pelanggan/komplain")
public class KomplainPelangganController {

    private final KomplainService komplainService;
    private final FotoService fotoService;

    public KomplainPelangganController(KomplainService komplainService, FotoService fotoService) {
        this.komplainService = komplainService;
        this.fotoService = fotoService;
    }

    @GetMapping
    public String daftar(@RequestParam(defaultValue = "") String status, Model model, Principal principal) {
        List<Komplain> semua = komplainService.komplainMilik(principal.getName());

        // status -> jumlah komplainnya, untuk angka di tombol saring
        Map<String, Long> jumlahStatus = new LinkedHashMap<>();
        for (String nama : KomplainService.STATUS) {
            jumlahStatus.put(nama, semua.stream().filter(k -> nama.equals(k.getStatus())).count());
        }

        model.addAttribute("daftarKomplain", semua.stream()
                .filter(k -> status.isEmpty() || status.equals(k.getStatus()))
                .toList());
        model.addAttribute("jumlahStatus", jumlahStatus);
        model.addAttribute("jumlahSemua", semua.size());
        model.addAttribute("status", status);
        return "pelanggan/komplain";
    }

    // ================= AJUKAN KOMPLAIN =================

    // idPenyewaan terisi kalau dibuka dari beranda atau detail pesanan
    @GetMapping("/tambah")
    public String formTambah(@RequestParam(defaultValue = "") String idPenyewaan, Model model, Principal principal) {
        KomplainForm form = new KomplainForm();
        form.setIdPenyewaan(idPenyewaan);
        model.addAttribute("form", form);
        return tampilkanForm(model, principal);
    }

    @PostMapping("/tambah")
    public String prosesTambah(@Valid @ModelAttribute("form") KomplainForm form, BindingResult result,
                               Model model, Principal principal, RedirectAttributes pesan) {
        cekFoto(form, result);
        if (result.hasErrors()) return tampilkanForm(model, principal);
        try {
            String id = komplainService.buatMilik(form, principal.getName());
            pesan.addFlashAttribute("pesanSukses", "Komplain " + id + " terkirim. Tanggapan toko akan muncul di halaman ini");
            return "redirect:/pelanggan/komplain/" + id;
        } catch (PesananException e) {
            model.addAttribute("pesanError", e.getMessage());
        } catch (DataIntegrityViolationException e) { // nomor KP yang sama dipakai orang lain di saat bersamaan
            model.addAttribute("pesanError", "Komplain belum terkirim, coba kirim sekali lagi");
        }
        return tampilkanForm(model, principal);
    }

    // foto dicek terpisah karena wajib atau tidaknya tergantung pilihan barang
    private void cekFoto(KomplainForm form, BindingResult result) {
        String error = fotoService.cekFoto(form.getFileFoto());
        if (form.soalBarang() && !fotoService.adaFile(form.getFileFoto())) error = "Pilih foto barang yang bermasalah";
        if (error != null) result.rejectValue("fileFoto", "salah", error);
    }

    private String tampilkanForm(Model model, Principal principal) {
        model.addAttribute("daftarPesanan", komplainService.pilihanPesananMilik(principal.getName()));
        return "pelanggan/komplain-form";
    }

    // ================= DETAIL =================

    @GetMapping("/{id}")
    public String detail(@PathVariable String id, Model model, Principal principal, RedirectAttributes pesan) {
        Optional<Komplain> komplain = komplainService.ambilMilik(id, principal.getName());
        if (komplain.isEmpty()) {
            pesan.addFlashAttribute("pesanError", "Komplain tidak ditemukan");
            return "redirect:/pelanggan/komplain";
        }
        model.addAttribute("k", komplain.get());
        model.addAttribute("p", komplain.get().getPenyewaan());
        model.addAttribute("langkah", komplainService.langkah(komplain.get()));
        return "pelanggan/komplain-detail";
    }

    // foto hanya dikirim ke pemilik komplainnya
    @GetMapping("/{id}/foto")
    public ResponseEntity<Resource> foto(@PathVariable String id, Principal principal) {
        return fotoService.tampilkanBukti(
                komplainService.ambilMilik(id, principal.getName()).map(Komplain::getFotoBukti).orElse(null));
    }
}
