package com.kelompok2.kemahkemih.service;

import com.kelompok2.kemahkemih.dto.DaftarForm;
import com.kelompok2.kemahkemih.model.Akun;
import com.kelompok2.kemahkemih.model.Pelanggan;
import com.kelompok2.kemahkemih.repository.AkunRepository;
import com.kelompok2.kemahkemih.repository.PelangganRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PendaftaranService {

    private final PelangganRepository pelangganRepository;
    private final AkunRepository akunRepository;
    private final PasswordEncoder passwordEncoder;
    private final NotifikasiService notifikasiService;

    public PendaftaranService(PelangganRepository pelangganRepository,
                              AkunRepository akunRepository,
                              PasswordEncoder passwordEncoder,
                              NotifikasiService notifikasiService) {
        this.pelangganRepository = pelangganRepository;
        this.akunRepository = akunRepository;
        this.passwordEncoder = passwordEncoder;
        this.notifikasiService = notifikasiService;
    }

    public boolean ktpSudahPunyaAkun(String noKtp) {
        return akunRepository.existsByPelangganNoKtp(noKtp);
    }

    public boolean usernameSudahDipakai(String username) {
        return akunRepository.existsByUsername(username);
    }

    @Transactional // pelanggan & akun tersimpan bersamaan, atau tidak sama sekali
    public void daftar(DaftarForm form) {
        // kalau pelanggan sudah pernah sewa di toko, pakai data lamanya lalu diperbarui
        Pelanggan pelanggan = pelangganRepository.findById(form.getNoKtp())
                .orElse(new Pelanggan());

        pelanggan.setNoKtp(form.getNoKtp());
        pelanggan.setNamaPelanggan(form.getNamaPelanggan());
        pelanggan.setNoHp(form.getNoHp());
        pelanggan.setEmail(form.getEmail());
        pelanggan.setAlamat(form.getAlamat());
        pelangganRepository.save(pelanggan);

        Akun akun = new Akun();
        akun.setUsername(form.getUsername());
        akun.setPassword(passwordEncoder.encode(form.getPassword()));
        akun.setRole("PELANGGAN");
        akun.setPelanggan(pelanggan);
        akunRepository.save(akun);
        notifikasiService.pelangganBaru(pelanggan.getNamaPelanggan(), pelanggan.getNoKtp());
    }
}