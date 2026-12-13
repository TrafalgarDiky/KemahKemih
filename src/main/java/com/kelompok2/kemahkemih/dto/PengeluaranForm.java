package com.kelompok2.kemahkemih.dto;

import com.kelompok2.kemahkemih.model.Pengeluaran;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

// isi form tambah / ubah pengeluaran
public class PengeluaranForm {

    @NotNull(message = "Tanggal wajib diisi")
    @PastOrPresent(message = "Tanggal tidak boleh di masa depan")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tglPengeluaran;

    @NotNull(message = "Pilih jenis pengeluaran")
    @Pattern(regexp = "Perawatan|Pembelian Barang|Operasional|Gaji", message = "Pilih jenis pengeluaran")
    private String jenisPengeluaran;

    @NotBlank(message = "Keterangan wajib diisi")
    @Size(max = 255, message = "Keterangan maksimal 255 karakter")
    private String keterangan;

    @NotNull(message = "Jumlah wajib diisi")
    @Min(value = 1, message = "Jumlah harus lebih dari Rp 0")
    @Max(value = 1_000_000_000, message = "Jumlah maksimal Rp 1.000.000.000")
    private Integer jumlah;

    // mengisi form dengan data lama saat mengubah
    public static PengeluaranForm dari(Pengeluaran p) {
        PengeluaranForm form = new PengeluaranForm();
        form.tglPengeluaran = p.getTglPengeluaran();
        form.jenisPengeluaran = p.getJenisPengeluaran();
        form.keterangan = p.getKeterangan();
        form.jumlah = p.getJumlah();
        return form;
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
