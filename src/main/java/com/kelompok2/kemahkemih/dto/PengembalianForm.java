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

    @NotBlank(message = "Pilih pesanan")
    private String idPenyewaan;

    @NotNull(message = "Tanggal kembali wajib diisi")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tglKembali;

    // id barang -> unit yang hilang / rusak berat, dari input bernama hilang[B001], dst.
    private Map<String, Integer> hilang = new HashMap<>();

    @Size(max = 1000, message = "Keterangan maksimal 1000 karakter")
    private String keteranganKerusakan;

    @Min(value = 0, message = "Denda tidak boleh minus")
    @Max(value = 100_000_000, message = "Denda maksimal Rp 100.000.000")
    private Integer dendaKerusakan;

    @NotNull(message = "Pilih metode bayar")
    @Pattern(regexp = "Cash|Transfer|QRIS", message = "Metode bayar tidak dikenal")
    private String metodeBayarDenda = "Cash";

    private boolean dendaDibayar;

    public String getIdPenyewaan() {
        return idPenyewaan;
    }

    public LocalDate getTglKembali() {
        return tglKembali;
    }

    public Map<String, Integer> getHilang() {
        return hilang;
    }

    public String getKeteranganKerusakan() {
        return keteranganKerusakan;
    }

    public Integer getDendaKerusakan() {
        return dendaKerusakan;
    }

    public String getMetodeBayarDenda() {
        return metodeBayarDenda;
    }

    public boolean isDendaDibayar() {
        return dendaDibayar;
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

    public void setKeteranganKerusakan(String keteranganKerusakan) {
        this.keteranganKerusakan = keteranganKerusakan;
    }

    public void setDendaKerusakan(Integer dendaKerusakan) {
        this.dendaKerusakan = dendaKerusakan;
    }

    public void setMetodeBayarDenda(String metodeBayarDenda) {
        this.metodeBayarDenda = metodeBayarDenda;
    }

    public void setDendaDibayar(boolean dendaDibayar) {
        this.dendaDibayar = dendaDibayar;
    }
}
