package com.kelompok2.kemahkemih.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "komplain")
public class Komplain {

    @Id
    @Column(length = 15)
    private String idKomplain;       // contoh: KP001

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_penyewaan", nullable = false)
    private Penyewaan penyewaan;

    @ManyToOne
    @JoinColumn(name = "id_staff")
    private Staff staff;             // boleh kosong (baru diajukan pelanggan)

    @ManyToOne
    @JoinColumn(name = "id_barang")
    private Barang barang;           // barang yang bermasalah, kosong kalau masalahnya bukan soal barang

    private Integer jumlah;          // unit yang bermasalah

    @Column(length = 255)
    private String fotoBukti;        // nama file foto

    @Column(length = 30)
    private String penyebab;         // Rusak sejak diterima / Salah kirim / Rusak karena pelanggan
                                     // terisi saat barang pengganti dikirim

    @Column(nullable = false)
    private LocalDate tglKomplain;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String isiKomplain;

    @Column(columnDefinition = "TEXT")
    private String tanggapan;

    @Column(length = 20, nullable = false)
    private String status = "Baru";  // Baru / Diproses / Pengganti Diantar / Selesai

    public String getIdKomplain() {
        return idKomplain;
    }

    public Penyewaan getPenyewaan() {
        return penyewaan;
    }

    public Staff getStaff() {
        return staff;
    }

    public Barang getBarang() {
        return barang;
    }

    public Integer getJumlah() {
        return jumlah;
    }

    public String getFotoBukti() {
        return fotoBukti;
    }

    public String getPenyebab() {
        return penyebab;
    }

    public LocalDate getTglKomplain() {
        return tglKomplain;
    }

    public String getIsiKomplain() {
        return isiKomplain;
    }

    public String getTanggapan() {
        return tanggapan;
    }

    public String getStatus() {
        return status;
    }

    public void setIdKomplain(String idKomplain) {
        this.idKomplain = idKomplain;
    }

    public void setPenyewaan(Penyewaan penyewaan) {
        this.penyewaan = penyewaan;
    }

    public void setStaff(Staff staff) {
        this.staff = staff;
    }

    public void setBarang(Barang barang) {
        this.barang = barang;
    }

    public void setJumlah(Integer jumlah) {
        this.jumlah = jumlah;
    }

    public void setFotoBukti(String fotoBukti) {
        this.fotoBukti = fotoBukti;
    }

    public void setPenyebab(String penyebab) {
        this.penyebab = penyebab;
    }

    public void setTglKomplain(LocalDate tglKomplain) {
        this.tglKomplain = tglKomplain;
    }

    public void setIsiKomplain(String isiKomplain) {
        this.isiKomplain = isiKomplain;
    }

    public void setTanggapan(String tanggapan) {
        this.tanggapan = tanggapan;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    
}