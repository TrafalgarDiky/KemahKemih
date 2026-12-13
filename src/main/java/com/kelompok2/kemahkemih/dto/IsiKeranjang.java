package com.kelompok2.kemahkemih.dto;

import com.kelompok2.kemahkemih.model.Barang;

// satu baris di halaman keranjang dan checkout
public record IsiKeranjang(Barang barang, int jumlah) {

    public long subtotalPerHari() {
        return (long) jumlah * barang.getHargaSewaPerHari();
    }
}
