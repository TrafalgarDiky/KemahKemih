package com.kelompok2.kemahkemih.controller;

import com.kelompok2.kemahkemih.dto.StaffForm;
import com.kelompok2.kemahkemih.model.Staff;
import com.kelompok2.kemahkemih.service.MasterStaffService;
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
import java.util.Optional;

// Master Staff dan akun login karyawan, khusus pemilik (/pemilik/** dijaga SecurityConfig)
@Controller
@RequestMapping("/pemilik/staff")
public class MasterStaffController {

    private static final String KE_DAFTAR = "redirect:/pemilik/staff";
    private static final String FORM = "pemilik/staff-form";

    private final MasterStaffService staffService;

    public MasterStaffController(MasterStaffService staffService) {
        this.staffService = staffService;
    }

    @GetMapping
    public String daftar(Model model) {
        model.addAttribute("daftarStaff", staffService.semua());
        model.addAttribute("akun", staffService.akunPerStaff());
        return "pemilik/staff";
    }

    @GetMapping("/tambah")
    public String formTambah(Model model) {
        model.addAttribute("form", new StaffForm());
        return FORM;
    }

    @PostMapping("/tambah")
    public String prosesTambah(@Valid @ModelAttribute("form") StaffForm form, BindingResult result,
                               Model model, RedirectAttributes pesan) {
        if (kosong(form.getUsername())) {
            result.rejectValue("username", "kosong", "Username wajib diisi");
        } else if (staffService.usernameSudahDipakai(form.getUsername())) {
            result.rejectValue("username", "duplikat", "Username sudah dipakai");
        }
        if (kosong(form.getPassword())) {
            result.rejectValue("password", "kosong", "Password wajib diisi");
        }
        if (result.hasErrors()) return FORM;

        try {
            staffService.tambah(form);
        } catch (DataIntegrityViolationException e) { // nomor atau username yang sama disimpan di saat bersamaan
            model.addAttribute("pesanError", "Data belum tersimpan, coba simpan sekali lagi");
            return FORM;
        }
        pesan.addFlashAttribute("pesanSukses", form.getNamaStaff() + " berhasil ditambahkan dan sudah bisa masuk");
        return KE_DAFTAR;
    }

    @GetMapping("/{id}/ubah")
    public String formUbah(@PathVariable String id, Model model, RedirectAttributes pesan) {
        Optional<Staff> staff = staffService.ambil(id);
        if (staff.isEmpty()) return tidakDitemukan(pesan);
        model.addAttribute("form", StaffForm.dari(staff.get()));
        return tampilkanFormUbah(staff.get(), model);
    }

    @PostMapping("/{id}/ubah")
    public String prosesUbah(@PathVariable String id, @Valid @ModelAttribute("form") StaffForm form,
                             BindingResult result, Model model, RedirectAttributes pesan) {
        Optional<Staff> staff = staffService.ambil(id);
        if (staff.isEmpty()) return tidakDitemukan(pesan);
        if (result.hasErrors()) return tampilkanFormUbah(staff.get(), model);

        staffService.ubah(id, form);
        pesan.addFlashAttribute("pesanSukses", "Data " + form.getNamaStaff() + " tersimpan"
                + (kosong(form.getPassword()) ? "" : ", password sudah diganti"));
        return KE_DAFTAR;
    }

    @PostMapping("/{id}/status")
    public String status(@PathVariable String id, @RequestParam boolean aktif, RedirectAttributes pesan) {
        try {
            staffService.aturAktif(id, aktif);
            pesan.addFlashAttribute("pesanSukses", aktif ? "Akun diaktifkan, karyawan bisa masuk lagi"
                    : "Akun dinonaktifkan, karyawan tidak bisa masuk lagi");
        } catch (PesananException e) {
            pesan.addFlashAttribute("pesanError", e.getMessage());
        }
        return KE_DAFTAR;
    }

    @PostMapping("/{id}/hapus")
    public String hapus(@PathVariable String id, RedirectAttributes pesan) {
        try {
            staffService.hapus(id);
            pesan.addFlashAttribute("pesanSukses", "Karyawan dan akunnya sudah dihapus");
        } catch (PesananException e) {
            pesan.addFlashAttribute("pesanError", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            pesan.addFlashAttribute("pesanError",
                    "Karyawan ini tidak bisa dihapus karena sudah tercatat di transaksi. Nonaktifkan akunnya saja.");
        }
        return KE_DAFTAR;
    }

    private String tampilkanFormUbah(Staff staff, Model model) {
        model.addAttribute("staff", staff);
        model.addAttribute("akunStaff", staffService.akunPerStaff().get(staff.getIdStaff()));
        return FORM;
    }

    private boolean kosong(String isi) {
        return isi == null || isi.isEmpty();
    }

    private String tidakDitemukan(RedirectAttributes pesan) {
        pesan.addFlashAttribute("pesanError", "Staff tidak ditemukan");
        return KE_DAFTAR;
    }
}
