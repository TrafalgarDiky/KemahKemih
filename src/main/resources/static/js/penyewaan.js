// Form buat pesanan: tampilkan / sembunyikan bagian antar dan hitung perkiraan total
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

formPesanan.addEventListener("input", hitungTotal);
hitungTotal();

// tombol dimatikan setelah diklik, supaya klik dua kali tidak membuat dua pesanan
const tombolKirim = formPesanan.querySelector("button[type=submit]");
formPesanan.addEventListener("submit", () => { tombolKirim.disabled = true; });
window.addEventListener("pageshow", () => { tombolKirim.disabled = false; });
