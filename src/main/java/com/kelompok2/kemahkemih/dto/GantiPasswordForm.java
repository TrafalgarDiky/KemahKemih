package com.kelompok2.kemahkemih.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class GantiPasswordForm {

    @NotBlank(message = "Password lama wajib diisi")
    private String passwordLama;

    @NotBlank(message = "Password baru wajib diisi")
    @Pattern(regexp = "|[\\x21-\\x7E]{6,50}", message = "Password 6-50 karakter tanpa spasi")
    private String passwordBaru;

    @NotBlank(message = "Ulangi password baru")
    private String konfirmasi;

    public String getPasswordLama() {
        return passwordLama;
    }

    public String getPasswordBaru() {
        return passwordBaru;
    }

    public String getKonfirmasi() {
        return konfirmasi;
    }

    public void setPasswordLama(String passwordLama) {
        this.passwordLama = passwordLama;
    }

    public void setPasswordBaru(String passwordBaru) {
        this.passwordBaru = passwordBaru;
    }

    public void setKonfirmasi(String konfirmasi) {
        this.konfirmasi = konfirmasi;
    }
}
