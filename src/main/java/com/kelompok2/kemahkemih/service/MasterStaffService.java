package com.kelompok2.kemahkemih.service;

import com.kelompok2.kemahkemih.dto.StaffForm;
import com.kelompok2.kemahkemih.model.Akun;
import com.kelompok2.kemahkemih.model.Staff;
import com.kelompok2.kemahkemih.repository.AkunRepository;
import com.kelompok2.kemahkemih.repository.StaffRepository;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// Data staff dan akun loginnya. Yang bisa ditambah, dinonaktifkan, atau dihapus hanya karyawan
@Service
public class MasterStaffService {

    private final StaffRepository staffRepository;
    private final AkunRepository akunRepository;
    private final PasswordEncoder passwordEncoder;
    private final EntityManager entityManager;

    public MasterStaffService(StaffRepository staffRepository, AkunRepository akunRepository,
                              PasswordEncoder passwordEncoder, EntityManager entityManager) {
        this.staffRepository = staffRepository;
        this.akunRepository = akunRepository;
        this.passwordEncoder = passwordEncoder;
        this.entityManager = entityManager;
    }

    public List<Staff> semua() {
        return staffRepository.findAll(Sort.by("idStaff"));
    }

    // id staff -> akunnya, hanya berisi staff yang punya akun
    public Map<String, Akun> akunPerStaff() {
        Map<String, Akun> hasil = new HashMap<>();
        for (Akun akun : akunRepository.findAll()) {
            if (akun.getStaff() != null) hasil.put(akun.getStaff().getIdStaff(), akun);
        }
        return hasil;
    }

    public Optional<Staff> ambil(String id) {
        return staffRepository.findById(id);
    }

    public boolean usernameSudahDipakai(String username) {
        return akunRepository.existsByUsername(username);
    }

    @Transactional // staff dan akun tersimpan bersamaan, atau tidak sama sekali
    public void tambah(StaffForm form) {
        Staff staff = new Staff();
        staff.setIdStaff(buatIdBaru());
        staff.setNamaStaff(form.getNamaStaff().trim());
        staff.setJabatan("Karyawan");
        staff.setNoHp(form.getNoHp());
        entityManager.persist(staff); // persist: gagal kalau ID sudah dipakai, jadi tidak menimpa data lain

        Akun akun = new Akun();
        akun.setUsername(form.getUsername());
        akun.setPassword(passwordEncoder.encode(form.getPassword()));
        akun.setRole("KARYAWAN");
        akun.setStaff(staff);
        entityManager.persist(akun);
    }

    // username tidak bisa diubah. password hanya diganti kalau diisi
    @Transactional
    public void ubah(String id, StaffForm form) {
        Staff staff = staffRepository.findById(id).orElseThrow(() -> new PesananException("Staff tidak ditemukan"));
        staff.setNamaStaff(form.getNamaStaff().trim());
        staff.setNoHp(form.getNoHp());

        Akun akun = akunPerStaff().get(id);
        if (akun != null && form.getPassword() != null && !form.getPassword().isEmpty()) {
            akun.setPassword(passwordEncoder.encode(form.getPassword()));
        }
    }

    @Transactional
    public void aturAktif(String id, boolean aktif) {
        Staff staff = ambilKaryawan(id);
        Akun akun = akunPerStaff().get(staff.getIdStaff());
        if (akun == null) throw new PesananException(staff.getNamaStaff() + " tidak punya akun");
        akun.setStatusAkun(aktif ? "Aktif" : "Nonaktif");
    }

    // ditolak database (foreign key) kalau staff sudah tercatat di transaksi. akunnya ikut tidak jadi dihapus
    @Transactional
    public void hapus(String id) {
        Staff staff = ambilKaryawan(id);
        Akun akun = akunPerStaff().get(id);
        if (akun != null) akunRepository.delete(akun);
        akunRepository.flush(); // akun dihapus lebih dulu karena menunjuk ke staff
        staffRepository.delete(staff);
        staffRepository.flush();
    }

    // pemilik tidak boleh dinonaktifkan atau dihapus, supaya selalu ada yang bisa masuk
    private Staff ambilKaryawan(String id) {
        Staff staff = staffRepository.findById(id).orElseThrow(() -> new PesananException("Staff tidak ditemukan"));
        if (!"Karyawan".equals(staff.getJabatan())) {
            throw new PesananException("Akun pemilik tidak bisa dinonaktifkan atau dihapus");
        }
        return staff;
    }

    // nomor terbesar + 1, contoh: S002 -> S003
    private String buatIdBaru() {
        int terbesar = staffRepository.findAll().stream()
                .map(s -> s.getIdStaff())
                .filter(id -> id.matches("S\\d{1,8}"))
                .mapToInt(id -> Integer.parseInt(id.substring(1)))
                .max()
                .orElse(0);
        return String.format("S%03d", terbesar + 1);
    }
}
