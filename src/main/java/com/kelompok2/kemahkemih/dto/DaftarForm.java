package com.kelompok2.kemahkemih.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class DaftarForm {

    @NotBlank(message = "No. KTP wajib diisi")
    @Pattern(regexp = "\\d{16}", message = "No. KTP harus 16 digit angka")
    private String noKtp;

    @NotBlank(message = "Nama wajib diisi")
    @Size(max = 100, message = "Nama maksimal 100 karakter")
    private String namaPelanggan;

    @NotBlank(message = "No. HP wajib diisi")
    @Pattern(regexp = "08\\d{8,11}", message = "No. HP diawali 08, 10-13 digit")
    private String noHp;

    @Email(message = "Format email tidak valid")
    @Size(max = 100, message = "Email maksimal 100 karakter")
    private String email;

    @NotBlank(message = "Alamat wajib diisi")
    @Size(max = 255, message = "Alamat maksimal 255 karakter")
    private String alamat;

    @NotBlank(message = "Username wajib diisi")
    @Size(min = 4, max = 50, message = "Username 4-50 karakter")
    @Pattern(regexp = "[a-zA-Z0-9_]+", message = "Username hanya huruf, angka, dan _")
    private String username;

    @NotBlank(message = "Password wajib diisi")
    @Pattern(regexp = "|[\\x21-\\x7E]{6,50}", message = "Password 6-50 karakter tanpa spasi")
    private String password;

    @NotBlank(message = "Konfirmasi password wajib diisi")
    private String konfirmasiPassword;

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

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getKonfirmasiPassword() {
        return konfirmasiPassword;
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

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setKonfirmasiPassword(String konfirmasiPassword) {
        this.konfirmasiPassword = konfirmasiPassword;
    }
    
}