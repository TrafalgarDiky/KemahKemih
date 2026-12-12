package com.kelompok2.kemahkemih.repository;

import com.kelompok2.kemahkemih.model.Barang;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BarangRepository extends JpaRepository<Barang, String> {

    // untuk fitur cari barang di katalog
    List<Barang> findByNamaBarangContainingIgnoreCase(String namaBarang);
}