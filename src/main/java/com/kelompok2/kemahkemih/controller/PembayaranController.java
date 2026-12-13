package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.model.Pengembalian;
import com.kelompok2.kemahkemih.model.Penyewaan;
import com.kelompok2.kemahkemih.service.FotoService;
import com.kelompok2.kemahkemih.service.PengembalianService;
import com.kelompok2.kemahkemih.service.PenyewaanService;
import com.kelompok2.kemahkemih.service.PesananException;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;
import java.util.Optional;

// pembayaran pesanan dan denda: pelanggan mengirim bukti, staff dan pemilik pesanan bisa melihatnya
@Controller
public class PembayaranController {

    private final PenyewaanService penyewaanService;
    private final PengembalianService pengembalianService;
    private final FotoService fotoService;

    public PembayaranController(PenyewaanService penyewaanService, PengembalianService pengembalianService,
                                FotoService fotoService) {
        this.penyewaanService = penyewaanService;
        this.pengembalianService = pengembalianService;
        this.fotoService = fotoService;
    }

    @GetMapping("/pelanggan/pesanan/{id}/bayar")
    public String halamanBayar(@PathVariable String id, Model model, Principal principal, RedirectAttributes pesan) {
        Optional<Penyewaan> penyewaan = penyewaanService.ambilMilik(id, principal.getName());
        if (penyewaan.isEmpty()) {
            pesan.addFlashAttribute("pesanError", "Pesanan tidak ditemukan");
            return "redirect:/pelanggan/pesanan";
        }
        model.addAttribute("p", penyewaan.get());
        model.addAttribute("tahap", penyewaanService.tahapBayar(penyewaan.get()));
        return "pelanggan/bayar";
    }

    // total = angka yang dilihat pelanggan saat membayar, untuk memastikan ongkir tidak berubah di tengah jalan
    @PostMapping("/pelanggan/pesanan/{id}/bayar")
    public String kirimBukti(@PathVariable String id, @RequestParam(required = false) MultipartFile fileBukti,
                             @RequestParam(defaultValue = "") String total,
                             Principal principal, RedirectAttributes pesan) {
        try {
            cekFile(fileBukti);
            penyewaanService.kirimBukti(id, fileBukti, total, principal.getName());
            pesan.addFlashAttribute("pesanSukses", "Bukti pembayaran terkirim");
        } catch (PesananException e) {
            pesan.addFlashAttribute("pesanError", e.getMessage());
        }
        pesan.addAttribute("id", id);
        return "redirect:/pelanggan/pesanan/{id}/bayar";
    }

    private void cekFile(MultipartFile fileBukti) {
        if (!fotoService.adaFile(fileBukti)) throw new PesananException("Pilih foto bukti pembayaran dulu");
        String error = fotoService.cekFoto(fileBukti);
        if (error != null) throw new PesananException(error);
    }

    // ================= DENDA =================

    @GetMapping("/pelanggan/pesanan/{id}/denda")
    public String halamanDenda(@PathVariable String id, Model model, Principal principal, RedirectAttributes pesan) {
        Optional<Pengembalian> pengembalian = pengembalianService.dendaMilik(id, principal.getName());
        if (pengembalian.isEmpty()) {
            pesan.addFlashAttribute("pesanError", "Denda tidak ditemukan");
            return "redirect:/pelanggan/pesanan";
        }
        model.addAttribute("k", pengembalian.get());
        model.addAttribute("p", pengembalian.get().getPenyewaan());
        model.addAttribute("tahap", pengembalianService.tahapDenda(pengembalian.get()));
        return "pelanggan/bayar-denda";
    }

    @PostMapping("/pelanggan/pesanan/{id}/denda")
    public String kirimBuktiDenda(@PathVariable String id, @RequestParam(required = false) MultipartFile fileBukti,
                                  @RequestParam(defaultValue = "") String total,
                                  Principal principal, RedirectAttributes pesan) {
        try {
            cekFile(fileBukti);
            pengembalianService.kirimBukti(id, fileBukti, total, principal.getName());
            pesan.addFlashAttribute("pesanSukses", "Bukti pembayaran denda terkirim");
        } catch (PesananException e) {
            pesan.addFlashAttribute("pesanError", e.getMessage());
        }
        pesan.addAttribute("id", id);
        return "redirect:/pelanggan/pesanan/{id}/denda";
    }

    // ================= MELIHAT FILE BUKTI =================
    // folder bukti-bayar/ tidak punya alamat publik, jadi filenya hanya keluar lewat method di bawah ini

    @GetMapping("/pelanggan/pesanan/{id}/bukti")
    public ResponseEntity<Resource> buktiUntukPelanggan(@PathVariable String id, Principal principal) {
        return kirimFile(penyewaanService.ambilMilik(id, principal.getName()).map(Penyewaan::getBuktiBayar));
    }

    @GetMapping("/staff/penyewaan/{id}/bukti")
    public ResponseEntity<Resource> buktiUntukStaff(@PathVariable String id) {
        return kirimFile(penyewaanService.ambil(id).map(Penyewaan::getBuktiBayar));
    }

    @GetMapping("/pelanggan/pesanan/{id}/denda/bukti")
    public ResponseEntity<Resource> buktiDendaUntukPelanggan(@PathVariable String id, Principal principal) {
        return kirimFile(pengembalianService.dendaMilik(id, principal.getName()).map(Pengembalian::getBuktiBayarDenda));
    }

    @GetMapping("/staff/pengembalian/{id}/bukti")
    public ResponseEntity<Resource> buktiDendaUntukStaff(@PathVariable String id) {
        return kirimFile(pengembalianService.ambil(id).map(Pengembalian::getBuktiBayarDenda));
    }

    private ResponseEntity<Resource> kirimFile(Optional<String> namaFile) {
        return fotoService.tampilkanBukti(namaFile.orElse(null));
    }
}
