package com.kelompok2.kemahkemih.model;

import jakarta.persistence.*;

@Entity
@Table(name = "barang")
public class Barang {

    @Id
    @Column(length = 10)
    private String idBarang;         // contoh: B001

    @Column(length = 100, nullable = false)
    private String namaBarang;

    @Column(length = 50)
    private String kategori;         // Tenda / Carrier / Tidur / Masak / Lainnya

    @Column(columnDefinition = "TEXT")
    private String deskripsi;

    @Column(length = 255)
    private String foto;             // nama file gambar

    @Column(nullable = false)
    private Integer hargaSewaPerHari;

    @Column(nullable = false)
    private Integer stok;

    public String getIdBarang() {
        return idBarang;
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

    public String getFoto() {
        return foto;
    }

    public Integer getHargaSewaPerHari() {
        return hargaSewaPerHari;
    }

    public Integer getStok() {
        return stok;
    }

    public void setIdBarang(String idBarang) {
        this.idBarang = idBarang;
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

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public void setHargaSewaPerHari(Integer hargaSewaPerHari) {
        this.hargaSewaPerHari = hargaSewaPerHari;
    }

    public void setStok(Integer stok) {
        this.stok = stok;
    }
    
}