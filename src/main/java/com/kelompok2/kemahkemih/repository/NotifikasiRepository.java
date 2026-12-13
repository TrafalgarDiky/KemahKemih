package com.kelompok2.kemahkemih.repository;

import com.kelompok2.kemahkemih.model.Notifikasi;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotifikasiRepository extends JpaRepository<Notifikasi, Integer> {

    // 20 notifikasi terbaru untuk isi lonceng, tanpa yang sudah dihapus dari akun ini
    List<Notifikasi> findTop20ByIdNotifikasiGreaterThanOrderByIdNotifikasiDesc(Integer idDihapus);

    // jumlah yang masuk setelah staff terakhir menekan "Tandai dibaca"
    long countByIdNotifikasiGreaterThan(Integer idNotifikasi);
}
