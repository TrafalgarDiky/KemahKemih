package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.dto.PengembalianForm;
import com.kelompok2.kemahkemih.model.DetailPenyewaan;
import com.kelompok2.kemahkemih.model.Pengembalian;
import com.kelompok2.kemahkemih.model.Penyewaan;
import com.kelompok2.kemahkemih.service.KomplainService;
import com.kelompok2.kemahkemih.service.PendaftaranService;
import com.kelompok2.kemahkemih.service.PengembalianService;
import com.kelompok2.kemahkemih.service.PenyewaanService;
import com.kelompok2.kemahkemih.service.PesananException;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// Transaksi Pengembalian: barang yang belum kembali, catat pengembalian, dan denda
@Controller
@RequestMapping("/staff/pengembalian")
public class PengembalianController {

    private final PengembalianService pengembalianService;
    private final PenyewaanService penyewaanService;
    private final KomplainService komplainService;
    private final PendaftaranService pendaftaranService;

    public PengembalianController(PengembalianService pengembalianService, PenyewaanService penyewaanService,
                                  KomplainService komplainService, PendaftaranService pendaftaranService) {
        this.pengembalianService = pengembalianService;
        this.penyewaanService = penyewaanService;
        this.komplainService = komplainService;
        this.pendaftaranService = pendaftaranService;
    }

    @GetMapping
    public String daftar(@RequestParam(defaultValue = "") String cari,
                         @RequestParam(defaultValue = "") String denda, Model model) {
        List<Penyewaan> belumKembali = pengembalianService.belumKembali();
        Map<String, Long> sisaHari = new HashMap<>(); // id pesanan -> sisa hari
        belumKembali.forEach(p -> sisaHari.put(p.getIdPenyewaan(), pengembalianService.sisaHari(p)));

        model.addAttribute("belumKembali", belumKembali);
        model.addAttribute("sisaHari", sisaHari);
        model.addAttribute("riwayat", pengembalianService.cari(cari, "belum".equals(denda)));
        model.addAttribute("cari", cari);
        model.addAttribute("denda", denda);
        return "staff/pengembalian";
    }

    // ================= CATAT PENGEMBALIAN =================

    @GetMapping("/tambah")
    public String formTambah(@RequestParam(defaultValue = "") String idPenyewaan, Model model,
                             RedirectAttributes pesan) {
        // belum memilih pesanan: pilih dulu dari daftar barang yang belum kembali
        if (idPenyewaan.isBlank()) return "redirect:/staff/pengembalian";

        Optional<Penyewaan> penyewaan = cariYangDisewa(idPenyewaan);
        if (penyewaan.isEmpty()) return tolak(pesan);

        PengembalianForm form = new PengembalianForm();
        form.setIdPenyewaan(idPenyewaan);
        form.setTglKembali(LocalDate.now());
        model.addAttribute("form", form);
        return tampilkanForm(penyewaan.get(), model);
    }

    @PostMapping("/tambah")
    public String prosesTambah(@Valid @ModelAttribute("form") PengembalianForm form, BindingResult result,
                               Model model, Principal principal, RedirectAttributes pesan) {
        Optional<Penyewaan> penyewaan = cariYangDisewa(form.getIdPenyewaan());
        if (penyewaan.isEmpty()) return tolak(pesan);

        cekTanggal(form, penyewaan.get(), result);
        cekBarang(form, penyewaan.get(), result);
        if (result.hasErrors()) return tampilkanForm(penyewaan.get(), model);

        try {
            String id = pengembalianService.catat(form, principal.getName());
            pesan.addFlashAttribute("pesanSukses", "Pengembalian " + id + " tercatat, pesanan selesai");
            return "redirect:/staff/pengembalian/" + id;
        } catch (PesananException e) {
            model.addAttribute("pesanError", e.getMessage());
        } catch (DataIntegrityViolationException e) { // nomor KB yang sama dipakai staff lain di saat bersamaan
            model.addAttribute("pesanError", "Pengembalian belum tersimpan, coba simpan sekali lagi");
        }
        return tampilkanForm(penyewaan.get(), model);
    }

    // ================= UBAH DENDA =================

    @GetMapping("/{id}/ubah")
    public String formUbah(@PathVariable String id, Model model, RedirectAttributes pesan) {
        Optional<Pengembalian> pengembalian = cariYangBisaDiubah(id);
        if (pengembalian.isEmpty()) return tolakUbah(id, pesan);

        model.addAttribute("form", pengembalianService.formUbah(pengembalian.get()));
        return tampilkanFormUbah(pengembalian.get(), model);
    }

    @PostMapping("/{id}/ubah")
    public String prosesUbah(@PathVariable String id, @Valid @ModelAttribute("form") PengembalianForm form,
                             BindingResult result, Model model, RedirectAttributes pesan) {
        Optional<Pengembalian> pengembalian = cariYangBisaDiubah(id);
        if (pengembalian.isEmpty()) return tolakUbah(id, pesan);

        cekTanggal(form, pengembalian.get().getPenyewaan(), result);
        cekBarang(form, pengembalian.get().getPenyewaan(), result);
        if (result.hasErrors()) return tampilkanFormUbah(pengembalian.get(), model);

        return jalankan(id, pesan, "Perubahan denda tersimpan", () -> pengembalianService.ubah(id, form));
    }

    private Optional<Pengembalian> cariYangBisaDiubah(String id) {
        return pengembalianService.ambil(id).filter(pengembalianService::bisaDiubah);
    }

    private String tolakUbah(String id, RedirectAttributes pesan) {
        pesan.addFlashAttribute("pesanError", "Denda ini sudah tidak bisa diubah");
        pesan.addAttribute("id", id);
        return "redirect:/staff/pengembalian/{id}";
    }

    // formnya sama dengan form catat. adanya k menandakan sedang mengubah
    private String tampilkanFormUbah(Pengembalian k, Model model) {
        model.addAttribute("k", k);
        return tampilkanForm(k.getPenyewaan(), model);
    }

    // ================= PEMBANTU FORM =================

    private Optional<Penyewaan> cariYangDisewa(String idPenyewaan) {
        if (idPenyewaan == null) return Optional.empty();
        return penyewaanService.ambil(idPenyewaan).filter(p -> "Disewa".equals(p.getStatus()));
    }

    private String tolak(RedirectAttributes pesan) {
        pesan.addFlashAttribute("pesanError", "Pesanan itu tidak sedang disewa, jadi tidak bisa dikembalikan");
        return "redirect:/staff/pengembalian";
    }

    private void cekTanggal(PengembalianForm form, Penyewaan p, BindingResult result) {
        LocalDate kembali = form.getTglKembali();
        if (kembali == null) return;
        if (kembali.isAfter(LocalDate.now())) {
            result.rejectValue("tglKembali", "depan", "Tanggal kembali tidak boleh di masa depan");
        } else if (kembali.isBefore(p.getTglPesan().toLocalDate())) {
            result.rejectValue("tglKembali", "lewat", "Tanggal kembali tidak boleh sebelum tanggal pesan");
        }
    }

    // isian tiap barang. diulang dari isi pesanan, jadi id barang lain yang dikirim tidak ikut diproses
    private void cekBarang(PengembalianForm form, Penyewaan p, BindingResult result) {
        for (DetailPenyewaan d : p.getDetails()) {
            String kunci = "[" + d.getBarang().getIdBarang() + "]";
            Integer hilang = form.getHilang().get(d.getBarang().getIdBarang());
            Integer denda = form.getDenda().get(d.getBarang().getIdBarang());
            String catatan = form.getCatatan().get(d.getBarang().getIdBarang());

            if (hilang != null && (hilang < 0 || hilang > d.getJumlah())) {
                result.rejectValue("hilang" + kunci, "batas", "Isi antara 0 dan " + d.getJumlah());
            }
            if (denda != null && (denda < 0 || denda > PengembalianForm.MAKS_DENDA)) {
                result.rejectValue("denda" + kunci, "batas", "Denda antara Rp 0 dan Rp 100.000.000");
            }
            if (denda != null && denda > 0 && (catatan == null || catatan.isBlank())) {
                result.rejectValue("catatan" + kunci, "kosong", "Jelaskan alasan dendanya");
            }
            if (catatan != null && catatan.length() > PengembalianForm.MAKS_CATATAN) {
                result.rejectValue("catatan" + kunci, "panjang", "Catatan maksimal 200 karakter");
            }
        }

        boolean adaBiayaLain = form.getDendaLain() != null && form.getDendaLain() > 0;
        if (adaBiayaLain && (form.getKeteranganLain() == null || form.getKeteranganLain().isBlank())) {
            result.rejectValue("keteranganLain", "kosong", "Jelaskan biaya lainnya");
        }
    }

    // tanpa akun, pelanggan tidak bisa mengirim bukti sendiri
    private boolean punyaAkun(Penyewaan p) {
        return pendaftaranService.ktpSudahPunyaAkun(p.getPelanggan().getNoKtp());
    }

    private String tampilkanForm(Penyewaan p, Model model) {
        model.addAttribute("p", p);
        model.addAttribute("sewaPerHari", pengembalianService.sewaPerHari(p));
        model.addAttribute("hariIni", LocalDate.now());
        model.addAttribute("punyaAkun", punyaAkun(p));
        model.addAttribute("penggantian", komplainService.penggantian(p));
        model.addAttribute("komplainBelumSelesai", komplainService.belumSelesai(p));
        return "staff/pengembalian-form";
    }

    // ================= DETAIL DAN DENDA =================

    @GetMapping("/{id}")
    public String detail(@PathVariable String id, Model model, RedirectAttributes pesan) {
        Optional<Pengembalian> pengembalian = pengembalianService.ambil(id);
        if (pengembalian.isEmpty()) {
            pesan.addFlashAttribute("pesanError", "Pengembalian tidak ditemukan");
            return "redirect:/staff/pengembalian";
        }
        model.addAttribute("k", pengembalian.get());
        model.addAttribute("p", pengembalian.get().getPenyewaan());
        model.addAttribute("tahap", pengembalianService.tahapDenda(pengembalian.get()));
        model.addAttribute("bisaDiubah", pengembalianService.bisaDiubah(pengembalian.get()));
        model.addAttribute("punyaAkun", punyaAkun(pengembalian.get().getPenyewaan()));
        return "staff/pengembalian-detail";
    }

    @PostMapping("/{id}/metode")
    public String ubahMetode(@PathVariable String id, @RequestParam(defaultValue = "") String metode,
                             RedirectAttributes pesan) {
        return jalankan(id, pesan, "Metode bayar denda diubah menjadi " + metode,
                () -> pengembalianService.ubahMetode(id, metode));
    }

    @PostMapping("/{id}/bayar-denda")
    public String terimaDenda(@PathVariable String id, RedirectAttributes pesan) {
        return jalankan(id, pesan, "Denda sudah dibayar", () -> pengembalianService.terimaDenda(id));
    }

    @PostMapping("/{id}/tolak-bukti")
    public String tolakBukti(@PathVariable String id, RedirectAttributes pesan) {
        return jalankan(id, pesan, "Bukti ditolak, pelanggan perlu mengirim ulang",
                () -> pengembalianService.tolakBukti(id));
    }

    // semua aksi polanya sama: jalankan, tampilkan hasilnya, lalu kembali ke halaman detail
    private String jalankan(String id, RedirectAttributes pesan, String sukses, Runnable aksi) {
        try {
            aksi.run();
            pesan.addFlashAttribute("pesanSukses", sukses);
        } catch (PesananException e) {
            pesan.addFlashAttribute("pesanError", e.getMessage());
        }
        pesan.addAttribute("id", id);
        return "redirect:/staff/pengembalian/{id}";
    }
}
