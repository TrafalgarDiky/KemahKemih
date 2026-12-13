package com.kelompok2.kemahkemih.dto;

// total satu jenis pengeluaran dan bagiannya dari seluruh pengeluaran (0-100)
public record JumlahPerJenis(String jenis, long jumlah, int persen) {
}
