package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.service.PesananException;
import com.kelompok2.kemahkemih.service.ProfilService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.net.URI;
import java.security.Principal;

// upload foto profil, dipakai semua role
@Controller
public class FotoProfilController {

    private final ProfilService profilService;

    public FotoProfilController(ProfilService profilService) {
        this.profilService = profilService;
    }

    @PostMapping("/akun/foto")
    public String upload(@RequestParam(required = false) MultipartFile fotoProfil,
                         @RequestHeader(value = "Referer", required = false) String asal,
                         Principal principal, RedirectAttributes pesan) {
        try {
            profilService.gantiFoto(principal.getName(), fotoProfil);
            pesan.addFlashAttribute("pesanFoto", "Foto profil tersimpan");
        } catch (PesananException e) {
            pesan.addFlashAttribute("pesanFoto", e.getMessage());
            pesan.addFlashAttribute("fotoGagal", true);
        }
        return "redirect:" + halamanAsal(asal);
    }

    // staff kembali ke halaman yang sedang dibuka, pelanggan ke Profil (form uploadnya hanya ada di sana).
    // hanya halaman staff di situs ini yang diterima, supaya tidak bisa diarahkan ke situs lain
    private String halamanAsal(String asal) {
        if (asal != null) {
            try {
                URI uri = URI.create(asal);
                if (uri.getPath() != null && uri.getPath().matches("/(staff|pemilik)/[\\w/-]+")) {
                    return uri.getPath() + (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery());
                }
            } catch (IllegalArgumentException e) {
                // alamatnya tidak valid, pakai halaman bawaan
            }
        }
        return "/pelanggan/profil";
    }
}
