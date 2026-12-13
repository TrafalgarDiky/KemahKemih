// Upload foto profil: form langsung dikirim begitu foto dipilih
const fotoProfil = document.getElementById("fotoProfil");

fotoProfil.addEventListener("change", () => {
  const file = fotoProfil.files[0];
  if (!file) return;

  // dicek juga di server (FotoService), di sini supaya pengguna langsung tahu
  if (file.size > 2 * 1024 * 1024) {
    alert("Ukuran foto maksimal 2 MB");
    fotoProfil.value = "";
    return;
  }
  fotoProfil.form.submit();
});
