// ================= PARALLAX (GSAP + ScrollTrigger) =================
// (dibungkus if: kalau GSAP gagal dimuat, pop-up & navbar tetap berfungsi)
if (window.gsap && window.ScrollTrigger) {
  gsap.registerPlugin(ScrollTrigger);

  // gambar latar tiap section bergeser lebih lambat dari scroll
  gsap.utils.toArray(".parallax").forEach((section, i) => {
    const bg = section.querySelector(".bg");

    gsap.fromTo(
      bg,
      { yPercent: i ? -12 : 0 },            // section pertama mulai dari posisi normal
      {
        yPercent: 12,
        ease: "none",
        scrollTrigger: {
          trigger: section,
          start: () => (i ? "top bottom" : "top top"),
          end: "bottom top",
          scrub: true,                      // ikut gerakan scroll, halus
          invalidateOnRefresh: true,
        },
      }
    );
  });

  // teks hero muncul pelan saat halaman dibuka
  gsap.from("#beranda .hero-content > *", {
    y: 30, opacity: 0, duration: 1, stagger: 0.12, ease: "power2.out",
  });

  // judul section berikutnya muncul saat di-scroll
  gsap.utils.toArray("#katalog .hero-content, #gabung .hero-content").forEach((el) => {
    gsap.from(el, {
      y: 40, opacity: 0, duration: 1, ease: "power2.out",
      scrollTrigger: { trigger: el, start: "top 80%" },
    });
  });

  // kartu-kartu muncul berurutan
  gsap.utils.toArray(".glass-grid").forEach((grid) => {
    gsap.from(grid.children, {
      y: 30, opacity: 0, duration: 0.7, stagger: 0.08, ease: "power2.out",
      scrollTrigger: { trigger: grid, start: "top 88%" },
    });
  });
}

// ================= NAVBAR: jadi gelap saat di-scroll =================
const nav = document.querySelector(".nav");
const cekScroll = () => nav.classList.toggle("solid", window.scrollY > 40);
window.addEventListener("scroll", cekScroll);
cekScroll();

// ================= POP-UP MASUK / DAFTAR =================
const modal = document.getElementById("modalAkun");
const authBox = document.getElementById("authBox");

function gantiMode(mode) {
  authBox.classList.toggle("mode-daftar", mode === "daftar");
}

function bukaModal(mode) {
  gantiMode(mode);
  modal.classList.add("buka");
  modal.setAttribute("aria-hidden", "false");
  document.body.style.overflow = "hidden";   // halaman belakang tidak ikut ter-scroll
}

function tutupModal() {
  modal.classList.remove("buka");
  modal.setAttribute("aria-hidden", "true");
  document.body.style.overflow = "";
}

// tombol yang membuka pop-up: data-buka="masuk" / data-buka="daftar"
document.querySelectorAll("[data-buka]").forEach((btn) =>
  btn.addEventListener("click", () => bukaModal(btn.dataset.buka))
);

// tombol pindah di dalam pop-up: data-mode="masuk" / data-mode="daftar"
document.querySelectorAll("[data-mode]").forEach((btn) =>
  btn.addEventListener("click", (e) => {
    e.preventDefault();
    gantiMode(btn.dataset.mode);
  })
);

// tutup: tombol X, klik area gelap di luar kotak, atau tombol Esc
document.querySelector("[data-tutup]").addEventListener("click", tutupModal);
modal.addEventListener("click", (e) => { if (e.target === modal) tutupModal(); });
document.addEventListener("keydown", (e) => { if (e.key === "Escape") tutupModal(); });

// pop-up sudah dibuka dari server (login gagal, belum login, isian daftar salah, dst.)
if (modal.classList.contains("buka")) {
  bukaModal(authBox.classList.contains("mode-daftar") ? "daftar" : "masuk");
}

// hapus ?gagal, ?keluar, dst. dari alamat supaya pesannya tidak muncul lagi saat di-refresh
if (location.pathname === "/" && location.search) {
  history.replaceState(null, "", "/" + location.hash);
}
