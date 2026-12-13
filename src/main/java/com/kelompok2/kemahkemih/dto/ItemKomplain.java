package com.kelompok2.kemahkemih.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

// isian untuk satu barang di form komplain: jumlah, keterangan, dan fotonya
public class ItemKomplain {

    // tidak dipakai kalau memilih "Masalah lain"
    @NotNull(message = "Isi jumlah yang bermasalah")
    @Min(value = 1, message = "Minimal 1 unit")
    private Integer jumlah = 1;

    @NotBlank(message = "Keterangan wajib diisi")
    @Size(max = 1000, message = "Keterangan maksimal 1000 karakter")
    private String isi;

    private MultipartFile foto; // wajib kalau pelanggan mengomplain barang

    public Integer getJumlah() {
        return jumlah;
    }

    public String getIsi() {
        return isi;
    }

    public MultipartFile getFoto() {
        return foto;
    }

    public void setJumlah(Integer jumlah) {
        this.jumlah = jumlah;
    }

    // browser mengirim baris baru sebagai 2 karakter (\r\n), disamakan supaya hitungan 1000 karakter pas
    public void setIsi(String isi) {
        this.isi = isi == null ? null : isi.replace("\r\n", "\n");
    }

    public void setFoto(MultipartFile foto) {
        this.foto = foto;
    }
}
