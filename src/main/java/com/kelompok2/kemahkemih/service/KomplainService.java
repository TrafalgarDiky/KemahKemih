package com.kelompok2.kemahkemih.service;

import com.kelompok2.kemahkemih.dto.KomplainForm;
import com.kelompok2.kemahkemih.model.Akun;
import com.kelompok2.kemahkemih.model.Komplain;
import com.kelompok2.kemahkemih.model.Penyewaan;
import com.kelompok2.kemahkemih.repository.AkunRepository;
import com.kelompok2.kemahkemih.repository.KomplainRepository;
import com.kelompok2.kemahkemih.repository.PenyewaanRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

// Alur status: Baru -> Diproses -> Selesai (bisa dibuka lagi kalau masalahnya belum beres)
@Service
public class KomplainService {

    public static final List<String> STATUS = List.of("Baru", "Diproses", "Selesai");

    private static final int MAKS_TANGGAPAN = 1000;

    private final KomplainRepository komplainRepository;
    private final PenyewaanRepository penyewaanRepository;
    private final AkunRepository akunRepository;
    private final EntityManager entityManager;

    public KomplainService(KomplainRepository komplainRepository,
                           PenyewaanRepository penyewaanRepository,
                           AkunRepository akunRepository,
                           EntityManager entityManager) {
        this.komplainRepository = komplainRepository;
        this.penyewaanRepository = penyewaanRepository;
        this.akunRepository = akunRepository;
        this.entityManager = entityManager;
    }

    // cari lewat ID komplain, ID pesanan, atau nama pelanggan, terbaru di atas
    public List<Komplain> cari(String kataKunci, String status) {
        String kunci = kataKunci.trim().toLowerCase();
        return komplainRepository.findAll().stream()
                .filter(k -> status.isEmpty() || status.equals(k.getStatus()))
                .filter(k -> k.getIdKomplain().toLowerCase().contains(kunci)
                        || k.getPenyewaan().getIdPenyewaan().toLowerCase().contains(kunci)
                        || k.getPenyewaan().getPelanggan().getNamaPelanggan().toLowerCase().contains(kunci))
                .sorted(Comparator.comparing(Komplain::getTglKomplain)
                        .thenComparing(k -> nomor(k.getIdKomplain())).reversed())
                .toList();
    }

    public Optional<Komplain> ambil(String id) {
        return komplainRepository.findById(id);
    }

    // pesanan yang bisa dikomplain: semua kecuali yang dibatalkan
    public List<Penyewaan> pilihanPesanan() {
        return penyewaanRepository.findAll(Sort.by("tglPesan").descending()).stream()
                .filter(this::bisaDikomplain)
                .toList();
    }

    @Transactional
    public String buat(KomplainForm form) {
        Penyewaan p = penyewaanRepository.findById(form.getIdPenyewaan())
                .filter(this::bisaDikomplain)
                .orElseThrow(() -> new PesananException("Pesanan itu tidak bisa dikomplain"));

        Komplain k = new Komplain();
        k.setPenyewaan(p);
        k.setTglKomplain(LocalDate.now());
        k.setIsiKomplain(form.getIsiKomplain().trim());
        k.setStatus("Baru");
        k.setIdKomplain(buatIdBaru());
        entityManager.persist(k);
        return k.getIdKomplain();
    }

    // menyimpan tanggapan sekaligus memindahkan status ke Diproses atau Selesai
    @Transactional
    public void tanggapi(String id, String tanggapan, String statusBaru, String usernameStaff) {
        String isi = tanggapan.replace("\r\n", "\n").trim();
        pastikan("Diproses".equals(statusBaru) || "Selesai".equals(statusBaru), "Status tidak dikenal");
        pastikan(isi.length() <= MAKS_TANGGAPAN, "Tanggapan maksimal " + MAKS_TANGGAPAN + " karakter");
        pastikan(!"Selesai".equals(statusBaru) || !isi.isEmpty(), "Isi tanggapan dulu sebelum komplain diselesaikan");

        Komplain k = kunci(id);
        pastikan(!"Selesai".equals(k.getStatus()), "Komplain ini sudah selesai");
        k.setTanggapan(isi.isEmpty() ? null : isi);
        k.setStatus(statusBaru);
        catatStaff(k, usernameStaff);
    }

    @Transactional
    public void bukaLagi(String id, String usernameStaff) {
        Komplain k = kunci(id);
        pastikan("Selesai".equals(k.getStatus()), "Komplain ini belum selesai");
        k.setStatus("Diproses");
        catatStaff(k, usernameStaff);
    }

    private boolean bisaDikomplain(Penyewaan p) {
        return !"Dibatalkan".equals(p.getStatus());
    }

    // staff yang terakhir menangani
    private void catatStaff(Komplain k, String username) {
        akunRepository.findByUsername(username).map(Akun::getStaff).ifPresent(k::setStaff);
    }

    // ambil data terbaru dan kunci barisnya, supaya dua staff tidak mengubah bersamaan
    private Komplain kunci(String id) {
        Komplain k = entityManager.find(Komplain.class, id);
        if (k == null) throw new PesananException("Komplain tidak ditemukan");
        entityManager.refresh(k, LockModeType.PESSIMISTIC_WRITE);
        return k;
    }

    private void pastikan(boolean syarat, String pesan) {
        if (!syarat) throw new PesananException(pesan);
    }

    // nomor terbesar + 1, contoh: KP002 -> KP003
    private String buatIdBaru() {
        int terbesar = komplainRepository.findAll().stream()
                .mapToInt(k -> nomor(k.getIdKomplain()))
                .max()
                .orElse(0);
        return String.format("KP%03d", terbesar + 1);
    }

    private int nomor(String id) {
        return id.matches("KP\\d{1,8}") ? Integer.parseInt(id.substring(2)) : 0;
    }
}
