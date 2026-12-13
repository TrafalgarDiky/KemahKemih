package com.kelompok2.kemahkemih.dto;

import com.kelompok2.kemahkemih.model.Staff;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// isi form tambah / ubah staff. username dan password wajib hanya saat menambah (dicek di controller)
public class StaffForm {

    @NotBlank(message = "Nama wajib diisi")
    @Size(max = 100, message = "Nama maksimal 100 karakter")
    private String namaStaff;

    @NotBlank(message = "No. HP wajib diisi")
    @Pattern(regexp = "|08\\d{8,11}", message = "No. HP diawali 08, 10-13 digit")
    private String noHp;

    @Pattern(regexp = "|[a-zA-Z0-9_]{4,50}", message = "Username 4-50 karakter, hanya huruf, angka, dan _")
    private String username;

    // tanda kosong di depan (|...) artinya boleh dikosongkan
    @Pattern(regexp = "|[\\x21-\\x7E]{6,50}", message = "Password 6-50 karakter tanpa spasi")
    private String password;

    public static StaffForm dari(Staff staff) {
        StaffForm form = new StaffForm();
        form.namaStaff = staff.getNamaStaff();
        form.noHp = staff.getNoHp();
        return form;
    }

    public String getNamaStaff() {
        return namaStaff;
    }

    public String getNoHp() {
        return noHp;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public void setNamaStaff(String namaStaff) {
        this.namaStaff = namaStaff;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
