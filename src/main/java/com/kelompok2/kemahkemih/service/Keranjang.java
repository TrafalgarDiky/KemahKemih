package com.kelompok2.kemahkemih.service;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

// keranjang belanja. @SessionScope = setiap pelanggan yang login punya keranjangnya sendiri,
// disimpan di memori server dan hilang saat keluar. belum ada stok yang dikurangi di sini
@Component
@SessionScope
public class Keranjang implements Serializable {

    // id barang -> jumlah. LinkedHashMap menjaga urutan sesuai waktu dimasukkan
    private final Map<String, Integer> isi = new LinkedHashMap<>();
    private LocalDate tglSewa = LocalDate.now();
    private LocalDate tglKembali = LocalDate.now().plusDays(1);

    // hasilnya salinan, jadi isi keranjang hanya bisa diubah lewat method di kelas ini
    public synchronized Map<String, Integer> getIsi() {
        return new LinkedHashMap<>(isi);
    }

    public synchronized int jumlah(String idBarang) {
        return isi.getOrDefault(idBarang, 0);
    }

    // angka di ikon keranjang
    public synchronized int totalUnit() {
        return isi.values().stream().mapToInt(Integer::intValue).sum();
    }

    public synchronized void atur(String idBarang, int jumlah) {
        isi.put(idBarang, jumlah);
    }

    public synchronized void hapus(String idBarang) {
        isi.remove(idBarang);
    }

    public synchronized void kosongkan() {
        isi.clear();
    }

    public synchronized void aturTanggal(LocalDate sewa, LocalDate kembali) {
        tglSewa = sewa;
        tglKembali = kembali;
    }

    public synchronized LocalDate getTglSewa() {
        return tglSewa;
    }

    public synchronized LocalDate getTglKembali() {
        return tglKembali;
    }
}
