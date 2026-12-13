package com.kelompok2.kemahkemih.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

// isi form pesanan yang dibuat staff di toko.
// barang, tanggal, cara terima, dan metode bayar diwarisi dari PesanForm
public class PenyewaanForm extends PesanForm {

    @NotBlank(message = "Pilih pelanggan")
    private String noKtp;

    @Min(value = 0, message = "Ongkir tidak boleh minus")
    @Max(value = 10_000_000, message = "Ongkir maksimal Rp 10.000.000")
    private Integer ongkir;

    private boolean sudahBayar;

    public String getNoKtp() {
        return noKtp;
    }

    public Integer getOngkir() {
        return ongkir;
    }

    public boolean isSudahBayar() {
        return sudahBayar;
    }

    public void setNoKtp(String noKtp) {
        this.noKtp = noKtp;
    }

    public void setOngkir(Integer ongkir) {
        this.ongkir = ongkir;
    }

    public void setSudahBayar(boolean sudahBayar) {
        this.sudahBayar = sudahBayar;
    }
}
