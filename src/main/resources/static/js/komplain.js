// Form komplain: setiap barang yang dicentang memunculkan satu kotak isian
const formKomplain = document.getElementById("formKomplain");
const pesananDipilih = document.getElementById("idPenyewaan");
const pilihanBarang = formKomplain.querySelectorAll("input[data-item]");

// ganti pesanan = muat ulang halaman, supaya server menampilkan barang dari pesanan itu
pesananDipilih.addEventListener("change", () => {
  location.replace(formKomplain.action + "?idPenyewaan=" + encodeURIComponent(pesananDipilih.value));
});

function aturIsian() {
  let dipilih = 0;
  pilihanBarang.forEach((centang) => {
    const kotak = document.getElementById("kotak-" + centang.dataset.item);
    kotak.hidden = !centang.checked;
    kotak.disabled = !centang.checked; // fieldset yang disabled tidak ikut terkirim
    if (centang.checked) dipilih++;
  });
  document.getElementById("belumPilihBarang")?.toggleAttribute("hidden", dipilih > 0);
  // pesan ini muncul di browser kalau tombol kirim diklik tanpa memilih barang
  pilihanBarang[0]?.setCustomValidity(dipilih > 0 ? "" : "Pilih minimal satu barang yang bermasalah");
}

pilihanBarang.forEach((centang) => centang.addEventListener("change", aturIsian));

// tombol dimatikan setelah diklik, supaya klik dua kali tidak membuat dua komplain
const tombolKirim = formKomplain.querySelector("button[type=submit]");
formKomplain.addEventListener("submit", () => { tombolKirim.disabled = true; });
// pageshow juga jalan saat kembali lewat tombol Back, ketika browser mengisi ulang pilihannya
window.addEventListener("pageshow", () => { tombolKirim.disabled = false; aturIsian(); });
aturIsian();
