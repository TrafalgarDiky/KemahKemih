package com.kelompok2.kemahkemih.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

// isi form saat staff mencatat barang yang kembali
public class PengembalianForm {

    public static final int MAKS_DENDA = 100_000_000;
    public static final int MAKS_CATATAN = 200;

    @NotBlank(message = "Pilih pesanan")
    private String idPenyewaan;

    @NotNull(message = "Tanggal kembali wajib diisi")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tglKembali;

    // ===== per barang: id barang -> isian, dari input bernama hilang[B001], denda[B001], catatan[B001] =====
    private Map<String, Integer> hilang = new HashMap<>();   // unit yang hilang / rusak berat
    private Map<String, Integer> denda = new HashMap<>();
    private Map<String, String> catatan = new HashMap<>();

    // ===== biaya di luar barang, misalnya ongkir pengganti =====
    @Min(value = 0, message = "Biaya tidak boleh minus")
    @Max(value = MAKS_DENDA, message = "Biaya maksimal Rp 100.000.000")
    private Integer dendaLain;

    @Size(max = MAKS_CATATAN, message = "Keterangan maksimal 200 karakter")
    private String keteranganLain;

    @NotNull(message = "Pilih metode bayar")
    @Pattern(regexp = "Cash|Transfer|QRIS", message = "Metode bayar tidak dikenal")
    private String metodeBayarDenda = "Cash";

    public String getIdPenyewaan() {
        return idPenyewaan;
    }

    public LocalDate getTglKembali() {
        return tglKembali;
    }

    public Map<String, Integer> getHilang() {
        return hilang;
    }

    public Map<String, Integer> getDenda() {
        return denda;
    }

    public Map<String, String> getCatatan() {
        return catatan;
    }

    public String getKeteranganLain() {
        return keteranganLain;
    }

    public Integer getDendaLain() {
        return dendaLain;
    }

    public String getMetodeBayarDenda() {
        return metodeBayarDenda;
    }

    public void setIdPenyewaan(String idPenyewaan) {
        this.idPenyewaan = idPenyewaan;
    }

    public void setTglKembali(LocalDate tglKembali) {
        this.tglKembali = tglKembali;
    }

    public void setHilang(Map<String, Integer> hilang) {
        this.hilang = hilang;
    }

    public void setDenda(Map<String, Integer> denda) {
        this.denda = denda;
    }

    public void setCatatan(Map<String, String> catatan) {
        this.catatan = catatan;
    }

    public void setKeteranganLain(String keteranganLain) {
        this.keteranganLain = keteranganLain;
    }

    public void setDendaLain(Integer dendaLain) {
        this.dendaLain = dendaLain;
    }

    public void setMetodeBayarDenda(String metodeBayarDenda) {
        this.metodeBayarDenda = metodeBayarDenda;
    }
}
