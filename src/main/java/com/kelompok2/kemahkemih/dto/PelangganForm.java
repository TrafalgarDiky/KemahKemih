package com.kelompok2.kemahkemih.dto;

import com.kelompok2.kemahkemih.model.Pelanggan;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// isi form tambah / ubah pelanggan oleh staff (tanpa username dan password)
public class PelangganForm {

    @NotBlank(message = "No. KTP wajib diisi")
    @Pattern(regexp = "|\\d{16}", message = "No. KTP harus 16 digit angka")
    private String noKtp;

    @NotBlank(message = "Nama wajib diisi")
    @Size(max = 100, message = "Nama maksimal 100 karakter")
    private String namaPelanggan;

    @NotBlank(message = "No. HP wajib diisi")
    @Pattern(regexp = "|08\\d{8,11}", message = "No. HP diawali 08, 10-13 digit")
    private String noHp;

    @Email(message = "Format email tidak valid")
    @Size(max = 100, message = "Email maksimal 100 karakter")
    private String email;

    @NotBlank(message = "Alamat wajib diisi")
    @Size(max = 255, message = "Alamat maksimal 255 karakter")
    private String alamat;

    // isi form dengan data pelanggan yang mau diubah
    public static PelangganForm dari(Pelanggan pelanggan) {
        PelangganForm form = new PelangganForm();
        form.setNoKtp(pelanggan.getNoKtp());
        form.setNamaPelanggan(pelanggan.getNamaPelanggan());
        form.setNoHp(pelanggan.getNoHp());
        form.setEmail(pelanggan.getEmail());
        form.setAlamat(pelanggan.getAlamat());
        return form;
    }

    public String getNoKtp() {
        return noKtp;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public String getNoHp() {
        return noHp;
    }

    public String getEmail() {
        return email;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setNoKtp(String noKtp) {
        this.noKtp = noKtp;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }
}
