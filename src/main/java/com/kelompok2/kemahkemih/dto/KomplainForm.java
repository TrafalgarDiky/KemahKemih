package com.kelompok2.kemahkemih.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// isi form komplain
public class KomplainForm {

    @NotBlank(message = "Pilih pesanan")
    private String idPenyewaan;

    @NotBlank(message = "Isi komplain wajib diisi")
    @Size(max = 1000, message = "Komplain maksimal 1000 karakter")
    private String isiKomplain;

    public String getIdPenyewaan() {
        return idPenyewaan;
    }

    public String getIsiKomplain() {
        return isiKomplain;
    }

    public void setIdPenyewaan(String idPenyewaan) {
        this.idPenyewaan = idPenyewaan;
    }

    // browser mengirim baris baru sebagai 2 karakter (\r\n), disamakan supaya hitungan 1000 karakter pas
    public void setIsiKomplain(String isiKomplain) {
        this.isiKomplain = isiKomplain == null ? null : isiKomplain.replace("\r\n", "\n");
    }
}
