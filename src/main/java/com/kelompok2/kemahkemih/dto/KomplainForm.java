package com.kelompok2.kemahkemih.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

// isi form komplain, dipakai pelanggan maupun staff
public class KomplainForm {

    public static final String LAINNYA = "LAINNYA"; // masalahnya bukan soal barang, misalnya pengantaran

    @NotBlank(message = "Pilih pesanan")
    private String idPenyewaan;

    @NotBlank(message = "Pilih barang yang bermasalah")
    private String idBarang;

    // tidak dipakai kalau memilih "Masalah lain"
    @NotNull(message = "Isi jumlah yang bermasalah")
    @Min(value = 1, message = "Minimal 1 unit")
    private Integer jumlah = 1;

    @NotBlank(message = "Isi komplain wajib diisi")
    @Size(max = 1000, message = "Komplain maksimal 1000 karakter")
    private String isiKomplain;

    private MultipartFile fileFoto; // wajib kalau pelanggan mengomplain barang

    public boolean soalBarang() {
        return !LAINNYA.equals(idBarang);
    }

    public String getIdPenyewaan() {
        return idPenyewaan;
    }

    public String getIdBarang() {
        return idBarang;
    }

    public Integer getJumlah() {
        return jumlah;
    }

    public String getIsiKomplain() {
        return isiKomplain;
    }

    public MultipartFile getFileFoto() {
        return fileFoto;
    }

    public void setIdPenyewaan(String idPenyewaan) {
        this.idPenyewaan = idPenyewaan;
    }

    public void setIdBarang(String idBarang) {
        this.idBarang = idBarang;
    }

    public void setJumlah(Integer jumlah) {
        this.jumlah = jumlah;
    }

    // browser mengirim baris baru sebagai 2 karakter (\r\n), disamakan supaya hitungan 1000 karakter pas
    public void setIsiKomplain(String isiKomplain) {
        this.isiKomplain = isiKomplain == null ? null : isiKomplain.replace("\r\n", "\n");
    }

    public void setFileFoto(MultipartFile fileFoto) {
        this.fileFoto = fileFoto;
    }
}
