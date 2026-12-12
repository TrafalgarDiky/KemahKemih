package com.kelompok2.kemahkemih.model;

import jakarta.persistence.*;

@Entity
@Table(name = "pelanggan")
public class Pelanggan {

    @Id
    @Column(length = 16)
    private String noKtp;

    @Column(length = 100, nullable = false)
    private String namaPelanggan;

    @Column(length = 15, nullable = false)
    private String noHp;

    @Column(length = 100)
    private String email;

    @Column(length = 255)
    private String alamat;

    public String getNoKtp() {
        return noKtp;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public String getNoHp() {
        return noHp;
    }

    public String getEmail() {
        return email;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setNoKtp(String noKtp) {
        this.noKtp = noKtp;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    
}