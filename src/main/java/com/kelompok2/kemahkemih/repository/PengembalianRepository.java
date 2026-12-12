package com.kelompok2.kemahkemih.repository;

import com.kelompok2.kemahkemih.model.Pengembalian;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PengembalianRepository extends JpaRepository<Pengembalian, String> {

    // cek apakah suatu penyewaan sudah dikembalikan
    Optional<Pengembalian> findByPenyewaanIdPenyewaan(String idPenyewaan);
}