package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.service.NotifikasiService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.security.Principal;

// dipanggil js/notifikasi.js. yang dikirim hanya potongan isi lonceng, bukan satu halaman penuh
@Controller
@RequestMapping("/staff/notifikasi")
public class NotifikasiController {

    private final NotifikasiService notifikasiService;

    public NotifikasiController(NotifikasiService notifikasiService) {
        this.notifikasiService = notifikasiService;
    }

    @GetMapping
    public String isi() {
        return "fragments/notifikasi :: isi";
    }

    @PostMapping("/dibaca")
    public String tandaiDibaca(@RequestParam Integer terakhir, Principal principal) {
        notifikasiService.tandaiDibaca(principal.getName(), terakhir);
        return "fragments/notifikasi :: isi";
    }

    @PostMapping("/hapus")
    public String hapusSemua(@RequestParam Integer terakhir, Principal principal) {
        notifikasiService.hapusSemua(principal.getName(), terakhir);
        return "fragments/notifikasi :: isi";
    }
}
