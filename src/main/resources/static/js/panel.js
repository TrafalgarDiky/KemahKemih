const sidebar = document.getElementById("sidebar");
const layarKecil = window.matchMedia("(max-width: 900px)");

// pilihan ciut disimpan di browser supaya tetap sama saat pindah halaman
function aturCiut(ciut) {
  sidebar.classList.toggle("ciut", ciut);
  localStorage.setItem("sidebarCiut", ciut ? "ya" : "tidak");
}

if (sidebar) {
  // ================= TOMBOL CIUTKAN / BUKA MENU =================
  sidebar.classList.toggle("ciut", localStorage.getItem("sidebarCiut") === "ya");

  document.getElementById("tombolSidebar").addEventListener("click", () => {
    if (layarKecil.matches) {
      sidebar.classList.toggle("buka-hp");           // HP: tampil / sembunyi
    } else {
      aturCiut(!sidebar.classList.contains("ciut")); // desktop: lebar / ikon saja
    }
  });

  // ================= SUBMENU (satu grup terbuka dalam satu waktu) =================
  const grupMenu = sidebar.querySelectorAll(".has-sub");

  grupMenu.forEach((li) => {
    const tombol = li.querySelector("button");

    tombol.addEventListener("click", () => {
      // kalau sidebar sedang ciut, lebarkan dulu supaya submenunya terlihat
      const sedangCiut = sidebar.classList.contains("ciut") && !layarKecil.matches;
      if (sedangCiut) aturCiut(false);

      const buka = sedangCiut || !li.classList.contains("open");
      grupMenu.forEach((x) => {
        x.classList.remove("open");
        x.querySelector("button").setAttribute("aria-expanded", "false");
      });
      if (buka) {
        li.classList.add("open");
        tombol.setAttribute("aria-expanded", "true");
      }
    });
  });
}

// ================= LONCENG DAN INFO AKUN DI KANAN ATAS =================
// buka-tutupnya bawaan <details>; di sini hanya menutup saat klik di luar atau tombol Esc
document.querySelectorAll(".topbar details").forEach((menu) => {
  document.addEventListener("click", (e) => {
    // composedPath tetap benar walaupun isi loncengnya baru saja diganti notifikasi.js
    if (!e.composedPath().includes(menu)) menu.open = false;
  });
  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape") menu.open = false;
  });
});

// ================= KONFIRMASI HAPUS =================
// berlaku untuk semua <form data-konfirmasi="pertanyaan">
document.querySelectorAll("form[data-konfirmasi]").forEach((form) => {
  form.addEventListener("submit", (e) => {
    if (!confirm(form.dataset.konfirmasi)) e.preventDefault();
  });
});
// <button data-konfirmasi="pertanyaan"> untuk form yang tombolnya lebih dari satu
document.querySelectorAll("button[data-konfirmasi]").forEach((tombol) => {
  tombol.addEventListener("click", (e) => {
    if (!confirm(tombol.dataset.konfirmasi)) e.preventDefault();
  });
});

// ================= PILIHAN YANG LANGSUNG DISIMPAN =================
// <select data-kirim-otomatis>: formnya terkirim begitu pilihannya diganti
document.querySelectorAll("select[data-kirim-otomatis]").forEach((pilihan) => {
  pilihan.addEventListener("change", () => pilihan.form.requestSubmit());
});

// ================= TAMPILKAN PASSWORD =================
document.querySelectorAll("[data-lihat-password]").forEach((centang) => {
  const input = document.getElementById(centang.dataset.lihatPassword);
  centang.addEventListener("change", () => {
    input.type = centang.checked ? "text" : "password";
  });
});

// ================= TITIK OTOMATIS PADA ISIAN RUPIAH =================
// berlaku untuk semua <input data-rupiah>: diketik 3000, terlihat 3.000
const hanyaAngka = (teks) => String(teks).replace(/\D/g, "");
const beriTitik = (teks) => hanyaAngka(teks).replace(/^0+(?=\d)/, "").replace(/\B(?=(\d{3})+$)/g, ".");

document.querySelectorAll("input[data-rupiah]").forEach((input) => {
  input.value = beriTitik(input.value);

  input.addEventListener("input", () => {
    // kursor dijaga di angka yang sama walaupun titiknya bertambah atau berkurang
    const angkaDiKanan = hanyaAngka(input.value.slice(input.selectionStart)).length;
    input.value = beriTitik(input.value);
    let posisi = input.value.length;
    while (posisi > 0 && hanyaAngka(input.value.slice(posisi)).length < angkaDiKanan) posisi--;
    input.setSelectionRange(posisi, posisi);
  });

  // titiknya hanya untuk dilihat, yang dikirim ke server tetap angka biasa: 3000
  input.form.addEventListener("formdata", (e) => e.formData.set(input.name, hanyaAngka(input.value)));
});

// ================= HITUNG ONGKIR DARI JARAK =================
const jarak = document.getElementById("jarak");
if (jarak) {
  jarak.addEventListener("input", () => {
    // yang dibayar hanya kelebihan dari jarak gratis
    const kmBayar = Math.max(0, (Number(jarak.value) || 0) - Number(jarak.dataset.gratis));
    document.getElementById("ongkir").value = beriTitik(Math.round(kmBayar * Number(jarak.dataset.tarif)));
  });
}

// ================= CETAK LAPORAN =================
document.querySelectorAll("[data-cetak]").forEach((tombol) => {
  tombol.addEventListener("click", () => window.print());
});

// ================= PRATINJAU FOTO SEBELUM DI-UPLOAD =================
document.querySelectorAll("input[data-pratinjau]").forEach((input) => {
  const kotak = document.getElementById(input.dataset.pratinjau);
  const isiAwal = kotak.innerHTML;
  // data-salah dipakai kalau satu halaman punya beberapa foto
  const salah = document.getElementById(input.dataset.salah || "salahFoto");

  input.addEventListener("change", () => {
    const file = input.files[0];
    salah.textContent = "";
    kotak.innerHTML = isiAwal;
    if (!file) return;

    // dicek juga di server (FotoService), di sini supaya pengguna langsung tahu
    if (file.size > 2 * 1024 * 1024) {
      salah.textContent = "Ukuran foto maksimal 2 MB";
      input.value = "";
      return;
    }
    const img = document.createElement("img");
    img.alt = "Pratinjau foto";
    img.src = URL.createObjectURL(file);
    kotak.replaceChildren(img);
  });
});
