package com.kelompok2.kemahkemih.repository;

import com.kelompok2.kemahkemih.model.Akun;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AkunRepository extends JpaRepository<Akun, Integer> {

    // dipakai saat login
    Optional<Akun> findByUsername(String username);

    // dipakai saat daftar, untuk cek username sudah dipakai atau belum
    boolean existsByUsername(String username);

        // cek apakah No. KTP ini sudah punya akun
    boolean existsByPelangganNoKtp(String noKtp);
}