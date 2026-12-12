package com.kelompok2.kemahkemih.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "pengeluaran")
public class Pengeluaran {

    @Id
    @Column(length = 15)
    private String idPengeluaran;    // contoh: PG001

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_staff", nullable = false)
    private Staff staff;

    @Column(nullable = false)
    private LocalDate tglPengeluaran;

    @Column(length = 50)
    private String jenisPengeluaran; // Perawatan / Pembelian Barang / Operasional / Gaji

    @Column(length = 255)
    private String keterangan;

    @Column(nullable = false)
    private Integer jumlah;

    public String getIdPengeluaran() {
        return idPengeluaran;
    }

    public Staff getStaff() {
        return staff;
    }

    public LocalDate getTglPengeluaran() {
        return tglPengeluaran;
    }

    public String getJenisPengeluaran() {
        return jenisPengeluaran;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public Integer getJumlah() {
        return jumlah;
    }

    public void setIdPengeluaran(String idPengeluaran) {
        this.idPengeluaran = idPengeluaran;
    }

    public void setStaff(Staff staff) {
        this.staff = staff;
    }

    public void setTglPengeluaran(LocalDate tglPengeluaran) {
        this.tglPengeluaran = tglPengeluaran;
    }

    public void setJenisPengeluaran(String jenisPengeluaran) {
        this.jenisPengeluaran = jenisPengeluaran;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public void setJumlah(Integer jumlah) {
        this.jumlah = jumlah;
    }

}