package com.kelompok2.kemahkemih.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

// kejadian yang perlu diketahui staff. sudah dibaca atau belum dicatat per akun, di Akun.idNotifDibaca
@Entity
@Table(name = "notifikasi")
public class Notifikasi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idNotifikasi;

    @Column(length = 20, nullable = false)
    private String jenis;            // Pesanan / Pembayaran / Komplain / Pelanggan

    @Column(length = 255, nullable = false)
    private String pesan;

    @Column(length = 255, nullable = false)
    private String tautan;           // halaman yang dibuka saat diklik, contoh: /staff/penyewaan/SW001

    @Column(nullable = false)
    private LocalDateTime waktu;

    public Integer getIdNotifikasi() {
        return idNotifikasi;
    }

    public String getJenis() {
        return jenis;
    }

    public String getPesan() {
        return pesan;
    }

    public String getTautan() {
        return tautan;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public void setIdNotifikasi(Integer idNotifikasi) {
        this.idNotifikasi = idNotifikasi;
    }

    public void setJenis(String jenis) {
        this.jenis = jenis;
    }

    public void setPesan(String pesan) {
        this.pesan = pesan;
    }

    public void setTautan(String tautan) {
        this.tautan = tautan;
    }

    public void setWaktu(LocalDateTime waktu) {
        this.waktu = waktu;
    }
}
