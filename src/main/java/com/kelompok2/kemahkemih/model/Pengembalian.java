package com.kelompok2.kemahkemih.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "pengembalian")
public class Pengembalian {

    @Id
    @Column(length = 15)
    private String idPengembalian;   // contoh: KB001

    @OneToOne(optional = false)
    @JoinColumn(name = "id_penyewaan", nullable = false, unique = true)
    private Penyewaan penyewaan;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_staff", nullable = false)
    private Staff staff;

    @Column(nullable = false)
    private LocalDate tglKembali;

    @Column(nullable = false)
    private Integer hariTerlambat = 0;

    @Column(nullable = false)
    private Integer dendaKeterlambatan = 0;

    @Column(columnDefinition = "TEXT")
    private String keteranganKerusakan;

    @Column(nullable = false)
    private Integer dendaKerusakan = 0;

    @Column(nullable = false)
    private Integer totalDenda = 0;

    @Column(length = 10)
    private String metodeBayarDenda; // Cash / Transfer / QRIS

    @Column(length = 20)
    private String statusBayarDenda; // Belum Bayar / Menunggu Verifikasi / Lunas

    private Integer biayaLain;       // misalnya ongkir pengganti, sudah termasuk di dendaKerusakan

    @Column(length = 200)
    private String keteranganBiayaLain;

    @Column(length = 255)
    private String buktiBayarDenda;  // nama file bukti dari pelanggan

    public String getIdPengembalian() {
        return idPengembalian;
    }

    public Penyewaan getPenyewaan() {
        return penyewaan;
    }

    public Staff getStaff() {
        return staff;
    }

    public LocalDate getTglKembali() {
        return tglKembali;
    }

    public Integer getHariTerlambat() {
        return hariTerlambat;
    }

    public Integer getDendaKeterlambatan() {
        return dendaKeterlambatan;
    }

    public String getKeteranganKerusakan() {
        return keteranganKerusakan;
    }

    public Integer getDendaKerusakan() {
        return dendaKerusakan;
    }

    public Integer getTotalDenda() {
        return totalDenda;
    }

    public String getMetodeBayarDenda() {
        return metodeBayarDenda;
    }

    public String getStatusBayarDenda() {
        return statusBayarDenda;
    }

    public void setIdPengembalian(String idPengembalian) {
        this.idPengembalian = idPengembalian;
    }

    public void setPenyewaan(Penyewaan penyewaan) {
        this.penyewaan = penyewaan;
    }

    public void setStaff(Staff staff) {
        this.staff = staff;
    }

    public void setTglKembali(LocalDate tglKembali) {
        this.tglKembali = tglKembali;
    }

    public void setHariTerlambat(Integer hariTerlambat) {
        this.hariTerlambat = hariTerlambat;
    }

    public void setDendaKeterlambatan(Integer dendaKeterlambatan) {
        this.dendaKeterlambatan = dendaKeterlambatan;
    }

    public void setKeteranganKerusakan(String keteranganKerusakan) {
        this.keteranganKerusakan = keteranganKerusakan;
    }

    public void setDendaKerusakan(Integer dendaKerusakan) {
        this.dendaKerusakan = dendaKerusakan;
    }

    public void setTotalDenda(Integer totalDenda) {
        this.totalDenda = totalDenda;
    }

    public void setMetodeBayarDenda(String metodeBayarDenda) {
        this.metodeBayarDenda = metodeBayarDenda;
    }

    public void setStatusBayarDenda(String statusBayarDenda) {
        this.statusBayarDenda = statusBayarDenda;
    }

    public Integer getBiayaLain() {
        return biayaLain;
    }

    public void setBiayaLain(Integer biayaLain) {
        this.biayaLain = biayaLain;
    }

    public String getKeteranganBiayaLain() {
        return keteranganBiayaLain;
    }

    public void setKeteranganBiayaLain(String keteranganBiayaLain) {
        this.keteranganBiayaLain = keteranganBiayaLain;
    }

    public String getBuktiBayarDenda() {
        return buktiBayarDenda;
    }

    public void setBuktiBayarDenda(String buktiBayarDenda) {
        this.buktiBayarDenda = buktiBayarDenda;
    }
}
