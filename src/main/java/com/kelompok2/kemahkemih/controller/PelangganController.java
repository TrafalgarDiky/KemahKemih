package com.kelompok2.kemahkemih.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/pelanggan")
public class PelangganController {

    @GetMapping("/beranda")
    public String beranda() {
        return "pelanggan/beranda";
    }
}