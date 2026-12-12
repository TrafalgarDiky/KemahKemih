package com.kelompok2.kemahkemih.repository;

import com.kelompok2.kemahkemih.model.Penyewaan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PenyewaanRepository extends JpaRepository<Penyewaan, String> {

    // halaman "Pesanan Saya" milik pelanggan
    List<Penyewaan> findByPelangganNoKtpOrderByTglPesanDesc(String noKtp);

    // filter berdasarkan status (Dipesan, Disewa, dst)
    List<Penyewaan> findByStatus(String status);
}