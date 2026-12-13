package com.kelompok2.kemahkemih.model;

import jakarta.persistence.*;

@Entity
@Table(name = "akun")
public class Akun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idAkun;

    @Column(length = 50, nullable = false, unique = true)
    private String username;

    @Column(length = 255, nullable = false)
    private String password;         // nanti disimpan dalam bentuk hash (BCrypt)

    @Column(length = 20, nullable = false)
    private String role;             // PEMILIK / KARYAWAN / PELANGGAN

    @OneToOne
    @JoinColumn(name = "id_staff", unique = true)
    private Staff staff;             // terisi jika role PEMILIK / KARYAWAN

    @OneToOne
    @JoinColumn(name = "no_ktp", unique = true)
    private Pelanggan pelanggan;     // terisi jika role PELANGGAN

    @Column(length = 20, nullable = false)
    private String statusAkun = "Aktif";

    @Column(length = 255)
    private String fotoProfil;       // nama file gambar, kosong = tampilkan inisial nama

    private Integer idNotifDibaca;   // nomor notifikasi terakhir yang sudah dibaca (khusus staff)

    private Integer idNotifDihapus;  // notifikasi sampai nomor ini tidak ditampilkan lagi di akun ini

    public Integer getIdAkun() {
        return idAkun;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public Staff getStaff() {
        return staff;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public String getStatusAkun() {
        return statusAkun;
    }

    public String getFotoProfil() {
        return fotoProfil;
    }

    public Integer getIdNotifDihapus() {
        return idNotifDihapus;
    }

    public void setIdNotifDihapus(Integer idNotifDihapus) {
        this.idNotifDihapus = idNotifDihapus;
    }

    public Integer getIdNotifDibaca() {
        return idNotifDibaca;
    }

    public void setIdAkun(Integer idAkun) {
        this.idAkun = idAkun;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setStaff(Staff staff) {
        this.staff = staff;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        this.pelanggan = pelanggan;
    }

    public void setStatusAkun(String statusAkun) {
        this.statusAkun = statusAkun;
    }

    public void setFotoProfil(String fotoProfil) {
        this.fotoProfil = fotoProfil;
    }

    public void setIdNotifDibaca(Integer idNotifDibaca) {
        this.idNotifDibaca = idNotifDibaca;
    }
    
}