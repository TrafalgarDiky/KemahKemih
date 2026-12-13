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
