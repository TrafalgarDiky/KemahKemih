package com.kelompok2.kemahkemih.service;

import com.kelompok2.kemahkemih.dto.PengeluaranForm;
import com.kelompok2.kemahkemih.model.Akun;
import com.kelompok2.kemahkemih.model.Pengeluaran;
import com.kelompok2.kemahkemih.model.Staff;
import com.kelompok2.kemahkemih.repository.AkunRepository;
import com.kelompok2.kemahkemih.repository.PengeluaranRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

// Pemilik melihat semua pengeluaran, karyawan hanya yang dicatatnya sendiri
@Service
public class PengeluaranService {

    public static final List<String> JENIS = List.of("Perawatan", "Pembelian Barang", "Operasional", "Gaji");

    private final PengeluaranRepository pengeluaranRepository;
    private final AkunRepository akunRepository;
    private final EntityManager entityManager;

    public PengeluaranService(PengeluaranRepository pengeluaranRepository,
                              AkunRepository akunRepository,
                              EntityManager entityManager) {
        this.pengeluaranRepository = pengeluaranRepository;
        this.akunRepository = akunRepository;
        this.entityManager = entityManager;
    }

    // bulan null = semua bulan, jenis kosong = semua jenis. terbaru di atas
    public List<Pengeluaran> cari(YearMonth bulan, String jenis, String username) {
        Akun akun = ambilAkun(username);
        List<Pengeluaran> daftar = bulan == null
                ? pengeluaranRepository.findAll()
                : pengeluaranRepository.findByTglPengeluaranBetween(bulan.atDay(1), bulan.atEndOfMonth());
        return daftar.stream()
                .filter(p -> bolehAkses(p, akun))
                .filter(p -> jenis.isEmpty() || jenis.equals(p.getJenisPengeluaran()))
                .sorted(Comparator.comparing(Pengeluaran::getTglPengeluaran)
                        .thenComparing(p -> nomor(p.getIdPengeluaran())).reversed())
                .toList();
    }

    public long total(List<Pengeluaran> daftar) {
        return daftar.stream().mapToLong(Pengeluaran::getJumlah).sum();
    }

    // kosong kalau tidak ada, atau bukan catatan milik karyawan ini
    public Optional<Pengeluaran> ambil(String id, String username) {
        Akun akun = ambilAkun(username);
        return pengeluaranRepository.findById(id).filter(p -> bolehAkses(p, akun));
    }

    @Transactional
    public String tambah(PengeluaranForm form, String username) {
        Staff staff = ambilAkun(username).getStaff();
        if (staff == null) throw new PesananException("Akun ini tidak terhubung ke data staff");

        Pengeluaran p = new Pengeluaran();
        p.setIdPengeluaran(buatIdBaru());
        p.setStaff(staff);
        isi(p, form);
        entityManager.persist(p); // persist: gagal kalau ID sudah dipakai, jadi tidak menimpa data lain
        return p.getIdPengeluaran();
    }

    // pencatatnya tidak berubah walaupun diubah oleh pemilik
    public void ubah(Pengeluaran p, PengeluaranForm form) {
        isi(p, form);
        pengeluaranRepository.save(p);
    }

    public void hapus(Pengeluaran p) {
        pengeluaranRepository.delete(p);
    }

    private void isi(Pengeluaran p, PengeluaranForm form) {
        p.setTglPengeluaran(form.getTglPengeluaran());
        p.setJenisPengeluaran(form.getJenisPengeluaran());
        p.setKeterangan(form.getKeterangan().trim());
        p.setJumlah(form.getJumlah());
    }

    private boolean bolehAkses(Pengeluaran p, Akun akun) {
        return "PEMILIK".equals(akun.getRole())
                || (akun.getStaff() != null && akun.getStaff().getIdStaff().equals(p.getStaff().getIdStaff()));
    }

    private Akun ambilAkun(String username) {
        return akunRepository.findByUsername(username).orElseThrow();
    }

    // nomor terbesar + 1, contoh: PG007 -> PG008
    private String buatIdBaru() {
        int terbesar = pengeluaranRepository.findAll().stream()
                .mapToInt(p -> nomor(p.getIdPengeluaran()))
                .max()
                .orElse(0);
        return String.format("PG%03d", terbesar + 1);
    }

    private int nomor(String id) {
        return id.matches("PG\\d{1,8}") ? Integer.parseInt(id.substring(2)) : 0;
    }
}
