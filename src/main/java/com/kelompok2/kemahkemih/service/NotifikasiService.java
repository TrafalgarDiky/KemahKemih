package com.kelompok2.kemahkemih.service;

import com.kelompok2.kemahkemih.model.Akun;
import com.kelompok2.kemahkemih.model.Notifikasi;
import com.kelompok2.kemahkemih.model.Pengembalian;
import com.kelompok2.kemahkemih.model.Penyewaan;
import com.kelompok2.kemahkemih.repository.AkunRepository;
import com.kelompok2.kemahkemih.repository.NotifikasiRepository;
import com.kelompok2.kemahkemih.repository.PenyewaanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/*
 * Notifikasi untuk pemilik dan karyawan, ada dua macam:
 * Terbaru        : disimpan di tabel notifikasi saat kejadiannya terjadi
 * Perlu ditindak : barang lewat tenggat, dihitung langsung dari pesanan. hilang sendiri setelah dikembalikan
 */
@Service
public class NotifikasiService {

    private final NotifikasiRepository notifikasiRepository;
    private final PenyewaanRepository penyewaanRepository;
    private final AkunRepository akunRepository;

    public NotifikasiService(NotifikasiRepository notifikasiRepository,
                             PenyewaanRepository penyewaanRepository,
                             AkunRepository akunRepository) {
        this.notifikasiRepository = notifikasiRepository;
        this.penyewaanRepository = penyewaanRepository;
        this.akunRepository = akunRepository;
    }

    // ================= MENCATAT KEJADIAN =================
    // dipanggil service lain di dalam transaksinya: kalau pesanannya batal tersimpan, notifikasinya ikut batal

    public void pesananBaru(Penyewaan p) {
        catat("Pesanan", "Pesanan baru " + p.getIdPenyewaan() + " dari " + p.getPelanggan().getNamaPelanggan(),
                "/staff/penyewaan/" + p.getIdPenyewaan());
    }

    public void buktiBayar(Penyewaan p) {
        catat("Pembayaran", "Bukti bayar " + p.getIdPenyewaan() + " dari " + p.getPelanggan().getNamaPelanggan()
                + " perlu diperiksa", "/staff/penyewaan/" + p.getIdPenyewaan());
    }

    public void buktiDenda(Pengembalian k) {
        catat("Pembayaran", "Bukti denda " + k.getPenyewaan().getIdPenyewaan() + " dari "
                + k.getPenyewaan().getPelanggan().getNamaPelanggan() + " perlu diperiksa",
                "/staff/pengembalian/" + k.getIdPengembalian());
    }

    // sekali kirim = satu notifikasi, walaupun barang yang dikomplain lebih dari satu
    public void komplainBaru(Penyewaan p, int jumlah) {
        catat("Komplain", jumlah + " komplain baru di pesanan " + p.getIdPenyewaan()
                + " dari " + p.getPelanggan().getNamaPelanggan(), "/staff/komplain?cari=" + p.getIdPenyewaan());
    }

    public void pelangganBaru(String nama, String noKtp) {
        catat("Pelanggan", "Pelanggan baru mendaftar: " + nama, "/staff/pelanggan?cari=" + noKtp);
    }

    private void catat(String jenis, String pesan, String tautan) {
        Notifikasi n = new Notifikasi();
        n.setJenis(jenis);
        n.setPesan(pesan);
        n.setTautan(tautan);
        n.setWaktu(LocalDateTime.now());
        notifikasiRepository.save(n);
    }

    // ================= ISI LONCENG =================

    public record Terlambat(Penyewaan penyewaan, long hari) {}

    // dibaca = nomor notifikasi terakhir yang sudah dibaca akun ini, yang lebih besar berarti masih baru
    public record Ringkasan(List<Terlambat> terlambat, List<Notifikasi> terbaru, long belumDibaca, int dibaca) {

        // angka di lonceng
        public long jumlah() {
            return terlambat.size() + belumDibaca;
        }

        public boolean masihBaru(Notifikasi n) {
            return n.getIdNotifikasi() > dibaca;
        }
    }

    public Ringkasan ringkasan(String username) {
        Optional<Akun> akun = akunRepository.findByUsername(username);
        int dibaca = akun.map(Akun::getIdNotifDibaca).orElse(0);
        int dihapus = akun.map(Akun::getIdNotifDihapus).orElse(0);
        return new Ringkasan(lewatTenggat(),
                notifikasiRepository.findTop20ByIdNotifikasiGreaterThanOrderByIdNotifikasiDesc(dihapus),
                notifikasiRepository.countByIdNotifikasiGreaterThan(dibaca), dibaca);
    }

    // masih disewa padahal tanggal kembalinya sudah lewat, yang paling telat di atas
    private List<Terlambat> lewatTenggat() {
        LocalDate hariIni = LocalDate.now();
        return penyewaanRepository.findByStatus("Disewa").stream()
                .filter(p -> p.getTglRencanaKembali().isBefore(hariIni))
                .map(p -> new Terlambat(p, ChronoUnit.DAYS.between(p.getTglRencanaKembali(), hariIni)))
                .sorted(Comparator.comparingLong(Terlambat::hari).reversed())
                .toList();
    }

    // idTerakhir = notifikasi teratas yang sedang dilihat, jadi yang baru masuk sesudahnya tetap belum dibaca
    @Transactional
    public void tandaiDibaca(String username, Integer idTerakhir) {
        if (!notifikasiRepository.existsById(idTerakhir)) return;
        akunRepository.findByUsername(username).ifPresent(akun -> {
            int sebelumnya = akun.getIdNotifDibaca() == null ? 0 : akun.getIdNotifDibaca();
            akun.setIdNotifDibaca(Math.max(sebelumnya, idTerakhir)); // tab lama tidak memundurkan nomornya
        });
    }

    // "Hapus semua": hanya hilang dari akun ini, barisnya tetap ada di tabel untuk staff lain
    @Transactional
    public void hapusSemua(String username, Integer idTerakhir) {
        if (!notifikasiRepository.existsById(idTerakhir)) return;
        tandaiDibaca(username, idTerakhir); // yang dihapus tidak dihitung lagi di angka lonceng
        akunRepository.findByUsername(username).ifPresent(akun -> {
            int sebelumnya = akun.getIdNotifDihapus() == null ? 0 : akun.getIdNotifDihapus();
            akun.setIdNotifDihapus(Math.max(sebelumnya, idTerakhir));
        });
    }
}
