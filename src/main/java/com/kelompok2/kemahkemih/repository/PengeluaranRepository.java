package com.kelompok2.kemahkemih.repository;

import com.kelompok2.kemahkemih.model.Pengeluaran;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface PengeluaranRepository extends JpaRepository<Pengeluaran, String> {

    // untuk Laporan Pengeluaran per periode
    List<Pengeluaran> findByTglPengeluaranBetween(LocalDate dari, LocalDate sampai);
}