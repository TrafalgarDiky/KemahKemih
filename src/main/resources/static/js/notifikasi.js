// Lonceng notifikasi staff: angka dan isinya diperbarui tanpa memuat ulang halaman
const menuNotif = document.getElementById("menuNotif");
const jumlahNotif = document.getElementById("jumlahNotif");

function tampilkanJumlah() {
  const jumlah = Number(document.getElementById("isiNotif").dataset.jumlah);
  jumlahNotif.textContent = jumlah > 99 ? "99+" : jumlah;
  jumlahNotif.hidden = jumlah === 0;
  menuNotif.querySelector("summary").setAttribute("aria-label", `Notifikasi, ${jumlah} perlu dilihat`);
}

// server mengirim potongan HTML (fragments/notifikasi.html), lalu isi yang lama diganti
async function muatNotif(alamat, pengaturan) {
  try {
    const jawaban = await fetch(alamat, pengaturan);
    const halaman = new DOMParser().parseFromString(await jawaban.text(), "text/html");
    const isiBaru = halaman.getElementById("isiNotif");
    if (!jawaban.ok || !isiBaru) return; // misalnya sesi login sudah habis
    document.getElementById("isiNotif").replaceWith(isiBaru);
    tampilkanJumlah();
  } catch {
    // koneksi terputus: isi lama dibiarkan, dicoba lagi 30 detik kemudian
  }
}

// tidak diperbarui saat loncengnya sedang dibuka (supaya isinya tidak bergeser) atau tabnya tidak dilihat
function perbaruiNotif() {
  if (!menuNotif.open && !document.hidden) muatNotif("/staff/notifikasi");
}

menuNotif.addEventListener("submit", (e) => {
  e.preventDefault();
  muatNotif(e.target.action, { method: "POST", body: new URLSearchParams(new FormData(e.target)) });
});

tampilkanJumlah();
setInterval(perbaruiNotif, 30000);
document.addEventListener("visibilitychange", perbaruiNotif);
