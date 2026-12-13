package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.dto.IsiKeranjang;
import com.kelompok2.kemahkemih.dto.PesanForm;
import com.kelompok2.kemahkemih.service.Keranjang;
import com.kelompok2.kemahkemih.service.KeranjangService;
import com.kelompok2.kemahkemih.service.PesananException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.net.URI;
import java.time.LocalDate;

// keranjang pelanggan: tambah, ubah jumlah dan tanggal, hapus, lalu lanjut ke checkout
@Controller
@RequestMapping("/pelanggan/keranjang")
public class KeranjangController {

    private static final String KE_KERANJANG = "redirect:/pelanggan/keranjang";

    private final KeranjangService keranjangService;
    private final Keranjang keranjang;

    public KeranjangController(KeranjangService keranjangService, Keranjang keranjang) {
        this.keranjangService = keranjangService;
        this.keranjang = keranjang;
    }

    @GetMapping
    public String lihat(Model model) {
        model.addAttribute("form", keranjangService.buatForm());
        return tampilkan(model);
    }

    private String tampilkan(Model model) {
        model.addAttribute("isiKeranjang", keranjangService.isi());
        model.addAttribute("hariIni", LocalDate.now());
        return "pelanggan/keranjang";
    }

    // langsung = true kalau tombolnya "Sewa sekarang"
    @PostMapping("/tambah")
    public String tambah(@RequestParam String idBarang,
                         @RequestParam(defaultValue = "1") String jumlah,
                         @RequestParam(defaultValue = "false") boolean langsung,
                         @RequestHeader(value = "Referer", required = false) String asal,
                         RedirectAttributes pesan) {
        try {
            if (!jumlah.matches("\\d{1,4}")) throw new PesananException("Jumlah harus berupa angka bulat");
            String nama = keranjangService.tambah(idBarang, Integer.parseInt(jumlah));
            if (langsung) return KE_KERANJANG;
            pesan.addFlashAttribute("pesanKeranjang", nama + " masuk keranjang");
        } catch (PesananException e) {
            pesan.addFlashAttribute("pesanKeranjang", e.getMessage());
            pesan.addFlashAttribute("gagal", true);
        }
        // #B001 = halaman kembali ke posisi kartu barang tadi, bukan ke paling atas
        return "redirect:" + halamanAsal(asal) + (idBarang.matches("\\w+") ? "#" + idBarang : "");
    }

    // kembali ke halaman tempat tombolnya diklik. hanya halaman pelanggan di situs ini yang diterima
    private String halamanAsal(String asal) {
        try {
            URI uri = URI.create(asal == null ? "" : asal);
            String path = uri.getRawPath();
            if (path != null && path.startsWith("/pelanggan/")) {
                return path + (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery());
            }
        } catch (IllegalArgumentException e) {
            // alamatnya tidak bisa dibaca, pakai katalog saja
        }
        return "/pelanggan/katalog";
    }

    // dipanggil keranjang.js setiap isian berubah, jadi tidak hilang walau pelanggan pindah halaman
    @PostMapping("/simpan")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void simpanOtomatis(@ModelAttribute("form") PesanForm form, BindingResult result) {
        keranjangService.simpan(form); // isian yang salah dilewati, dicek lagi saat checkout
    }

    @PostMapping("/{idBarang}/hapus")
    public String hapus(@PathVariable String idBarang) {
        keranjang.hapus(idBarang);
        return KE_KERANJANG;
    }

    // tombol "Checkout"
    @PostMapping
    public String lanjut(@Valid @ModelAttribute("form") PesanForm form, BindingResult result, Model model) {
        form.cekTanggalDanAlamat(result);
        for (IsiKeranjang i : keranjangService.isi()) {
            String id = i.barang().getIdBarang();
            String kolom = "jumlah[" + id + "]";
            Integer jumlah = form.getJumlah().get(id);
            boolean salah = jumlah == null || jumlah < 1 || jumlah > i.barang().getStok();
            if (salah && !result.hasFieldErrors(kolom)) result.rejectValue(kolom, "stok", "Jumlah tidak sesuai stok");
        }
        if (result.hasErrors()) return tampilkan(model);

        keranjangService.simpan(form);
        return "redirect:/pelanggan/checkout"; // kalau keranjang kosong, dikembalikan CheckoutController
    }
}
