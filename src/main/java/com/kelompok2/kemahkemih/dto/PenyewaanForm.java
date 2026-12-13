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

// isi form pesanan yang dibuat staff di toko
public class PenyewaanForm {

    @NotBlank(message = "Pilih pelanggan")
    private String noKtp;

    // id barang -> jumlah yang disewa, dari input bernama jumlah[B001], jumlah[B002], dst.
    private Map<String, Integer> jumlah = new HashMap<>();

    @NotNull(message = "Tanggal sewa wajib diisi")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tglSewa;

    @NotNull(message = "Tanggal kembali wajib diisi")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tglKembali;

    @NotNull(message = "Pilih cara terima")
    @Pattern(regexp = "Ambil di Toko|Diantar", message = "Cara terima tidak dikenal")
    private String caraTerima = "Ambil di Toko";

    @Size(max = 255, message = "Alamat maksimal 255 karakter")
    private String alamatAntar;

    @Min(value = 0, message = "Ongkir tidak boleh minus")
    @Max(value = 10_000_000, message = "Ongkir maksimal Rp 10.000.000")
    private Integer ongkir;

    @NotNull(message = "Pilih metode bayar")
    @Pattern(regexp = "Cash|Transfer|QRIS", message = "Metode bayar tidak dikenal")
    private String metodeBayar = "Cash";

    private boolean sudahBayar;

    public String getNoKtp() {
        return noKtp;
    }

    public Map<String, Integer> getJumlah() {
        return jumlah;
    }

    public LocalDate getTglSewa() {
        return tglSewa;
    }

    public LocalDate getTglKembali() {
        return tglKembali;
    }

    public String getCaraTerima() {
        return caraTerima;
    }

    public String getAlamatAntar() {
        return alamatAntar;
    }

    public Integer getOngkir() {
        return ongkir;
    }

    public String getMetodeBayar() {
        return metodeBayar;
    }

    public boolean isSudahBayar() {
        return sudahBayar;
    }

    public void setNoKtp(String noKtp) {
        this.noKtp = noKtp;
    }

    public void setJumlah(Map<String, Integer> jumlah) {
        this.jumlah = jumlah;
    }

    public void setTglSewa(LocalDate tglSewa) {
        this.tglSewa = tglSewa;
    }

    public void setTglKembali(LocalDate tglKembali) {
        this.tglKembali = tglKembali;
    }

    public void setCaraTerima(String caraTerima) {
        this.caraTerima = caraTerima;
    }

    public void setAlamatAntar(String alamatAntar) {
        this.alamatAntar = alamatAntar;
    }

    public void setOngkir(Integer ongkir) {
        this.ongkir = ongkir;
    }

    public void setMetodeBayar(String metodeBayar) {
        this.metodeBayar = metodeBayar;
    }

    public void setSudahBayar(boolean sudahBayar) {
        this.sudahBayar = sudahBayar;
    }
}
