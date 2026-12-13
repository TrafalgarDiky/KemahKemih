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

// ================= KONFIRMASI HAPUS =================
// berlaku untuk semua <form data-konfirmasi="pertanyaan">
document.querySelectorAll("form[data-konfirmasi]").forEach((form) => {
  form.addEventListener("submit", (e) => {
    if (!confirm(form.dataset.konfirmasi)) e.preventDefault();
  });
});

// ================= TAMPILKAN PASSWORD =================
document.querySelectorAll("[data-lihat-password]").forEach((centang) => {
  const input = document.getElementById(centang.dataset.lihatPassword);
  centang.addEventListener("change", () => {
    input.type = centang.checked ? "text" : "password";
  });
});

// ================= CETAK LAPORAN =================
document.querySelectorAll("[data-cetak]").forEach((tombol) => {
  tombol.addEventListener("click", () => window.print());
});

// ================= PRATINJAU FOTO SEBELUM DI-UPLOAD =================
document.querySelectorAll("input[data-pratinjau]").forEach((input) => {
  const kotak = document.getElementById(input.dataset.pratinjau);
  const isiAwal = kotak.innerHTML;
  const salah = document.getElementById("salahFoto");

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
