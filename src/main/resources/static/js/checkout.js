// Halaman checkout: tampilkan alamat dan info ongkir hanya kalau barang diantar
const formCheckout = document.getElementById("formCheckout");
const caraTerima = document.getElementById("caraTerima");
const metodeBayar = document.getElementById("metodeBayar");
const cash = metodeBayar.querySelector("option[value=Cash]");

function aturCaraTerima() {
  const diantar = caraTerima.value === "Diantar";
  document.querySelectorAll("[data-khusus-antar]").forEach((x) => { x.hidden = !diantar; });

  // cash hanya bisa dibayar di toko
  cash.disabled = diantar;
  if (diantar && cash.selected) metodeBayar.value = "Transfer";
}

caraTerima.addEventListener("change", aturCaraTerima);
aturCaraTerima();

// tombol dimatikan setelah diklik, supaya klik dua kali tidak membuat dua pesanan
const tombolPesan = formCheckout.querySelector("button[type=submit]");
formCheckout.addEventListener("submit", () => { tombolPesan.disabled = true; });
window.addEventListener("pageshow", () => { tombolPesan.disabled = false; });
