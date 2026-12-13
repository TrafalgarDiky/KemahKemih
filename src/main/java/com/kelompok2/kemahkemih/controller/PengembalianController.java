package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.dto.PengembalianForm;
import com.kelompok2.kemahkemih.model.Pengembalian;
import com.kelompok2.kemahkemih.model.Penyewaan;
import com.kelompok2.kemahkemih.service.KomplainService;
import com.kelompok2.kemahkemih.service.PengembalianService;
import com.kelompok2.kemahkemih.service.PenyewaanService;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// Transaksi Pengembalian: barang yang belum kembali, catat pengembalian, dan denda
@Controller
@RequestMapping("/staff/pengembalian")
public class PengembalianController {

    private final PengembalianService pengembalianService;
    private final PenyewaanService penyewaanService;
    private final KomplainService komplainService;

    public PengembalianController(PengembalianService pengembalianService, PenyewaanService penyewaanService,
                                  KomplainService komplainService) {
        this.pengembalianService = pengembalianService;
        this.penyewaanService = penyewaanService;
        this.komplainService = komplainService;
    }

    @GetMapping
    public String daftar(@RequestParam(defaultValue = "") String cari,
                         @RequestParam(defaultValue = "") String denda, Model model) {
        List<Penyewaan> belumKembali = pengembalianService.belumKembali();
        Map<String, Long> sisaHari = new HashMap<>(); // id pesanan -> sisa hari
        belumKembali.forEach(p -> sisaHari.put(p.getIdPenyewaan(), pengembalianService.sisaHari(p)));

        model.addAttribute("belumKembali", belumKembali);
        model.addAttribute("sisaHari", sisaHari);
        model.addAttribute("riwayat", pengembalianService.cari(cari, "belum".equals(denda)));
        model.addAttribute("cari", cari);
        model.addAttribute("denda", denda);
        return "staff/pengembalian";
    }

    // ================= CATAT PENGEMBALIAN =================

    @GetMapping("/tambah")
    public String formTambah(@RequestParam(defaultValue = "") String idPenyewaan, Model model,
                             RedirectAttributes pesan) {
        // belum memilih pesanan: pilih dulu dari daftar barang yang belum kembali
        if (idPenyewaan.isBlank()) return "redirect:/staff/pengembalian";

        Optional<Penyewaan> penyewaan = cariYangDisewa(idPenyewaan);
        if (penyewaan.isEmpty()) return tolak(pesan);

        PengembalianForm form = new PengembalianForm();
        form.setIdPenyewaan(idPenyewaan);
        form.setTglKembali(LocalDate.now());
        model.addAttribute("form", form);
        return tampilkanForm(penyewaan.get(), model);
    }

    @PostMapping("/tambah")
    public String prosesTambah(@Valid @ModelAttribute("form") PengembalianForm form, BindingResult result,
                               Model model, Principal principal, RedirectAttributes pesan) {
        Optional<Penyewaan> penyewaan = cariYangDisewa(form.getIdPenyewaan());
        if (penyewaan.isEmpty()) return tolak(pesan);

        cekTanggal(form, penyewaan.get(), result);
        cekKeterangan(form, result);
        if (result.hasErrors()) return tampilkanForm(penyewaan.get(), model);

        try {
            String id = pengembalianService.catat(form, principal.getName());
            pesan.addFlashAttribute("pesanSukses", "Pengembalian " + id + " tercatat, pesanan selesai");
            return "redirect:/staff/pengembalian/" + id;
        } catch (PesananException e) {
            model.addAttribute("pesanError", e.getMessage());
        } catch (DataIntegrityViolationException e) { // nomor KB yang sama dipakai staff lain di saat bersamaan
            model.addAttribute("pesanError", "Pengembalian belum tersimpan, coba simpan sekali lagi");
        }
        return tampilkanForm(penyewaan.get(), model);
    }

    private Optional<Penyewaan> cariYangDisewa(String idPenyewaan) {
        if (idPenyewaan == null) return Optional.empty();
        return penyewaanService.ambil(idPenyewaan).filter(p -> "Disewa".equals(p.getStatus()));
    }

    private String tolak(RedirectAttributes pesan) {
        pesan.addFlashAttribute("pesanError", "Pesanan itu tidak sedang disewa, jadi tidak bisa dikembalikan");
        return "redirect:/staff/pengembalian";
    }

    private void cekTanggal(PengembalianForm form, Penyewaan p, BindingResult result) {
        LocalDate kembali = form.getTglKembali();
        if (kembali == null) return;
        if (kembali.isAfter(LocalDate.now())) {
            result.rejectValue("tglKembali", "depan", "Tanggal kembali tidak boleh di masa depan");
        } else if (kembali.isBefore(p.getTglPesan().toLocalDate())) {
            result.rejectValue("tglKembali", "lewat", "Tanggal kembali tidak boleh sebelum tanggal pesan");
        }
    }

    // denda rusak harus ada alasannya
    private void cekKeterangan(PengembalianForm form, BindingResult result) {
        boolean adaDenda = form.getDendaKerusakan() != null && form.getDendaKerusakan() > 0;
        boolean kosong = form.getKeteranganKerusakan() == null || form.getKeteranganKerusakan().isBlank();
        if (adaDenda && kosong) {
            result.rejectValue("keteranganKerusakan", "kosong", "Jelaskan kerusakan yang didenda");
        }
    }

    private String tampilkanForm(Penyewaan p, Model model) {
        model.addAttribute("p", p);
        model.addAttribute("sewaPerHari", pengembalianService.sewaPerHari(p));
        model.addAttribute("hariIni", LocalDate.now());
        model.addAttribute("penggantian", komplainService.penggantian(p));
        return "staff/pengembalian-form";
    }

    // ================= DETAIL DAN DENDA =================

    @GetMapping("/{id}")
    public String detail(@PathVariable String id, Model model, RedirectAttributes pesan) {
        Optional<Pengembalian> pengembalian = pengembalianService.ambil(id);
        if (pengembalian.isEmpty()) {
            pesan.addFlashAttribute("pesanError", "Pengembalian tidak ditemukan");
            return "redirect:/staff/pengembalian";
        }
        model.addAttribute("k", pengembalian.get());
        model.addAttribute("p", pengembalian.get().getPenyewaan());
        return "staff/pengembalian-detail";
    }

    @PostMapping("/{id}/bayar-denda")
    public String bayarDenda(@PathVariable String id, @RequestParam(defaultValue = "") String metode,
                             RedirectAttributes pesan) {
        try {
            pengembalianService.bayarDenda(id, metode);
            pesan.addFlashAttribute("pesanSukses", "Denda sudah dibayar");
        } catch (PesananException e) {
            pesan.addFlashAttribute("pesanError", e.getMessage());
        }
        pesan.addAttribute("id", id);
        return "redirect:/staff/pengembalian/{id}";
    }
}
