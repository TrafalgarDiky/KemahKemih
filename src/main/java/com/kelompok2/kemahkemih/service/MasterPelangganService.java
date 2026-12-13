package com.kelompok2.kemahkemih.service;

import com.kelompok2.kemahkemih.dto.PelangganForm;
import com.kelompok2.kemahkemih.model.Akun;
import com.kelompok2.kemahkemih.model.Pelanggan;
import com.kelompok2.kemahkemih.model.Penyewaan;
import com.kelompok2.kemahkemih.repository.AkunRepository;
import com.kelompok2.kemahkemih.repository.PelangganRepository;
import com.kelompok2.kemahkemih.repository.PenyewaanRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class MasterPelangganService {

    private final PelangganRepository pelangganRepository;
    private final AkunRepository akunRepository;
    private final PenyewaanRepository penyewaanRepository;

    public MasterPelangganService(PelangganRepository pelangganRepository,
                                  AkunRepository akunRepository,
                                  PenyewaanRepository penyewaanRepository) {
        this.pelangganRepository = pelangganRepository;
        this.akunRepository = akunRepository;
        this.penyewaanRepository = penyewaanRepository;
    }

    // cari berdasarkan nama, No. KTP, atau No. HP. kata kunci kosong = tampilkan semua
    public List<Pelanggan> cari(String kataKunci) {
        String kunci = kataKunci.trim().toLowerCase();
        return pelangganRepository.findAll().stream()
                .filter(p -> p.getNamaPelanggan().toLowerCase().contains(kunci)
                        || p.getNoKtp().contains(kunci)
                        || p.getNoHp().contains(kunci))
                .sorted(Comparator.comparing(p -> p.getNamaPelanggan().toLowerCase()))
                .toList();
    }

    // No. KTP -> username, hanya berisi pelanggan yang punya akun
    public Map<String, String> usernamePerKtp() {
        Map<String, String> hasil = new HashMap<>();
        for (Akun akun : akunRepository.findAll()) {
            if (akun.getPelanggan() != null) {
                hasil.put(akun.getPelanggan().getNoKtp(), akun.getUsername());
            }
        }
        return hasil;
    }

    // No. KTP -> berapa kali menyewa, hanya berisi pelanggan yang pernah menyewa
    public Map<String, Integer> jumlahSewaPerKtp() {
        Map<String, Integer> hasil = new HashMap<>();
        for (Penyewaan penyewaan : penyewaanRepository.findAll()) {
            hasil.merge(penyewaan.getPelanggan().getNoKtp(), 1, Integer::sum);
        }
        return hasil;
    }

    public Optional<Pelanggan> ambil(String noKtp) {
        return pelangganRepository.findById(noKtp);
    }

    public boolean sudahTerdaftar(String noKtp) {
        return pelangganRepository.existsById(noKtp);
    }

    public void tambah(PelangganForm form) {
        Pelanggan pelanggan = new Pelanggan();
        pelanggan.setNoKtp(form.getNoKtp());
        simpan(pelanggan, form);
    }

    // No. KTP tidak ikut diubah karena menjadi primary key dan dipakai di tabel lain
    public void ubah(Pelanggan pelanggan, PelangganForm form) {
        simpan(pelanggan, form);
    }

    private void simpan(Pelanggan pelanggan, PelangganForm form) {
        pelanggan.setNamaPelanggan(form.getNamaPelanggan().trim());
        pelanggan.setNoHp(form.getNoHp());
        pelanggan.setEmail(form.getEmail());
        pelanggan.setAlamat(form.getAlamat().trim());
        pelangganRepository.save(pelanggan);
    }

    // hasilnya false kalau pelanggan masih dipakai di tabel akun atau penyewaan
    public boolean hapus(Pelanggan pelanggan) {
        try {
            pelangganRepository.delete(pelanggan);
            return true;
        } catch (DataIntegrityViolationException e) {
            return false; // ditolak database karena foreign key
        }
    }
}
