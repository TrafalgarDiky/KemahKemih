package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.repository.AkunRepository;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import java.security.Principal;

// menitipkan nama & role yang sedang login ke SEMUA halaman
@ControllerAdvice
public class InfoLoginAdvice {

    private final AkunRepository akunRepository;

    public InfoLoginAdvice(AkunRepository akunRepository) {
        this.akunRepository = akunRepository;
    }

    @ModelAttribute
    public void tambahInfoLogin(Model model, Principal principal) {
        if (principal == null) return; // belum login

        akunRepository.findByUsername(principal.getName()).ifPresent(akun -> {
            String nama = (akun.getStaff() != null)
                    ? akun.getStaff().getNamaStaff()
                    : akun.getPelanggan().getNamaPelanggan();

            String label = switch (akun.getRole()) {
                case "PEMILIK" -> "Pemilik";
                case "KARYAWAN" -> "Karyawan";
                default -> "Pelanggan";
            };

            model.addAttribute("namaLogin", nama);
            model.addAttribute("roleLogin", akun.getRole());
            model.addAttribute("roleLabel", label);
        });
    }
}