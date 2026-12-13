// Klik kartu barang: detailnya muncul sebagai pop up, tanpa pindah halaman
const popupBarang = document.getElementById("popupBarang");
const isiPopup = document.getElementById("isiPopup");
let sedangMemuat = false;

async function bukaPopup(alamat) {
  if (sedangMemuat) return; // klik dua kali cukup memuat sekali
  sedangMemuat = true;
  try {
    // ambil halaman detail, lalu pakai bagian detail barangnya saja
    const jawaban = await fetch(alamat);
    const halaman = new DOMParser().parseFromString(await jawaban.text(), "text/html");
    const detail = halaman.querySelector(".detail-barang");
    if (!detail) throw new Error("Detail barang tidak ada");
    isiPopup.replaceChildren(detail);
    popupBarang.showModal();
    isiPopup.scrollTop = 0;
  } catch {
    location.href = alamat; // gagal memuat pop up: buka halaman detail seperti biasa
  } finally {
    sedangMemuat = false;
  }
}

document.querySelectorAll(".barang-tautan").forEach((tautan) => {
  tautan.addEventListener("click", (e) => {
    if (e.ctrlKey || e.metaKey || e.shiftKey) return; // Ctrl + klik tetap membuka tab baru
    e.preventDefault();
    bukaPopup(tautan.href);
  });
});

// ditutup lewat tombol X, klik di luar kotak, atau tombol Esc (bawaan <dialog>)
document.getElementById("tutupPopup").addEventListener("click", () => popupBarang.close());
popupBarang.addEventListener("click", (e) => {
  if (e.target === popupBarang) popupBarang.close();
});
