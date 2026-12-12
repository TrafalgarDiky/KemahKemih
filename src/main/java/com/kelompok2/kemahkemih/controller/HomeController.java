package com.kelompok2.kemahkemih.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/akses-ditolak")
    public String aksesDitolak() {
        return "akses-ditolak";
    }
}