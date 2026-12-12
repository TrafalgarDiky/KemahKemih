package com.kelompok2.kemahkemih.repository;

import com.kelompok2.kemahkemih.model.Komplain;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface KomplainRepository extends JpaRepository<Komplain, String> {

    List<Komplain> findByStatus(String status);
}