// Form komplain: barang, jumlah, dan foto mengikuti pesanan dan barang yang dipilih
const formKomplain = document.getElementById("formKomplain");
const pesananDipilih = document.getElementById("idPenyewaan");
const jumlahUnit = document.getElementById("jumlah");
const fotoBukti = document.getElementById("fileFoto");
const fotoWajib = fotoBukti.dataset.wajib === "true";

function aturIsian() {
  document.querySelectorAll("[data-pesanan]").forEach((grup) => {
    const cocok = grup.dataset.pesanan === pesananDipilih.value;
    grup.hidden = !cocok;
    grup.disabled = !cocok; // fieldset yang disabled tidak ikut terkirim
  });
  document.getElementById("belumPilihPesanan").hidden = pesananDipilih.value !== "";

  // data-unit = jumlah yang disewa; "Masalah lain" tidak punya data-unit
  const barang = formKomplain.querySelector("fieldset:not([disabled]) input[name=idBarang]:checked");
  const unit = barang ? Number(barang.dataset.unit || 0) : 0;
  document.getElementById("bagianJumlah").hidden = unit < 2;
  jumlahUnit.max = Math.max(unit, 1);
  if (unit < 2) jumlahUnit.value = 1;

  // foto hanya wajib kalau pelanggan mengomplain barang
  const masalahLain = barang && unit === 0;
  fotoBukti.required = fotoWajib && !masalahLain;
  document.getElementById("fotoOpsional").hidden = fotoBukti.required;
}

formKomplain.addEventListener("change", aturIsian);

// tombol dimatikan setelah diklik, supaya klik dua kali tidak membuat dua komplain
const tombolKirim = formKomplain.querySelector("button[type=submit]");
formKomplain.addEventListener("submit", () => { tombolKirim.disabled = true; });
// pageshow juga jalan saat kembali lewat tombol Back, ketika browser mengisi ulang pilihannya
window.addEventListener("pageshow", () => { tombolKirim.disabled = false; aturIsian(); });
aturIsian();
