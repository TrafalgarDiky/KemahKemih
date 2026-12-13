package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.dto.PenyewaanForm;
import com.kelompok2.kemahkemih.model.Penyewaan;
import com.kelompok2.kemahkemih.service.BarangService;
import com.kelompok2.kemahkemih.service.MasterPelangganService;
import com.kelompok2.kemahkemih.service.PenyewaanService;
import com.kelompok2.kemahkemih.service.PesananException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;
import java.time.LocalDate;
import java.util.Optional;

// Transaksi Penyewaan: daftar, buat pesanan di toko, dan proses pesanan
@Controller
@RequestMapping("/staff/penyewaan")
public class PenyewaanController {

    private static final int MAKS_HARI = 30;

    private final PenyewaanService penyewaanService;
    private final BarangService barangService;
    private final MasterPelangganService pelangganService;

    public PenyewaanController(PenyewaanService penyewaanService, BarangService barangService,
                               MasterPelangganService pelangganService) {
        this.penyewaanService = penyewaanService;
        this.barangService = barangService;
        this.pelangganService = pelangganService;
    }

    @GetMapping
    public String daftar(@RequestParam(defaultValue = "") String cari,
                         @RequestParam(defaultValue = "") String status, Model model) {
        model.addAttribute("daftarPenyewaan", penyewaanService.cari(cari, status));
        model.addAttribute("daftarStatus", PenyewaanService.STATUS);
        model.addAttribute("cari", cari);
        model.addAttribute("status", status);
        return "staff/penyewaan";
    }

    // ================= BUAT PESANAN =================

    @GetMapping("/tambah")
    public String formTambah(Model model) {
        PenyewaanForm form = new PenyewaanForm();
        form.setTglSewa(LocalDate.now());
        form.setTglKembali(LocalDate.now().plusDays(1));
        model.addAttribute("form", form);
        return tampilkanForm(model);
    }

    @PostMapping("/tambah")
    public String prosesTambah(@Valid @ModelAttribute("form") PenyewaanForm form, BindingResult result,
                               Model model, Principal principal, RedirectAttributes pesan) {
        cekTanggal(form, result);
        if ("Diantar".equals(form.getCaraTerima())
                && (form.getAlamatAntar() == null || form.getAlamatAntar().isBlank())) {
            result.rejectValue("alamatAntar", "kosong", "Alamat antar wajib diisi");
        }
        if (result.hasErrors()) return tampilkanForm(model);

        try {
            String id = penyewaanService.buatDiToko(form, principal.getName());
            pesan.addFlashAttribute("pesanSukses", "Pesanan " + id + " berhasil dibuat");
            return "redirect:/staff/penyewaan/" + id;
        } catch (PesananException e) {
            model.addAttribute("pesanError", e.getMessage()); // misalnya stok tidak cukup
            return tampilkanForm(model);
        }
    }

    private void cekTanggal(PenyewaanForm form, BindingResult result) {
        LocalDate sewa = form.getTglSewa();
        LocalDate kembali = form.getTglKembali();
        if (sewa != null && sewa.isBefore(LocalDate.now())) {
            result.rejectValue("tglSewa", "lewat", "Tanggal sewa tidak boleh sudah lewat");
        }
        if (sewa == null || kembali == null) return;
        if (kembali.isBefore(sewa)) {
            result.rejectValue("tglKembali", "terbalik", "Tanggal kembali tidak boleh sebelum tanggal sewa");
        } else if (kembali.isAfter(sewa.plusDays(MAKS_HARI - 1))) {
            result.rejectValue("tglKembali", "kelamaan", "Maksimal sewa " + MAKS_HARI + " hari");
        }
    }

    private String tampilkanForm(Model model) {
        model.addAttribute("daftarBarang", barangService.cari("", ""));
        model.addAttribute("daftarPelanggan", pelangganService.cari(""));
        model.addAttribute("hariIni", LocalDate.now());
        return "staff/penyewaan-form";
    }

    // ================= DETAIL DAN PROSES =================

    @GetMapping("/{id}")
    public String detail(@PathVariable String id, Model model, RedirectAttributes pesan) {
        Optional<Penyewaan> penyewaan = penyewaanService.ambil(id);
        if (penyewaan.isEmpty()) {
            pesan.addFlashAttribute("pesanError", "Pesanan tidak ditemukan");
            return "redirect:/staff/penyewaan";
        }
        model.addAttribute("p", penyewaan.get());
        model.addAttribute("belumKeluar", penyewaanService.belumKeluar(penyewaan.get()));
        return "staff/penyewaan-detail";
    }

    @PostMapping("/{id}/terima-bayar")
    public String terimaBayar(@PathVariable String id, Principal principal, RedirectAttributes pesan) {
        return jalankan(id, pesan, "Pembayaran diterima, pesanan siap diproses",
                () -> penyewaanService.terimaPembayaran(id, principal.getName()));
    }

    @PostMapping("/{id}/tolak-bukti")
    public String tolakBukti(@PathVariable String id, Principal principal, RedirectAttributes pesan) {
        return jalankan(id, pesan, "Bukti ditolak, pelanggan perlu mengirim ulang",
                () -> penyewaanService.tolakBukti(id, principal.getName()));
    }

    @PostMapping("/{id}/ongkir")
    public String ongkir(@PathVariable String id, @RequestParam(defaultValue = "") String ongkir,
                         Principal principal, RedirectAttributes pesan) {
        return jalankan(id, pesan, "Ongkir diperbarui", () -> {
            if (!ongkir.matches("\\d{1,8}")) throw new PesananException("Ongkir harus berupa angka");
            penyewaanService.ubahOngkir(id, Integer.parseInt(ongkir), principal.getName());
        });
    }

    @PostMapping("/{id}/kirim")
    public String kirim(@PathVariable String id, Principal principal, RedirectAttributes pesan) {
        return jalankan(id, pesan, "Pesanan sedang diantar", () -> penyewaanService.kirim(id, principal.getName()));
    }

    @PostMapping("/{id}/serahkan")
    public String serahkan(@PathVariable String id, Principal principal, RedirectAttributes pesan) {
        return jalankan(id, pesan, "Barang sudah diterima pelanggan",
                () -> penyewaanService.serahkan(id, principal.getName()));
    }

    @PostMapping("/{id}/batalkan")
    public String batalkan(@PathVariable String id, Principal principal, RedirectAttributes pesan) {
        return jalankan(id, pesan, "Pesanan dibatalkan dan stok dikembalikan",
                () -> penyewaanService.batalkan(id, principal.getName()));
    }

    // semua tombol proses polanya sama: jalankan, siapkan pesan, kembali ke halaman detail
    private String jalankan(String id, RedirectAttributes pesan, String pesanSukses, Runnable aksi) {
        try {
            aksi.run();
            pesan.addFlashAttribute("pesanSukses", pesanSukses);
        } catch (PesananException e) {
            pesan.addFlashAttribute("pesanError", e.getMessage());
        }
        // {id} diisi lewat attribute supaya karakter aneh di URL aman
        pesan.addAttribute("id", id);
        return "redirect:/staff/penyewaan/{id}";
    }
}
