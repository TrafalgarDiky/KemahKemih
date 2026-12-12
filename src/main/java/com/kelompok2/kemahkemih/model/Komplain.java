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

    @Column(nullable = false)
    private LocalDate tglKomplain;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String isiKomplain;

    @Column(columnDefinition = "TEXT")
    private String tanggapan;

    @Column(length = 20, nullable = false)
    private String status = "Baru";  // Baru / Diproses / Selesai

    public String getIdKomplain() {
        return idKomplain;
    }

    public Penyewaan getPenyewaan() {
        return penyewaan;
    }

    public Staff getStaff() {
        return staff;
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