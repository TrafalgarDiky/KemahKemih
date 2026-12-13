package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.dto.PengeluaranForm;
import com.kelompok2.kemahkemih.model.Pengeluaran;
import com.kelompok2.kemahkemih.service.PengeluaranService;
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
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

// Transaksi Pengeluaran: daftar per bulan, tambah, ubah, hapus
@Controller
@RequestMapping("/staff/pengeluaran")
public class PengeluaranController {

    private static final String FORM = "staff/pengeluaran-form";

    private final PengeluaranService pengeluaranService;

    public PengeluaranController(PengeluaranService pengeluaranService) {
        this.pengeluaranService = pengeluaranService;
    }

    // dipakai di halaman daftar dan form
    @ModelAttribute("daftarJenis")
    public List<String> daftarJenis() {
        return PengeluaranService.JENIS;
    }

    @ModelAttribute("hariIni")
    public LocalDate hariIni() {
        return LocalDate.now();
    }

    // tanpa parameter bulan = bulan ini, bulan dikosongkan = semua bulan
    @GetMapping
    public String daftar(@RequestParam(required = false) String bulan,
                         @RequestParam(defaultValue = "") String jenis, Model model, Principal principal) {
        YearMonth dipilih = bacaBulan(bulan);
        List<Pengeluaran> daftar = pengeluaranService.cari(dipilih, jenis, principal.getName());
        model.addAttribute("daftarPengeluaran", daftar);
        model.addAttribute("total", pengeluaranService.total(daftar));
        model.addAttribute("bulan", dipilih == null ? "" : dipilih.toString()); // contoh: 2026-12
        model.addAttribute("jenis", jenis);
        return "staff/pengeluaran";
    }

    private YearMonth bacaBulan(String bulan) {
        if (bulan == null) return YearMonth.now();
        if (bulan.isBlank()) return null;
        try {
            return YearMonth.parse(bulan);
        } catch (DateTimeParseException e) {
            return YearMonth.now();
        }
    }

    @GetMapping("/tambah")
    public String formTambah(Model model) {
        PengeluaranForm form = new PengeluaranForm();
        form.setTglPengeluaran(LocalDate.now());
        model.addAttribute("form", form);
        return FORM;
    }

    @PostMapping("/tambah")
    public String prosesTambah(@Valid @ModelAttribute("form") PengeluaranForm form, BindingResult result,
                               Model model, Principal principal, RedirectAttributes pesan) {
        if (result.hasErrors()) return FORM;
        try {
            String id = pengeluaranService.tambah(form, principal.getName());
            pesan.addFlashAttribute("pesanSukses", "Pengeluaran " + id + " tercatat");
            return keBulan(form.getTglPengeluaran(), pesan);
        } catch (PesananException e) {
            model.addAttribute("pesanError", e.getMessage());
        } catch (DataIntegrityViolationException e) { // nomor PG yang sama dipakai staff lain di saat bersamaan
            model.addAttribute("pesanError", "Pengeluaran belum tersimpan, coba simpan sekali lagi");
        }
        return FORM;
    }

    @GetMapping("/{id}/ubah")
    public String formUbah(@PathVariable String id, Model model, Principal principal, RedirectAttributes pesan) {
        Optional<Pengeluaran> pengeluaran = pengeluaranService.ambil(id, principal.getName());
        if (pengeluaran.isEmpty()) return tidakDitemukan(pesan);

        model.addAttribute("pengeluaran", pengeluaran.get());
        model.addAttribute("form", PengeluaranForm.dari(pengeluaran.get()));
        return FORM;
    }

    @PostMapping("/{id}/ubah")
    public String prosesUbah(@PathVariable String id,
                             @Valid @ModelAttribute("form") PengeluaranForm form, BindingResult result,
                             Model model, Principal principal, RedirectAttributes pesan) {
        Optional<Pengeluaran> pengeluaran = pengeluaranService.ambil(id, principal.getName());
        if (pengeluaran.isEmpty()) return tidakDitemukan(pesan);

        if (result.hasErrors()) {
            model.addAttribute("pengeluaran", pengeluaran.get());
            return FORM;
        }
        pengeluaranService.ubah(pengeluaran.get(), form);
        pesan.addFlashAttribute("pesanSukses", "Perubahan " + id + " tersimpan");
        return keBulan(form.getTglPengeluaran(), pesan);
    }

    @PostMapping("/{id}/hapus")
    public String hapus(@PathVariable String id, Principal principal, RedirectAttributes pesan) {
        Optional<Pengeluaran> pengeluaran = pengeluaranService.ambil(id, principal.getName());
        if (pengeluaran.isEmpty()) return tidakDitemukan(pesan);

        pengeluaranService.hapus(pengeluaran.get());
        pesan.addFlashAttribute("pesanSukses", "Pengeluaran " + id + " sudah dihapus");
        return keBulan(pengeluaran.get().getTglPengeluaran(), pesan);
    }

    // kembali ke bulan catatan tersebut, supaya hasilnya langsung terlihat
    private String keBulan(LocalDate tanggal, RedirectAttributes pesan) {
        pesan.addAttribute("bulan", YearMonth.from(tanggal).toString());
        return "redirect:/staff/pengeluaran";
    }

    private String tidakDitemukan(RedirectAttributes pesan) {
        pesan.addFlashAttribute("pesanError", "Pengeluaran tidak ditemukan");
        return "redirect:/staff/pengeluaran";
    }
}
