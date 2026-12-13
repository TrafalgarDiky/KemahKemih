// Form buat pesanan: pilih barang seperti kasir, cari pelanggan, dan hitung perkiraan total
const formPesanan = document.getElementById("formPesanan");
const caraTerima = document.getElementById("caraTerima");
const bagianAntar = document.getElementById("bagianAntar");
const rupiah = (angka) => "Rp " + angka.toLocaleString("id-ID");

function hitungTotal() {
  const diantar = caraTerima.value === "Diantar";
  bagianAntar.hidden = !diantar;

  // tanggal awal dan akhir sama-sama dihitung: 18-20 Des = 3 hari
  const sewa = Date.parse(document.getElementById("tglSewa").value);
  const kembali = Date.parse(document.getElementById("tglKembali").value);
  const hari = (kembali - sewa) / 86400000 + 1;

  let perHari = 0;
  let unit = 0;
  document.querySelectorAll(".kotak-jumlah").forEach((input) => {
    const jumlah = Math.max(0, Number(input.value) || 0);
    unit += jumlah;
    perHari += jumlah * Number(input.dataset.harga);
  });

  const rincian = document.getElementById("rincianTotal");
  const total = document.getElementById("totalPesanan");
  if (unit === 0 || !(hari >= 1)) {
    rincian.textContent = unit === 0 ? "Belum ada barang dipilih" : "Periksa tanggal sewa";
    total.textContent = "Rp 0";
    return;
  }

  const ongkir = diantar ? Number(document.getElementById("ongkir").value.replace(/\D/g, "")) : 0;
  rincian.textContent = `${unit} unit × ${hari} hari` + (ongkir ? ` + ongkir ${rupiah(ongkir)}` : "");
  total.textContent = rupiah(perHari * hari + ongkir);
}

// ================= PILIH BARANG =================
const cariBarang = document.getElementById("cariBarang");
const rakItem = document.querySelectorAll(".rak-item");
const tombolKategori = document.querySelectorAll("#saringKategori button");
const barisDipesan = document.querySelectorAll("#daftarDipesan li");
let kategoriAktif = tombolKategori[0].dataset.kategori;

// kotak cari kosong = tampilkan satu kategori; kalau diisi = cari di semua kategori
function saringBarang() {
  const kata = cariBarang.value.trim().toLowerCase();
  let tampil = 0;
  rakItem.forEach((item) => {
    const cocok = kata ? item.dataset.nama.toLowerCase().includes(kata) : item.dataset.kategori === kategoriAktif;
    item.hidden = !cocok;
    if (cocok) tampil++;
  });
  tombolKategori.forEach((tombol) => {
    const aktif = !kata && tombol.dataset.kategori === kategoriAktif;
    tombol.classList.toggle("terpilih", aktif);
    tombol.setAttribute("aria-pressed", aktif);
  });
  const kosong = document.getElementById("rakKosong");
  kosong.hidden = tampil > 0;
  kosong.textContent = kata ? "Tidak ada barang yang cocok." : "Belum ada barang di kategori ini.";
}

tombolKategori.forEach((tombol) => tombol.addEventListener("click", () => {
  kategoriAktif = tombol.dataset.kategori;
  cariBarang.value = "";
  saringBarang();
}));
cariBarang.addEventListener("input", saringBarang);
document.getElementById("tombolCari").addEventListener("click", () => { saringBarang(); cariBarang.focus(); });

// ubah jumlah satu barang: 0 = keluar dari daftar, paling banyak sesuai stok
function aturJumlah(baris, jumlah) {
  const input = baris.querySelector(".kotak-jumlah");
  const baru = Math.min(Math.max(Math.floor(jumlah) || 0, 0), Number(input.max));
  input.value = baru || "";
  baris.hidden = baru === 0;
  tampilkanDipesan();
  hitungTotal();
}

// angka di judul "Barang dipesan" dan tanda jumlah di rak mengikuti isi daftar
function tampilkanDipesan() {
  let jenis = 0;
  barisDipesan.forEach((baris) => {
    if (!baris.hidden) jenis++;
    const jumlah = Number(baris.querySelector(".kotak-jumlah").value) || 0;
    const item = document.querySelector(`.rak-item[data-id="${baris.dataset.id}"]`);
    const tanda = item.querySelector(".rak-jumlah");
    item.classList.toggle("dipilih", jumlah > 0);
    tanda.hidden = jumlah <= 0;
    tanda.textContent = jumlah + "×";
  });
  document.getElementById("jumlahDipesan").textContent = jenis;
  document.getElementById("dipesanKosong").hidden = jenis > 0;
}

rakItem.forEach((item) => item.addEventListener("click", () => {
  const baris = document.querySelector(`#daftarDipesan li[data-id="${item.dataset.id}"]`);
  aturJumlah(baris, Number(baris.querySelector(".kotak-jumlah").value) + 1);
}));

barisDipesan.forEach((baris) => {
  const input = baris.querySelector(".kotak-jumlah");
  baris.querySelectorAll("[data-ubah]").forEach((tombol) => tombol.addEventListener("click", () => {
    aturJumlah(baris, Number(input.value) + Number(tombol.dataset.ubah));
  }));
  baris.querySelector("[data-hapus]").addEventListener("click", () => aturJumlah(baris, 0));
  input.addEventListener("input", tampilkanDipesan);
  input.addEventListener("change", () => aturJumlah(baris, Number(input.value))); // selesai mengetik
});

// ================= PILIH PELANGGAN =================
const noKtp = document.getElementById("noKtp");
const cariPelanggan = document.getElementById("cariPelanggan");
const hasilPelanggan = document.getElementById("hasilPelanggan");
const pelangganTerpilih = document.getElementById("pelangganTerpilih");
const tombolPelanggan = hasilPelanggan.querySelectorAll("button");

function saringPelanggan() {
  const kata = cariPelanggan.value.trim().toLowerCase();
  const angka = kata.replace(/[\s-]/g, ""); // 0812-3456 tetap cocok dengan 08123456
  let cocok = 0;
  tombolPelanggan.forEach((tombol) => {
    const sama = tombol.dataset.nama.toLowerCase().includes(kata) || (tombol.dataset.hp || "").includes(angka);
    tombol.hidden = !sama;
    if (sama) cocok++;
  });
  document.getElementById("pelangganKosong").hidden = cocok > 0;
  hasilPelanggan.hidden = kata === "";
}

function pilihPelanggan(tombol) {
  noKtp.value = tombol ? tombol.dataset.ktp : "";
  document.getElementById("namaTerpilih").textContent = tombol ? tombol.dataset.nama : "";
  document.getElementById("hpTerpilih").textContent = tombol ? tombol.dataset.hp : "";
  pelangganTerpilih.hidden = !tombol;
  cariPelanggan.hidden = Boolean(tombol);
  cariPelanggan.value = "";
  hasilPelanggan.hidden = true;
}

cariPelanggan.addEventListener("input", saringPelanggan);
tombolPelanggan.forEach((tombol) => tombol.addEventListener("click", () => {
  pilihPelanggan(tombol);
  document.getElementById("gantiPelanggan").focus();
}));
document.getElementById("gantiPelanggan").addEventListener("click", () => { pilihPelanggan(null); cariPelanggan.focus(); });

// Enter di kotak cari atau jumlah tidak boleh langsung mengirim pesanan
formPesanan.addEventListener("keydown", (e) => {
  if (e.key !== "Enter" || !e.target.matches("#cariBarang, #cariPelanggan, .kotak-jumlah")) return;
  e.preventDefault();
  if (e.target.matches(".kotak-jumlah")) e.target.blur();
});

// keadaan awal, termasuk saat form tampil lagi karena ada isian yang salah atau tombol Kembali di browser
function tampilkanAwal() {
  barisDipesan.forEach((baris) => {
    baris.hidden = !(Number(baris.querySelector(".kotak-jumlah").value) > 0) && !baris.querySelector(".salah");
  });
  saringBarang();
  tampilkanDipesan();
  pilihPelanggan([...tombolPelanggan].find((tombol) => tombol.dataset.ktp === noKtp.value));
  hitungTotal();
}
formPesanan.addEventListener("input", hitungTotal);
tampilkanAwal();

// tombol dimatikan setelah diklik, supaya klik dua kali tidak membuat dua pesanan
const tombolKirim = formPesanan.querySelector("button[type=submit]");
formPesanan.addEventListener("submit", () => { tombolKirim.disabled = true; });
window.addEventListener("pageshow", () => { tombolKirim.disabled = false; tampilkanAwal(); });
