package com.kelompok2.kemahkemih.dto;

import com.kelompok2.kemahkemih.model.Barang;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

// isi form tambah / ubah barang
public class BarangForm {

    @NotBlank(message = "Nama barang wajib diisi")
    @Size(max = 100, message = "Nama maksimal 100 karakter")
    private String namaBarang;

    @NotBlank(message = "Pilih kategori")
    @Pattern(regexp = "|Tenda|Carrier|Tidur|Masak|Jacket|Alas Kaki|Lainnya", message = "Kategori tidak dikenal")
    private String kategori;

    @Size(max = 2000, message = "Deskripsi maksimal 2000 karakter")
    private String deskripsi;

    @NotNull(message = "Harga wajib diisi")
    @Min(value = 1000, message = "Harga minimal Rp 1.000")
    @Max(value = 10_000_000, message = "Harga maksimal Rp 10.000.000")
    private Integer hargaSewaPerHari;

    @NotNull(message = "Stok wajib diisi")
    @Min(value = 0, message = "Stok tidak boleh minus")
    @Max(value = 10_000, message = "Stok maksimal 10.000")
    private Integer stok;

    private MultipartFile fileFoto;  // boleh kosong

    // isi form dengan data barang yang mau diubah
    public static BarangForm dari(Barang barang) {
        BarangForm form = new BarangForm();
        form.setNamaBarang(barang.getNamaBarang());
        form.setKategori(barang.getKategori());
        form.setDeskripsi(barang.getDeskripsi());
        form.setHargaSewaPerHari(barang.getHargaSewaPerHari());
        form.setStok(barang.getStok());
        return form;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public String getKategori() {
        return kategori;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public Integer getHargaSewaPerHari() {
        return hargaSewaPerHari;
    }

    public Integer getStok() {
        return stok;
    }

    public MultipartFile getFileFoto() {
        return fileFoto;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public void setHargaSewaPerHari(Integer hargaSewaPerHari) {
        this.hargaSewaPerHari = hargaSewaPerHari;
    }

    public void setStok(Integer stok) {
        this.stok = stok;
    }

    public void setFileFoto(MultipartFile fileFoto) {
        this.fileFoto = fileFoto;
    }
}
