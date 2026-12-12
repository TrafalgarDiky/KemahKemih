---
name: kemahkemih-ui
description: Aturan tampilan KemahKemih. Pakai setiap kali membuat atau mengubah halaman Thymeleaf, CSS, atau JS di project ini (landing, login/daftar, sidebar, dashboard, master, transaksi, laporan).
---

# KemahKemih UI

Project ini Spring Boot + Thymeleaf (Java 21, MySQL XAMPP), tugas kuliah Pemrograman Java Web & Enterprise (Kelompok 2).
Referensi tampilan ada di `design-reference/` — baca `design-reference/README.md` dan buka HTML + screenshot halaman yang dikerjakan sebelum menulis kode.

## Cara kerja

1. Kerjakan **satu halaman per permintaan**. Sebutkan file yang akan dibuat/diubah sebelum mulai.
2. Samakan tampilan dengan `design-reference/html/<halaman>.html` dan `design-reference/screenshots/<halaman>.jpg`: warna, jarak, ukuran huruf, radius, ikon.
3. Setelah selesai, jelaskan singkat apa yang berubah dan bagian Thymeleaf yang dipakai (`th:each`, `th:if`, `th:replace`, dst.), karena pemilik project harus bisa menjelaskannya saat presentasi.

## Struktur file

- Template: `src/main/resources/templates/` — halaman staff di `staff/`, khusus pemilik di `pemilik/`, pelanggan di `pelanggan/`.
- Potongan yang dipakai ulang jadi **fragment** di `templates/fragments/` (mis. `sidebar.html`, `topbar.html`), dipanggil dengan `th:replace="~{fragments/sidebar :: sidebar}"`.
- CSS di `static/css/`, JS di `static/js/`, gambar di `static/img/`. Jangan menulis CSS panjang inline di template; pakai class.
- Path statis selalu lewat Thymeleaf: `th:href="@{/css/app.css}"`, `th:src="@{/img/night.jpg}"`.

## Aturan tampilan

- Font: `"Euclid Circular B", "Poppins", system-ui, sans-serif` (Poppins dari Google Fonts).
- Ikon: Phosphor (`<script src="https://unpkg.com/@phosphor-icons/web@2.1.1"></script>`, `<i class="ph ph-tent"></i>`). Tidak pakai emoji.
- Aksen `#F2A65A` (hover `#F6B877`, teks di atasnya `#2A1B0E`). Teks putih, sekunder `rgba(255,255,255,.68)`.
- Setelah login semua role memakai latar `night.jpg` + overlay gelap; isi halaman berupa kartu kaca (`rgba(255,255,255,.07)`, border `rgba(255,255,255,.14)`, radius 24px, `backdrop-filter: blur(24px)`).
- Sidebar kaca 260px sesuai `design-reference/html/dashboard-*.html` (CSS `.sidebar` ada di `<style>` file tersebut), submenu buka-tutup dengan JS kecil.
- Tombol pil tinggi ≥ 44px; tabel lebar dibungkus `overflow-x: auto`.
- Halaman tetap rapi di lebar HP (grid `repeat(auto-fit, minmax(...))`, flex-wrap).

## Role dan data login

- Nama dan role yang sedang login tersedia di semua template lewat `InfoLoginAdvice`: `${namaLogin}`, `${roleLogin}` (PEMILIK / KARYAWAN / PELANGGAN), `${roleLabel}`.
- Menu yang tampil mengikuti tabel di `design-reference/README.md`. Sembunyikan menu dengan `th:if="${roleLogin == 'PEMILIK'}"`; hak akses sebenarnya tetap dijaga oleh `SecurityConfig`.

## Jangan

- Jangan mengubah entity (`model/`), repository, `SecurityConfig`, `application.properties`, atau `DataSeeder` kecuali diminta jelas.
- Jangan menambah framework frontend (React, Vue, Tailwind build, dsb.). Cukup HTML + CSS + JS biasa + Thymeleaf.
- Jangan menghapus file di `design-reference/`.
