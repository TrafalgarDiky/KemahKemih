package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.dto.GantiPasswordForm;
import com.kelompok2.kemahkemih.dto.PelangganForm;
import com.kelompok2.kemahkemih.model.Akun;
import com.kelompok2.kemahkemih.service.ProfilService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;

// Profil pelanggan: satu halaman dengan dua form, data diri dan password
@Controller
@RequestMapping("/pelanggan/profil")
public class ProfilController {

    private final ProfilService profilService;

    public ProfilController(ProfilService profilService) {
        this.profilService = profilService;
    }

    @GetMapping
    public String profil(Model model, Principal principal) {
        return tampilkan(model, principal);
    }

    @PostMapping
    public String ubahData(@Valid @ModelAttribute("form") PelangganForm form, BindingResult result,
                           Model model, Principal principal, RedirectAttributes pesan) {
        if (result.hasErrors()) return tampilkan(model, principal);

        profilService.ubahData(principal.getName(), form);
        pesan.addFlashAttribute("pesanSukses", "Profil tersimpan");
        return "redirect:/pelanggan/profil";
    }

    @PostMapping("/password")
    public String gantiPassword(@Valid @ModelAttribute("sandi") GantiPasswordForm sandi, BindingResult result,
                                Model model, Principal principal, RedirectAttributes pesan) {
        if (!result.hasErrors()) cekPassword(sandi, result, principal.getName());
        if (result.hasErrors()) return tampilkan(model, principal);

        profilService.gantiPassword(principal.getName(), sandi.getPasswordBaru());
        pesan.addFlashAttribute("pesanSukses", "Password sudah diganti. Pakai password baru saat masuk berikutnya");
        return "redirect:/pelanggan/profil";
    }

    private void cekPassword(GantiPasswordForm sandi, BindingResult result, String username) {
        if (!sandi.getPasswordBaru().equals(sandi.getKonfirmasi())) {
            result.rejectValue("konfirmasi", "tidakSama", "Password baru tidak sama");
        }
        if (!profilService.passwordCocok(username, sandi.getPasswordLama())) {
            result.rejectValue("passwordLama", "salah", "Password lama salah");
        } else if (sandi.getPasswordBaru().equals(sandi.getPasswordLama())) {
            result.rejectValue("passwordBaru", "sama", "Password baru harus berbeda dari yang lama");
        }
    }

    // form yang baru saja gagal dikirim tetap dipakai, form satunya diisi dari awal
    private String tampilkan(Model model, Principal principal) {
        Akun akun = profilService.akun(principal.getName());
        model.addAttribute("akun", akun);
        if (!model.containsAttribute("form")) model.addAttribute("form", PelangganForm.dari(akun.getPelanggan()));
        if (!model.containsAttribute("sandi")) model.addAttribute("sandi", new GantiPasswordForm());
        return "pelanggan/profil";
    }
}
