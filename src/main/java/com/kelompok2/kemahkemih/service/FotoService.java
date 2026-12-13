package com.kelompok2.kemahkemih.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

// menyimpan dan menghapus file foto di folder uploads/ (di luar src, jadi tidak hilang saat build)
@Service
public class FotoService {

    public static final Path FOLDER = Path.of("uploads").toAbsolutePath();

    private static final long UKURAN_MAKS = 2 * 1024 * 1024; // 2 MB
    private static final Map<String, String> EKSTENSI = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp");

    public boolean adaFile(MultipartFile file) {
        return file != null && !file.isEmpty();
    }

    // hasilnya pesan error, atau null kalau file boleh dipakai
    public String cekFoto(MultipartFile file) {
        if (!adaFile(file)) return null;
        if (file.getContentType() == null || !EKSTENSI.containsKey(file.getContentType())) {
            return "Foto harus berupa file JPG, PNG, atau WEBP";
        }
        if (file.getSize() > UKURAN_MAKS) {
            return "Ukuran foto maksimal 2 MB";
        }
        return null;
    }

    // hasilnya nama file yang disimpan ke database, contoh: B001-1765600000000.jpg
    public String simpan(MultipartFile file, String awalan) {
        // nama asli dari pengguna sengaja tidak dipakai, supaya aman dan tidak bentrok
        String namaFile = awalan + "-" + System.currentTimeMillis() + EKSTENSI.get(file.getContentType());
        try (InputStream isi = file.getInputStream()) {
            Files.createDirectories(FOLDER);
            Files.copy(isi, FOLDER.resolve(namaFile));
            return namaFile;
        } catch (IOException e) {
            throw new UncheckedIOException("Foto gagal disimpan", e);
        }
    }

    public void hapus(String namaFile) {
        if (namaFile == null) return;
        try {
            Files.deleteIfExists(FOLDER.resolve(namaFile));
        } catch (IOException e) {
            // data barang sudah tersimpan, jadi file lama yang tertinggal cukup dicatat
            System.out.println(">> Foto lama gagal dihapus: " + namaFile);
        }
    }
}
