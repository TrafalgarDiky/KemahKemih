// Halaman keranjang: hitung total dan simpan otomatis setiap isian berubah
const formKeranjang = document.getElementById("formKeranjang");

if (formKeranjang) {
  const rupiah = (angka) => "Rp " + angka.toLocaleString("id-ID");
  const kotakJumlah = formKeranjang.querySelectorAll(".kotak-jumlah");

  const hitungTotal = () => {
    // tanggal awal dan akhir sama-sama dihitung: 18-20 Des = 3 hari
    const sewa = Date.parse(document.getElementById("tglSewa").value);
    const kembali = Date.parse(document.getElementById("tglKembali").value);
    const hari = (kembali - sewa) / 86400000 + 1;
    const tanggalBenar = hari >= 1;

    let unit = 0;
    let perHari = 0;
    kotakJumlah.forEach((input) => {
      const jumlah = Math.max(0, Number(input.value) || 0);
      unit += jumlah;
      perHari += jumlah * Number(input.dataset.harga);
    });

    document.getElementById("rincianTotal").textContent = tanggalBenar ? `${unit} unit × ${hari} hari` : "Periksa tanggal sewa";
    document.getElementById("totalKeranjang").textContent = rupiah(tanggalBenar ? perHari * hari : 0);
    document.getElementById("angkaKeranjang").textContent = unit;
  };

  // keepalive: tetap terkirim walaupun pelanggan langsung pindah halaman
  const simpan = () => fetch(formKeranjang.dataset.simpan, {
    method: "POST", body: new URLSearchParams(new FormData(formKeranjang)), keepalive: true,
  }).catch(() => {}); // kalau gagal, isiannya tetap dikirim saat tombol Checkout diklik

  // tombol - dan + di samping kotak jumlah
  formKeranjang.querySelectorAll("[data-ubah]").forEach((tombol) => {
    tombol.addEventListener("click", () => {
      const input = tombol.parentElement.querySelector(".kotak-jumlah");
      const baru = (Number(input.value) || 0) + Number(tombol.dataset.ubah);
      input.value = Math.min(Math.max(baru, 1), Math.max(Number(input.max), 1));
      hitungTotal();
      simpan();
    });
  });

  formKeranjang.addEventListener("input", hitungTotal);
  formKeranjang.addEventListener("change", simpan);
  hitungTotal();
}
