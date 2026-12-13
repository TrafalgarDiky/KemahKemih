package com.kelompok2.kemahkemih.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.LinkedHashMap;
import java.util.Map;

// isi form komplain, dipakai pelanggan maupun staff
public class KomplainForm {

    public static final String LAINNYA = "LAINNYA"; // masalahnya bukan soal barang, misalnya pengantaran

    @NotBlank(message = "Pilih pesanan")
    private String idPenyewaan;

    // ID barang -> isiannya. hanya barang yang dicentang yang dikirim browser,
    // contoh nama input: item[B001].isi
    @NotEmpty(message = "Pilih minimal satu barang yang bermasalah")
    private Map<String, @Valid ItemKomplain> item = new LinkedHashMap<>();

    public String getIdPenyewaan() {
        return idPenyewaan;
    }

    public Map<String, ItemKomplain> getItem() {
        return item;
    }

    public void setIdPenyewaan(String idPenyewaan) {
        this.idPenyewaan = idPenyewaan;
    }

    public void setItem(Map<String, ItemKomplain> item) {
        this.item = item;
    }
}
