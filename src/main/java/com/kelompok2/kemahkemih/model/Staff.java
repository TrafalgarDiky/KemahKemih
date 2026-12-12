package com.kelompok2.kemahkemih.model;

import jakarta.persistence.*;

@Entity
@Table(name = "staff")
public class Staff {

    @Id
    @Column(length = 10)
    private String idStaff;          // contoh: S001

    @Column(length = 100, nullable = false)
    private String namaStaff;

    @Column(length = 20, nullable = false)
    private String jabatan;          // Pemilik / Karyawan

    @Column(length = 15)
    private String noHp;

    public String getIdStaff() {
        return idStaff;
    }

    public String getNamaStaff() {
        return namaStaff;
    }

    public String getJabatan() {
        return jabatan;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setIdStaff(String idStaff) {
        this.idStaff = idStaff;
    }

    public void setNamaStaff(String namaStaff) {
        this.namaStaff = namaStaff;
    }

    public void setJabatan(String jabatan) {
        this.jabatan = jabatan;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }
    
}