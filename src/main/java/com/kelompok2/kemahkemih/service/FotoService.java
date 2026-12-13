package com.kelompok2.kemahkemih.service;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

// menyimpan dan menghapus file foto. foldernya di luar src, jadi tidak hilang saat build
@Service
public class FotoService {

    // foto barang: boleh dilihat siapa saja lewat alamat /uploads/...
    public static final Path FOLDER = Path.of("uploads").toAbsolutePath();
    // bukti bayar dan foto komplain: data pribadi, hanya keluar lewat controller yang mengecek pemiliknya
    private static final Path FOLDER_BUKTI = Path.of("bukti-bayar").toAbsolutePath();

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
        return simpanKe(FOLDER, file, awalan);
    }

    public String simpanBukti(MultipartFile file, String awalan) {
        return simpanKe(FOLDER_BUKTI, file, awalan);
    }

    // jawaban untuk browser: gambarnya, atau 404 kalau tidak ada
    public ResponseEntity<Resource> tampilkanBukti(String namaFile) {
        if (namaFile == null) return ResponseEntity.notFound().build();
        Resource file = new FileSystemResource(FOLDER_BUKTI.resolve(namaFile));
        if (!file.exists()) return ResponseEntity.notFound().build();

        // jenis gambar (jpg / png / webp) ditentukan dari akhiran nama filenya
        MediaType jenis = MediaTypeFactory.getMediaType(file).orElse(MediaType.APPLICATION_OCTET_STREAM);
        return ResponseEntity.ok().contentType(jenis).body(file);
    }

    private String simpanKe(Path folder, MultipartFile file, String awalan) {
        // nama asli dari pengguna sengaja tidak dipakai, supaya aman dan tidak bentrok
        String namaFile = awalan + "-" + System.currentTimeMillis() + EKSTENSI.get(file.getContentType());
        try (InputStream isi = file.getInputStream()) {
            Files.createDirectories(folder);
            Files.copy(isi, folder.resolve(namaFile));
            return namaFile;
        } catch (IOException e) {
            throw new UncheckedIOException("Foto gagal disimpan", e);
        }
    }

    public void hapus(String namaFile) {
        hapusDari(FOLDER, namaFile);
    }

    public void hapusBukti(String namaFile) {
        hapusDari(FOLDER_BUKTI, namaFile);
    }

    private void hapusDari(Path folder, String namaFile) {
        if (namaFile == null) return;
        try {
            Files.deleteIfExists(folder.resolve(namaFile));
        } catch (IOException e) {
            // datanya sudah tersimpan, jadi file lama yang tertinggal cukup dicatat
            System.out.println(">> Foto lama gagal dihapus: " + namaFile);
        }
    }
}
