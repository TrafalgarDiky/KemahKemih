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
import java.util.List;
import java.util.Optional;

// Transaksi Komplain sisi staff: daftar, catat komplain, tanggapi, dan kirim pengganti
@Controller
@RequestMapping("/staff/komplain")
public class KomplainController {

    private final KomplainService komplainService;
    private final FotoService fotoService;

    public KomplainController(KomplainService komplainService, FotoService fotoService) {
        this.komplainService = komplainService;
        this.fotoService = fotoService;
    }

    @GetMapping
    public String daftar(@RequestParam(defaultValue = "") String cari,
                         @RequestParam(defaultValue = "") String status, Model model) {
        List<Komplain> daftarKomplain = komplainService.cari(cari, status);
        model.addAttribute("jumlahKomplain", daftarKomplain.size());
        model.addAttribute("daftarKelompok", komplainService.perPesanan(daftarKomplain));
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
        // foto boleh kosong untuk staff, misalnya pelanggan membawa barangnya langsung ke toko
        komplainService.cekFoto(form, false, result);
        if (result.hasErrors()) return tampilkanForm(model);
        try {
            List<String> nomor = komplainService.buat(form);
            pesan.addFlashAttribute("pesanSukses", "Komplain " + String.join(", ", nomor) + " tercatat");
            // satu komplain langsung ke detailnya, beberapa komplain ke daftarnya
            return "redirect:/staff/komplain" + (nomor.size() == 1 ? "/" + nomor.get(0) : "");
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
        model.addAttribute("langkah", komplainService.langkah(komplain.get()));
        model.addAttribute("daftarPenyebab", KomplainService.PENYEBAB);
        model.addAttribute("bisaKirim", komplainService.bisaKirimPengganti(komplain.get()));
        // setelah gagal simpan, ketikan staff dikirim lewat flash attribute supaya tidak hilang
        if (!model.containsAttribute("tanggapan")) {
            model.addAttribute("tanggapan", komplain.get().getTanggapan());
        }
        return "staff/komplain-detail";
    }

    @GetMapping("/{id}/foto")
    public ResponseEntity<Resource> foto(@PathVariable String id) {
        return fotoService.tampilkanBukti(komplainService.ambil(id).map(Komplain::getFotoBukti).orElse(null));
    }

    // nilai status datang dari tombol yang diklik: Diproses atau Selesai
    @PostMapping("/{id}/tanggapi")
    public String tanggapi(@PathVariable String id, @RequestParam(defaultValue = "") String tanggapan,
                           @RequestParam(defaultValue = "") String status,
                           Principal principal, RedirectAttributes pesan) {
        try {
            komplainService.tanggapi(id, tanggapan, status, principal.getName());
            pesan.addFlashAttribute("pesanSukses",
                    "Selesai".equals(status) ? "Komplain selesai" : "Tanggapan tersimpan");
        } catch (PesananException e) {
            pesan.addFlashAttribute("pesanError", e.getMessage());
            pesan.addFlashAttribute("tanggapan", tanggapan);
        }
        pesan.addAttribute("id", id);
        return "redirect:/staff/komplain/{id}";
    }

    @PostMapping("/{id}/kirim-pengganti")
    public String kirimPengganti(@PathVariable String id, @RequestParam(defaultValue = "") String tanggapan,
                                 @RequestParam(defaultValue = "") String penyebab,
                                 @RequestParam(defaultValue = "") String jumlah,
                                 Principal principal, RedirectAttributes pesan) {
        try {
            if (!jumlah.matches("[0-9]{1,6}")) throw new PesananException("Jumlah pengganti harus berupa angka");
            komplainService.kirimPengganti(id, tanggapan, penyebab, Integer.parseInt(jumlah), principal.getName());
            pesan.addFlashAttribute("pesanSukses", "Pengganti sedang diantar. Selesaikan komplain setelah barangnya diterima");
        } catch (PesananException e) {
            pesan.addFlashAttribute("pesanError", e.getMessage());
            pesan.addFlashAttribute("tanggapan", tanggapan);
            pesan.addFlashAttribute("penyebab", penyebab);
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
