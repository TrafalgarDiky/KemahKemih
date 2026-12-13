package com.kelompok2.kemahkemih.model;

import jakarta.persistence.*;

@Entity
@Table(name = "detail_penyewaan")
public class DetailPenyewaan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idDetail;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_penyewaan", nullable = false)
    private Penyewaan penyewaan;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_barang", nullable = false)
    private Barang barang;

    @Column(nullable = false)
    private Integer jumlah;

    @Column(nullable = false)
    private Integer hargaPerHari;    // disalin dari barang saat transaksi

    private Integer subtotal;        // jumlah x hargaPerHari x lamaSewa

    // ===== diisi saat barang dikembalikan, kosong kalau belum =====
    private Integer unitHilang;      // hilang / rusak berat, jadi tidak kembali ke stok

    private Integer denda;

    @Column(length = 200)
    private String catatanKembali;

    public Integer getIdDetail() {
        return idDetail;
    }

    public Penyewaan getPenyewaan() {
        return penyewaan;
    }

    public Barang getBarang() {
        return barang;
    }

    public Integer getJumlah() {
        return jumlah;
    }

    public Integer getHargaPerHari() {
        return hargaPerHari;
    }

    public Integer getSubtotal() {
        return subtotal;
    }

    public void setIdDetail(Integer idDetail) {
        this.idDetail = idDetail;
    }

    public void setPenyewaan(Penyewaan penyewaan) {
        this.penyewaan = penyewaan;
    }

    public void setBarang(Barang barang) {
        this.barang = barang;
    }

    public void setJumlah(Integer jumlah) {
        this.jumlah = jumlah;
    }

    public void setHargaPerHari(Integer hargaPerHari) {
        this.hargaPerHari = hargaPerHari;
    }

    public void setSubtotal(Integer subtotal) {
        this.subtotal = subtotal;
    }

    public Integer getUnitHilang() {
        return unitHilang;
    }

    public void setUnitHilang(Integer unitHilang) {
        this.unitHilang = unitHilang;
    }

    public Integer getDenda() {
        return denda;
    }

    public void setDenda(Integer denda) {
        this.denda = denda;
    }

    public String getCatatanKembali() {
        return catatanKembali;
    }

    public void setCatatanKembali(String catatanKembali) {
        this.catatanKembali = catatanKembali;
    }
}
