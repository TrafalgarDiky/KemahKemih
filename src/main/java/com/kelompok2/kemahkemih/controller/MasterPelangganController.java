package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.dto.PelangganForm;
import com.kelompok2.kemahkemih.model.Pelanggan;
import com.kelompok2.kemahkemih.service.MasterPelangganService;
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
import java.util.Optional;

// Master Pelanggan: dikelola staff (berbeda dengan PelangganController, yaitu halaman milik pelanggan)
@Controller
@RequestMapping("/staff/pelanggan")
public class MasterPelangganController {

    private static final String KE_DAFTAR = "redirect:/staff/pelanggan";

    private final MasterPelangganService pelangganService;

    public MasterPelangganController(MasterPelangganService pelangganService) {
        this.pelangganService = pelangganService;
    }

    @GetMapping
    public String daftar(@RequestParam(defaultValue = "") String cari, Model model) {
        model.addAttribute("daftarPelanggan", pelangganService.cari(cari));
        model.addAttribute("usernameAkun", pelangganService.usernamePerKtp());
        model.addAttribute("jumlahSewa", pelangganService.jumlahSewaPerKtp());
        model.addAttribute("cari", cari);
        return "staff/pelanggan";
    }

    @GetMapping("/tambah")
    public String formTambah(Model model) {
        model.addAttribute("form", new PelangganForm());
        return "staff/pelanggan-form";
    }

    @PostMapping("/tambah")
    public String prosesTambah(@Valid @ModelAttribute("form") PelangganForm form, BindingResult result,
                               RedirectAttributes pesan) {
        if (form.getNoKtp() != null && pelangganService.sudahTerdaftar(form.getNoKtp())) {
            result.rejectValue("noKtp", "duplikat", "No. KTP ini sudah terdaftar");
        }
        if (result.hasErrors()) return "staff/pelanggan-form";

        pelangganService.tambah(form);
        pesan.addFlashAttribute("pesanSukses", form.getNamaPelanggan() + " berhasil ditambahkan");
        return KE_DAFTAR;
    }

    @GetMapping("/{noKtp}/ubah")
    public String formUbah(@PathVariable String noKtp, Model model, RedirectAttributes pesan) {
        Optional<Pelanggan> pelanggan = pelangganService.ambil(noKtp);
        if (pelanggan.isEmpty()) return tidakDitemukan(pesan);

        model.addAttribute("pelanggan", pelanggan.get());
        model.addAttribute("form", PelangganForm.dari(pelanggan.get()));
        return "staff/pelanggan-form";
    }

    @PostMapping("/{noKtp}/ubah")
    public String prosesUbah(@PathVariable String noKtp,
                             @Valid @ModelAttribute("form") PelangganForm form, BindingResult result,
                             Model model, RedirectAttributes pesan) {
        Optional<Pelanggan> pelanggan = pelangganService.ambil(noKtp);
        if (pelanggan.isEmpty()) return tidakDitemukan(pesan);

        if (result.hasErrors()) {
            model.addAttribute("pelanggan", pelanggan.get());
            return "staff/pelanggan-form";
        }

        pelangganService.ubah(pelanggan.get(), form);
        pesan.addFlashAttribute("pesanSukses", "Data " + form.getNamaPelanggan() + " tersimpan");
        return KE_DAFTAR;
    }

    @PostMapping("/{noKtp}/hapus")
    public String hapus(@PathVariable String noKtp, RedirectAttributes pesan) {
        Optional<Pelanggan> pelanggan = pelangganService.ambil(noKtp);
        if (pelanggan.isEmpty()) return tidakDitemukan(pesan);

        String nama = pelanggan.get().getNamaPelanggan();
        if (pelangganService.hapus(pelanggan.get())) {
            pesan.addFlashAttribute("pesanSukses", nama + " sudah dihapus");
        } else {
            pesan.addFlashAttribute("pesanError", nama
                    + " tidak bisa dihapus karena masih punya akun atau riwayat penyewaan");
        }
        return KE_DAFTAR;
    }

    private String tidakDitemukan(RedirectAttributes pesan) {
        pesan.addFlashAttribute("pesanError", "Pelanggan tidak ditemukan");
        return KE_DAFTAR;
    }
}
