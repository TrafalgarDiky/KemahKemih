// Form catat pengembalian: hitung perkiraan denda dan tampilkan bagian bayar kalau ada denda
const formPengembalian = document.getElementById("formPengembalian");
const rupiah = (angka) => "Rp " + angka.toLocaleString("id-ID");

function hitungDenda() {
  const kembali = Date.parse(document.getElementById("tglKembali").value);
  const batas = Date.parse(formPengembalian.dataset.batas);
  const hariTelat = Math.max(0, (kembali - batas) / 86400000 || 0);

  // denda telat = hari telat x harga sewa per hari semua barang
  const telat = hariTelat * Number(formPengembalian.dataset.sewaPerHari);
  const rusak = Number(document.getElementById("dendaKerusakan").value.replace(/\D/g, "")); // titik ribuan dibuang dulu

  document.getElementById("rincianDenda").textContent =
    (hariTelat ? `Telat ${hariTelat} hari ${rupiah(telat)}` : "Tepat waktu") + (rusak ? ` + rusak ${rupiah(rusak)}` : "");
  document.getElementById("totalDenda").textContent = rupiah(telat + rusak);
  document.getElementById("bagianBayar").hidden = telat + rusak === 0;
}

formPengembalian.addEventListener("input", hitungDenda);
hitungDenda();
