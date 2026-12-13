package com.kelompok2.kemahkemih.service;

import com.kelompok2.kemahkemih.dto.BarangForm;
import com.kelompok2.kemahkemih.model.Barang;
import com.kelompok2.kemahkemih.repository.BarangRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class BarangService {

    public static final List<String> KATEGORI = List.of("Tenda", "Carrier", "Tidur", "Masak", "Jacket", "Alas Kaki", "Lainnya");

    private final BarangRepository barangRepository;
    private final FotoService fotoService;

    public BarangService(BarangRepository barangRepository, FotoService fotoService) {
        this.barangRepository = barangRepository;
        this.fotoService = fotoService;
    }

    // kata kunci dan kategori boleh kosong (artinya tampilkan semua)
    public List<Barang> cari(String kataKunci, String kategori) {
        return barangRepository.findByNamaBarangContainingIgnoreCase(kataKunci.trim()).stream()
                .filter(b -> kategori.isEmpty() || kategori.equals(b.getKategori()))
                .sorted(Comparator.comparing(b -> b.getIdBarang()))
                .toList();
    }

    // 6 barang pertama (urut id) untuk section katalog di landing page
    public List<Barang> barangLanding() {
        return barangRepository.findAll(PageRequest.of(0, 6, Sort.by("idBarang"))).getContent();
    }

    public Optional<Barang> ambil(String id) {
        return barangRepository.findById(id);
    }

    public Barang tambah(BarangForm form) {
        Barang barang = new Barang();
        barang.setIdBarang(buatIdBaru());
        return simpan(barang, form);
    }

    public Barang ubah(Barang barang, BarangForm form) {
        return simpan(barang, form);
    }

    private Barang simpan(Barang barang, BarangForm form) {
        barang.setNamaBarang(form.getNamaBarang().trim());
        barang.setKategori(form.getKategori());
        barang.setDeskripsi(form.getDeskripsi());
        barang.setHargaSewaPerHari(form.getHargaSewaPerHari());
        barang.setStok(form.getStok());

        // foto hanya diganti kalau ada file baru yang dipilih
        String fotoLama = barang.getFoto();
        boolean gantiFoto = fotoService.adaFile(form.getFileFoto());
        if (gantiFoto) {
            barang.setFoto(fotoService.simpan(form.getFileFoto(), barang.getIdBarang()));
        }

        Barang hasil = barangRepository.save(barang);
        if (gantiFoto) fotoService.hapus(fotoLama);
        return hasil;
    }

    // hasilnya false kalau barang tidak bisa dihapus karena sudah tercatat di penyewaan
    public boolean hapus(Barang barang) {
        try {
            barangRepository.delete(barang);
        } catch (DataIntegrityViolationException e) {
            return false; // ditolak database karena foreign key di detail_penyewaan
        }
        fotoService.hapus(barang.getFoto());
        return true;
    }

    // nomor terbesar + 1, contoh: B006 -> B007
    private String buatIdBaru() {
        int terbesar = barangRepository.findAll().stream()
                .map(b -> b.getIdBarang())
                .filter(id -> id.matches("B\\d{1,8}"))
                .mapToInt(id -> Integer.parseInt(id.substring(1)))
                .max()
                .orElse(0);
        return String.format("B%03d", terbesar + 1);
    }
}
