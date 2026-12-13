package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.repository.AkunRepository;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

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

            model.addAttribute("usernameLogin", akun.getUsername());
            model.addAttribute("namaLogin", nama);
            model.addAttribute("roleLogin", akun.getRole());
            model.addAttribute("roleLabel", label);
            model.addAttribute("fotoLogin", akun.getFotoProfil()); // null kalau belum upload

            // untuk baris atas (fragments/topbar.html)
            String[] kata = nama.trim().split("\\s+");
            model.addAttribute("namaDepan", kata[0]);
            model.addAttribute("inisialLogin", buatInisial(kata));
            model.addAttribute("sapaan", buatSapaan(LocalTime.now().getHour()));
            model.addAttribute("tanggalHariIni", LocalDate.now().format(
                    DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID"))));
        });
    }

    // "Agus Headlamp" -> "AH", "Suep" -> "SU"
    private String buatInisial(String[] kata) {
        String inisial = (kata.length > 1)
                ? kata[0].substring(0, 1) + kata[1].substring(0, 1)
                : kata[0].substring(0, Math.min(2, kata[0].length()));
        return inisial.toUpperCase();
    }

    private String buatSapaan(int jam) {
        if (jam >= 4 && jam < 11) return "Selamat pagi";
        if (jam >= 11 && jam < 15) return "Selamat siang";
        if (jam >= 15 && jam < 18) return "Selamat sore";
        return "Selamat malam";
    }
}