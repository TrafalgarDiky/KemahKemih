package com.kelompok2.kemahkemih.service;

// dilempar kalau aturan pesanan dilanggar (stok kurang, status tidak sesuai, dst.).
// pesannya ditampilkan ke staff. karena RuntimeException, @Transactional otomatis rollback
public class PesananException extends RuntimeException {

    public PesananException(String pesan) {
        super(pesan);
    }
}
