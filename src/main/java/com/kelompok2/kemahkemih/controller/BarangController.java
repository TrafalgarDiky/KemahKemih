package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.dto.BarangForm;
import com.kelompok2.kemahkemih.model.Barang;
import com.kelompok2.kemahkemih.service.BarangService;
import com.kelompok2.kemahkemih.service.FotoService;
import jakarta.validation.Valid;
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
import java.util.List;
import java.util.Optional;

// Master Barang: daftar, tambah, ubah, hapus (pemilik dan karyawan)
@Controller
@RequestMapping("/staff/barang")
public class BarangController {

    private static final String KE_DAFTAR = "redirect:/staff/barang";

    private final BarangService barangService;
    private final FotoService fotoService;

    public BarangController(BarangService barangService, FotoService fotoService) {
        this.barangService = barangService;
        this.fotoService = fotoService;
    }

    // pilihan kategori dipakai di semua halaman barang
    @ModelAttribute("daftarKategori")
    public List<String> daftarKategori() {
        return BarangService.KATEGORI;
    }

    @GetMapping
    public String daftar(@RequestParam(defaultValue = "") String cari,
                         @RequestParam(defaultValue = "") String kategori,
                         Model model) {
        model.addAttribute("daftarBarang", barangService.cari(cari, kategori));
        model.addAttribute("cari", cari);
        model.addAttribute("kategori", kategori);
        return "staff/barang";
    }

    @GetMapping("/tambah")
    public String formTambah(Model model) {
        model.addAttribute("form", new BarangForm());
        return "staff/barang-form";
    }

    @PostMapping("/tambah")
    public String prosesTambah(@Valid @ModelAttribute("form") BarangForm form, BindingResult result,
                               RedirectAttributes pesan) {
        cekFoto(form, result);
        if (result.hasErrors()) return "staff/barang-form";

        Barang barang = barangService.tambah(form);
        pesan.addFlashAttribute("pesanSukses", barang.getNamaBarang() + " berhasil ditambahkan");
        return KE_DAFTAR;
    }

    @GetMapping("/{id}/ubah")
    public String formUbah(@PathVariable String id, Model model, RedirectAttributes pesan) {
        Optional<Barang> barang = barangService.ambil(id);
        if (barang.isEmpty()) return tidakDitemukan(pesan);

        model.addAttribute("barang", barang.get());
        model.addAttribute("form", BarangForm.dari(barang.get()));
        return "staff/barang-form";
    }

    @PostMapping("/{id}/ubah")
    public String prosesUbah(@PathVariable String id,
                             @Valid @ModelAttribute("form") BarangForm form, BindingResult result,
                             Model model, RedirectAttributes pesan) {
        Optional<Barang> barang = barangService.ambil(id);
        if (barang.isEmpty()) return tidakDitemukan(pesan);

        cekFoto(form, result);
        if (result.hasErrors()) {
            model.addAttribute("barang", barang.get());
            return "staff/barang-form";
        }

        barangService.ubah(barang.get(), form);
        pesan.addFlashAttribute("pesanSukses", "Perubahan " + form.getNamaBarang() + " tersimpan");
        return KE_DAFTAR;
    }

    @PostMapping("/{id}/hapus")
    public String hapus(@PathVariable String id, RedirectAttributes pesan) {
        Optional<Barang> barang = barangService.ambil(id);
        if (barang.isEmpty()) return tidakDitemukan(pesan);

        String nama = barang.get().getNamaBarang();
        if (barangService.hapus(barang.get())) {
            pesan.addFlashAttribute("pesanSukses", nama + " sudah dihapus");
        } else {
            pesan.addFlashAttribute("pesanError", nama
                    + " tidak bisa dihapus karena sudah tercatat di penyewaan. Ubah stoknya menjadi 0 kalau tidak disewakan lagi.");
        }
        return KE_DAFTAR;
    }

    // pengecekan file tidak bisa ditulis sebagai anotasi di BarangForm
    private void cekFoto(BarangForm form, BindingResult result) {
        String error = fotoService.cekFoto(form.getFileFoto());
        if (error != null) result.rejectValue("fileFoto", "fotoSalah", error);
    }

    private String tidakDitemukan(RedirectAttributes pesan) {
        pesan.addFlashAttribute("pesanError", "Barang tidak ditemukan");
        return KE_DAFTAR;
    }
}
