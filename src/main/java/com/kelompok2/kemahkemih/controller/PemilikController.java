package com.kelompok2.kemahkemih.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/pemilik")
public class PemilikController {

    @GetMapping("/laporan-laba")
    public String laporanLaba() {
        return "pemilik/laporan-laba";
    }
}