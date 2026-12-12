# Design Reference — KemahKemih (Kelompok 2)

Bahan referensi UI/UX untuk diimplementasikan ke project Spring Boot + Thymeleaf ini.
Desain aslinya ada di canvas Claude Design "UI/UX Sistem Penyewaan Alat Camping — Kelompok 2".
Folder ini **bukan** bagian dari aplikasi (tidak ikut ter-build): hanya contoh tampilan.

## Isi folder

| Folder / file | Isi |
|---|---|
| `html/landing.html` | Landing page (3 section: sunrise, magrib, night + footer merek berjalan) |
| `html/popup-masuk.html`, `html/popup-daftar.html` | Pop-up Masuk / Daftar model slide |
| `html/dashboard-pemilik.html` | Dashboard role PEMILIK (sidebar menu lengkap) |
| `html/dashboard-karyawan.html` | Dashboard role KARYAWAN (menu terbatas) |
| `html/beranda-pelanggan.html` | Beranda role PELANGGAN |
| `screenshots/*.jpg` | Tangkapan layar tiap halaman di atas (lebar 1440px) |
| `img/` | Foto latar (sunrise, magrib, night) dan logo KemahKemih (3 versi) |
| `landing-thymeleaf/` | Landing page yang SUDAH dikonversi ke Thymeleaf (index.html, landing.css, landing.js) + parallax GSAP |

Buka file di `html/` langsung di browser untuk melihat tampilan dan interaksinya
(submenu sidebar bisa dibuka-tutup, pop-up bisa digeser).

## Aturan desain

- **Font**: "Euclid Circular B" (kalau file font tersedia di `static/fonts/`), cadangan **Poppins** (Google Fonts).
- **Ikon**: Phosphor Icons (`https://unpkg.com/@phosphor-icons/web@2.1.1`, kelas `ph ph-<nama>`), di HTML referensi ditanam sebagai SVG.
- **Warna**:
  - aksen / tombol utama: `#F2A65A` (hover `#F6B877`), teks di atasnya `#2A1B0E`
  - latar halaman setelah login: foto `night.jpg` + overlay `linear-gradient(180deg, rgba(10,12,36,.35), rgba(10,12,36,.70))`
  - kartu kaca: `rgba(255,255,255,.07)`, border `1px solid rgba(255,255,255,.14)`, radius 24px, `backdrop-filter: blur(24px)`
  - teks utama putih, teks sekunder `rgba(255,255,255,.68)`
  - chip status: amber (menunggu), hijau (lunas/disewa/selesai), biru (dipesan/diantar/diproses), merah (belum bayar/baru/stok habis), abu
- **Sidebar**: kaca, lebar 260px, radius 34px, submenu buka-tutup (grid-template-rows 0fr → 1fr), "Keluar" di paling bawah.
- **Tombol**: bentuk pil (radius 999px), tinggi minimal 44px.

## Menu per role

| Menu | Pemilik | Karyawan | Pelanggan |
|---|:-:|:-:|:-:|
| Dashboard | ✓ | ✓ | – |
| Master: Pelanggan, Barang | ✓ | ✓ | – |
| Master: Staff & Akun | ✓ | – | – |
| Transaksi: Penyewaan, Pengembalian, Komplain, Pengeluaran | ✓ | ✓ | – |
| Laporan: Penyewaan | ✓ | ✓ | – |
| Laporan: Pengeluaran, Laba | ✓ | – | – |
| Beranda, Katalog, Pesanan Saya, Komplain, Profil | – | – | ✓ |

URL: `/staff/**` (pemilik + karyawan), `/pemilik/**` (khusus pemilik), `/pelanggan/**` (pelanggan).

## Urutan implementasi yang disarankan

1. Pasang landing (`landing-thymeleaf/`) + aset `img/` ke `src/main/resources/static/img/`
2. Fragment sidebar + layout halaman staff
3. Dashboard Pemilik → Dashboard Karyawan
4. Layout pelanggan + Beranda Pelanggan
5. Halaman master, transaksi, laporan (desain mengikuti gaya yang sama)

Setiap selesai satu halaman: jalankan aplikasi, cek di browser, lalu `git commit`.
