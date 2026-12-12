package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.dto.DaftarForm;
import com.kelompok2.kemahkemih.service.PendaftaranService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class DaftarController {

    private final PendaftaranService pendaftaranService;

    public DaftarController(PendaftaranService pendaftaranService) {
        this.pendaftaranService = pendaftaranService;
    }

    // tampilkan form kosong
    @GetMapping("/daftar")
    public String formDaftar(Model model) {
        model.addAttribute("form", new DaftarForm());
        return "daftar";
    }

    // proses form
    @PostMapping("/daftar")
    public String prosesDaftar(@Valid @ModelAttribute("form") DaftarForm form,
                               BindingResult result) {

        // cek tambahan yang tidak bisa ditulis sebagai anotasi
        if (form.getPassword() != null && !form.getPassword().equals(form.getKonfirmasiPassword())) {
            result.rejectValue("konfirmasiPassword", "tidakSama", "Konfirmasi password tidak sama");
        }
        if (form.getNoKtp() != null && pendaftaranService.ktpSudahPunyaAkun(form.getNoKtp())) {
            result.rejectValue("noKtp", "duplikat", "No. KTP ini sudah punya akun, silakan masuk");
        }
        if (form.getUsername() != null && pendaftaranService.usernameSudahDipakai(form.getUsername())) {
            result.rejectValue("username", "duplikat", "Username sudah dipakai");
        }

        // ada error -> tampilkan lagi form-nya beserta pesan error
        if (result.hasErrors()) {
            return "daftar";
        }

        pendaftaranService.daftar(form);
        return "redirect:/login?daftar";
    }
}