package com.kelompok2.kemahkemih.config;

import org.springframework.transaction.annotation.Transactional;
import com.kelompok2.kemahkemih.model.*;
import com.kelompok2.kemahkemih.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final StaffRepository staffRepository;
    private final PelangganRepository pelangganRepository;
    private final BarangRepository barangRepository;
    private final AkunRepository akunRepository;
    private final PasswordEncoder passwordEncoder;

    // constructor injection (sama seperti pertemuan 4)
    public DataSeeder(StaffRepository staffRepository,
                      PelangganRepository pelangganRepository,
                      BarangRepository barangRepository,
                      AkunRepository akunRepository,
                      PasswordEncoder passwordEncoder) {
        this.staffRepository = staffRepository;
        this.pelangganRepository = pelangganRepository;
        this.barangRepository = barangRepository;
        this.akunRepository = akunRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // kalau sudah ada akun, berarti data awal sudah pernah dibuat
        if (akunRepository.count() > 0) {
            System.out.println(">> Data awal sudah ada, seeder dilewati");
            return;
        }

        // ===== STAFF =====
        Staff agus = new Staff();
        agus.setIdStaff("S001");
        agus.setNamaStaff("Agus Headlamp");
        agus.setJabatan("Pemilik");
        agus.setNoHp("081234567801");
        staffRepository.save(agus);

        Staff suep = new Staff();
        suep.setIdStaff("S002");
        suep.setNamaStaff("Suep");
        suep.setJabatan("Karyawan");
        suep.setNoHp("081234567802");
        staffRepository.save(suep);

        // ===== PELANGGAN CONTOH =====
        Pelanggan andi = new Pelanggan();
        andi.setNoKtp("3171010101010001");
        andi.setNamaPelanggan("Andi Bersari");
        andi.setNoHp("081298765401");
        andi.setEmail("andi@email.com");
        andi.setAlamat("Jl. Ciledug Raya No. 10, Jakarta Selatan");
        pelangganRepository.save(andi);

        // ===== AKUN (password di-hash BCrypt) =====
        akunRepository.save(buatAkun("agus", "pemilik123", "PEMILIK", agus, null));
        akunRepository.save(buatAkun("suep", "karyawan123", "KARYAWAN", suep, null));
        akunRepository.save(buatAkun("andi", "pelanggan123", "PELANGGAN", null, andi));

        // ===== BARANG =====
        barangRepository.saveAll(List.of(
            buatBarang("B001", "Tenda Dome 4 Orang", "Tenda",
                    "Tenda double layer kapasitas 4 orang, tahan hujan.", 35000, 8),
            buatBarang("B002", "Carrier 60L", "Carrier",
                    "Tas carrier 60 liter dengan rain cover.", 25000, 10),
            buatBarang("B003", "Sleeping Bag Polar", "Tidur",
                    "Sleeping bag bahan polar, nyaman untuk suhu dingin.", 10000, 15),
            buatBarang("B004", "Kompor Portable", "Masak",
                    "Kompor lipat praktis, cocok untuk gas kaleng.", 15000, 6),
            buatBarang("B005", "Matras Gulung", "Tidur",
                    "Matras busa ringan, mudah digulung.", 5000, 20),
            buatBarang("B006", "Headlamp LED", "Lainnya",
                    "Senter kepala LED dengan 3 mode cahaya.", 8000, 12)
        ));

        System.out.println(">> Data awal berhasil dibuat");
    }

    private Akun buatAkun(String username, String password, String role,
                          Staff staff, Pelanggan pelanggan) {
        Akun akun = new Akun();
        akun.setUsername(username);
        akun.setPassword(passwordEncoder.encode(password)); // di-hash
        akun.setRole(role);
        akun.setStaff(staff);
        akun.setPelanggan(pelanggan);
        return akun;
    }

    private Barang buatBarang(String id, String nama, String kategori,
                              String deskripsi, int harga, int stok) {
        Barang barang = new Barang();
        barang.setIdBarang(id);
        barang.setNamaBarang(nama);
        barang.setKategori(kategori);
        barang.setDeskripsi(deskripsi);
        barang.setHargaSewaPerHari(harga);
        barang.setStok(stok);
        return barang;
    }
}