package com.kelompok2.kemahkemih.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "penyewaan")
public class Penyewaan {

    @Id
    @Column(length = 15)
    private String idPenyewaan;      // contoh: SW001

    @ManyToOne(optional = false)
    @JoinColumn(name = "no_ktp", nullable = false)
    private Pelanggan pelanggan;

    @ManyToOne
    @JoinColumn(name = "id_staff")
    private Staff staff;             // boleh kosong (pesanan online belum diproses)

    @Column(nullable = false)
    private LocalDateTime tglPesan;

    @Column(length = 10, nullable = false)
    private String sumberPesanan;    // Online / Toko

    @Column(length = 15, nullable = false)
    private String caraTerima;       // Ambil di Toko / Diantar

    @Column(length = 255)
    private String alamatAntar;

    @Column(nullable = false)
    private LocalDate tglSewa;

    @Column(nullable = false)
    private LocalDate tglRencanaKembali;

    @Column(nullable = false)
    private Integer lamaSewa;

    private Integer subtotalSewa;

    @Column(nullable = false)
    private Integer ongkir = 0;

    private Integer totalBiaya;

    @Column(length = 10)
    private String metodeBayar;      // Cash / Transfer / QRIS

    @Column(length = 25, nullable = false)
    private String statusBayar = "Belum Bayar";   // Belum Bayar / Menunggu Verifikasi / Lunas

    @Column(length = 255)
    private String buktiBayar;

    private LocalDateTime tglBayar;

    @Column(length = 25, nullable = false)
    private String status;           // Menunggu Pembayaran / Dipesan / Diantar / Disewa / Selesai / Dibatalkan

    // daftar barang dalam penyewaan ini (tidak membuat kolom baru)
    @OneToMany(mappedBy = "penyewaan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetailPenyewaan> details = new ArrayList<>();

    public String getIdPenyewaan() {
        return idPenyewaan;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public Staff getStaff() {
        return staff;
    }

    public LocalDateTime getTglPesan() {
        return tglPesan;
    }

    public String getSumberPesanan() {
        return sumberPesanan;
    }

    public String getCaraTerima() {
        return caraTerima;
    }

    public String getAlamatAntar() {
        return alamatAntar;
    }

    public LocalDate getTglSewa() {
        return tglSewa;
    }

    public LocalDate getTglRencanaKembali() {
        return tglRencanaKembali;
    }

    public Integer getLamaSewa() {
        return lamaSewa;
    }

    public Integer getSubtotalSewa() {
        return subtotalSewa;
    }

    public Integer getOngkir() {
        return ongkir;
    }

    public Integer getTotalBiaya() {
        return totalBiaya;
    }

    public String getMetodeBayar() {
        return metodeBayar;
    }

    public String getStatusBayar() {
        return statusBayar;
    }

    public String getBuktiBayar() {
        return buktiBayar;
    }

    public LocalDateTime getTglBayar() {
        return tglBayar;
    }

    public String getStatus() {
        return status;
    }

    public List<DetailPenyewaan> getDetails() {
        return details;
    }

    public void setIdPenyewaan(String idPenyewaan) {
        this.idPenyewaan = idPenyewaan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        this.pelanggan = pelanggan;
    }

    public void setStaff(Staff staff) {
        this.staff = staff;
    }

    public void setTglPesan(LocalDateTime tglPesan) {
        this.tglPesan = tglPesan;
    }

    public void setSumberPesanan(String sumberPesanan) {
        this.sumberPesanan = sumberPesanan;
    }

    public void setCaraTerima(String caraTerima) {
        this.caraTerima = caraTerima;
    }

    public void setAlamatAntar(String alamatAntar) {
        this.alamatAntar = alamatAntar;
    }

    public void setTglSewa(LocalDate tglSewa) {
        this.tglSewa = tglSewa;
    }

    public void setTglRencanaKembali(LocalDate tglRencanaKembali) {
        this.tglRencanaKembali = tglRencanaKembali;
    }

    public void setLamaSewa(Integer lamaSewa) {
        this.lamaSewa = lamaSewa;
    }

    public void setSubtotalSewa(Integer subtotalSewa) {
        this.subtotalSewa = subtotalSewa;
    }

    public void setOngkir(Integer ongkir) {
        this.ongkir = ongkir;
    }

    public void setTotalBiaya(Integer totalBiaya) {
        this.totalBiaya = totalBiaya;
    }

    public void setMetodeBayar(String metodeBayar) {
        this.metodeBayar = metodeBayar;
    }

    public void setStatusBayar(String statusBayar) {
        this.statusBayar = statusBayar;
    }

    public void setBuktiBayar(String buktiBayar) {
        this.buktiBayar = buktiBayar;
    }

    public void setTglBayar(LocalDateTime tglBayar) {
        this.tglBayar = tglBayar;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setDetails(List<DetailPenyewaan> details) {
        this.details = details;
    }
    
}