package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.dto.IsiKeranjang;
import com.kelompok2.kemahkemih.dto.PesanForm;
import com.kelompok2.kemahkemih.service.Keranjang;
import com.kelompok2.kemahkemih.service.KeranjangService;
import com.kelompok2.kemahkemih.service.PenyewaanService;
import com.kelompok2.kemahkemih.service.PesananException;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;
import java.time.temporal.ChronoUnit;
import java.util.List;

// langkah terakhir sebelum pesanan dibuat: cara terima, alamat, dan metode bayar
@Controller
@RequestMapping("/pelanggan/checkout")
public class CheckoutController {

    private final KeranjangService keranjangService;
    private final Keranjang keranjang;
    private final PenyewaanService penyewaanService;

    public CheckoutController(KeranjangService keranjangService, Keranjang keranjang,
                              PenyewaanService penyewaanService) {
        this.keranjangService = keranjangService;
        this.keranjang = keranjang;
        this.penyewaanService = penyewaanService;
    }

    // dijalankan sebelum method lain: barang dan tanggal selalu diambil dari keranjang
    @ModelAttribute("form")
    public PesanForm form(Principal principal) {
        PesanForm form = keranjangService.buatForm();
        form.setMetodeBayar("Transfer");
        form.setAlamatAntar(penyewaanService.pelangganLogin(principal.getName()).getAlamat());
        return form;
    }

    // hanya tiga isian ini yang diterima dari halaman checkout
    @InitBinder("form")
    public void batasiIsian(WebDataBinder binder) {
        binder.setAllowedFields("caraTerima", "alamatAntar", "metodeBayar");
    }

    @GetMapping
    public String lihat(@ModelAttribute("form") PesanForm form, Model model) {
        return tampilkan(form, model);
    }

    // total = angka yang dilihat pelanggan, untuk memastikan harga atau isi keranjang tidak berubah di tengah jalan
    @PostMapping
    public String buatPesanan(@Valid @ModelAttribute("form") PesanForm form, BindingResult result,
                              @RequestParam(defaultValue = "") String total,
                              Model model, Principal principal, RedirectAttributes pesan) {
        form.cekTanggalDanAlamat(result);
        if (form.diantar() && "Cash".equals(form.getMetodeBayar())) {
            result.rejectValue("metodeBayar", "cashDiantar", "Cash hanya untuk barang yang diambil di toko");
        }
        if (result.hasFieldErrors("tglSewa") || result.hasFieldErrors("tglKembali")) {
            pesan.addFlashAttribute("pesanError", "Periksa lagi tanggal sewanya");
            return "redirect:/pelanggan/keranjang";
        }
        if (result.hasErrors()) return tampilkan(form, model);

        if (!total.equals(String.valueOf(hitungTotal(keranjangService.isi(), form)))) {
            model.addAttribute("pesanError", "Harga atau isi keranjang baru saja berubah. Periksa lagi sebelum memesan");
            return tampilkan(form, model);
        }
        try {
            String id = penyewaanService.buatOnline(form, principal.getName());
            keranjang.kosongkan();
            pesan.addFlashAttribute("pesanSukses", "Pesanan " + id + " berhasil dibuat");
            return "redirect:/pelanggan/pesanan/" + id + "/bayar";
        } catch (PesananException e) {
            model.addAttribute("pesanError", e.getMessage()); // misalnya stok keburu habis
        } catch (DataIntegrityViolationException e) { // nomor SW yang sama dipakai orang lain di saat bersamaan
            model.addAttribute("pesanError", "Pesanan belum tersimpan, coba kirim sekali lagi");
        }
        return tampilkan(form, model);
    }

    private String tampilkan(PesanForm form, Model model) {
        List<IsiKeranjang> isi = keranjangService.isi();
        if (isi.isEmpty() || lamaSewa(form) < 1) return "redirect:/pelanggan/keranjang";

        // barang kurang dari batas minimal: pilihan "Diantar" dimatikan, jadi dikembalikan ke ambil di toko
        boolean bolehDiantar = form.totalUnit() >= penyewaanService.minimalAntar();
        if (!bolehDiantar) form.setCaraTerima("Ambil di Toko");

        model.addAttribute("bolehDiantar", bolehDiantar);
        model.addAttribute("isiKeranjang", isi);
        model.addAttribute("lamaSewa", lamaSewa(form));
        model.addAttribute("total", hitungTotal(isi, form));
        return "pelanggan/checkout";
    }

    // tanggal awal dan akhir sama-sama dihitung: 18-20 Des = 3 hari
    private long lamaSewa(PesanForm form) {
        return ChronoUnit.DAYS.between(form.getTglSewa(), form.getTglKembali()) + 1;
    }

    private long hitungTotal(List<IsiKeranjang> isi, PesanForm form) {
        return isi.stream().mapToLong(IsiKeranjang::subtotalPerHari).sum() * lamaSewa(form);
    }
}
