package com.kelompok2.kemahkemih.service;

import com.kelompok2.kemahkemih.dto.PelangganForm;
import com.kelompok2.kemahkemih.model.Akun;
import com.kelompok2.kemahkemih.repository.AkunRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

// akun selalu dicari dari username yang login, jadi pelanggan tidak bisa mengubah data orang lain
@Service
public class ProfilService {

    private final AkunRepository akunRepository;
    private final MasterPelangganService masterPelangganService;
    private final PasswordEncoder passwordEncoder;
    private final FotoService fotoService;

    public ProfilService(AkunRepository akunRepository, MasterPelangganService masterPelangganService,
                         PasswordEncoder passwordEncoder, FotoService fotoService) {
        this.akunRepository = akunRepository;
        this.masterPelangganService = masterPelangganService;
        this.passwordEncoder = passwordEncoder;
        this.fotoService = fotoService;
    }

    public Akun akun(String username) {
        return akunRepository.findByUsername(username)
                .orElseThrow(() -> new PesananException("Akun tidak ditemukan"));
    }

    public void ubahData(String username, PelangganForm form) {
        masterPelangganService.ubah(akun(username).getPelanggan(), form);
    }

    public void gantiFoto(String username, MultipartFile file) {
        if (!fotoService.adaFile(file)) throw new PesananException("Pilih fotonya dulu");
        String error = fotoService.cekFoto(file);
        if (error != null) throw new PesananException(error);

        Akun akun = akun(username);
        String fotoLama = akun.getFotoProfil();
        akun.setFotoProfil(fotoService.simpan(file, "profil" + akun.getIdAkun()));
        akunRepository.save(akun);
        fotoService.hapus(fotoLama);
    }

    // password di database berupa hash, jadi dicocokkan dengan matches(), bukan equals()
    public boolean passwordCocok(String username, String password) {
        return passwordEncoder.matches(password, akun(username).getPassword());
    }

    public void gantiPassword(String username, String passwordBaru) {
        Akun akun = akun(username);
        akun.setPassword(passwordEncoder.encode(passwordBaru));
        akunRepository.save(akun);
    }
}
