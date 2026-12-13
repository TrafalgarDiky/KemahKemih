package com.kelompok2.kemahkemih.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.BindingResult;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

// isi form pesanan yang dibuat pelanggan. ongkir dan status lunas sengaja tidak ada di sini,
// supaya pelanggan tidak bisa menitipkannya lewat form (hanya ada di PenyewaanForm milik staff)
public class PesanForm {

    private static final int MAKS_HARI = 30;

    // SAKLAR UJI COBA: true = tanggal yang sudah lewat boleh dipilih, untuk mengetes keterlambatan.
    // Kembalikan ke false kalau pengujiannya sudah selesai
    private static final boolean BOLEH_TANGGAL_LEWAT = true;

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

    @NotNull(message = "Pilih metode bayar")
    @Pattern(regexp = "Cash|Transfer|QRIS", message = "Metode bayar tidak dikenal")
    private String metodeBayar = "Cash";

    // batas paling awal di kalender. null = tidak dibatasi
    public static LocalDate tanggalPalingAwal() {
        return BOLEH_TANGGAL_LEWAT ? null : LocalDate.now();
    }

    // aturan yang melibatkan lebih dari satu isian, jadi tidak bisa ditulis sebagai anotasi
    public void cekTanggalDanAlamat(BindingResult result) {
        if (diantar() && (alamatAntar == null || alamatAntar.isBlank())) {
            result.rejectValue("alamatAntar", "kosong", "Alamat antar wajib diisi");
        }
        LocalDate palingAwal = tanggalPalingAwal();
        if (palingAwal != null && tglSewa != null && tglSewa.isBefore(palingAwal)) {
            result.rejectValue("tglSewa", "lewat", "Tanggal sewa tidak boleh sudah lewat");
        }
        if (tglSewa == null || tglKembali == null) return;
        if (tglKembali.isBefore(tglSewa)) {
            result.rejectValue("tglKembali", "terbalik", "Tanggal kembali tidak boleh sebelum tanggal sewa");
        } else if (tglKembali.isAfter(tglSewa.plusDays(MAKS_HARI - 1))) {
            result.rejectValue("tglKembali", "kelamaan", "Maksimal sewa " + MAKS_HARI + " hari");
        }
    }

    public boolean diantar() {
        return "Diantar".equals(caraTerima);
    }

    public int totalUnit() {
        return jumlah.values().stream().filter(Objects::nonNull).mapToInt(Integer::intValue).sum();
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

    public String getMetodeBayar() {
        return metodeBayar;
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

    public void setMetodeBayar(String metodeBayar) {
        this.metodeBayar = metodeBayar;
    }
}
