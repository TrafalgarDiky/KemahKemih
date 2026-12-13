package com.kelompok2.kemahkemih.service;

import com.kelompok2.kemahkemih.dto.IsiKeranjang;
import com.kelompok2.kemahkemih.dto.PesanForm;
import com.kelompok2.kemahkemih.model.Barang;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class KeranjangService {

    private final Keranjang keranjang;
    private final BarangService barangService;

    public KeranjangService(Keranjang keranjang, BarangService barangService) {
        this.keranjang = keranjang;
        this.barangService = barangService;
    }

    // barang diambil ulang dari database, jadi harga dan stok yang tampil selalu yang terbaru
    public List<IsiKeranjang> isi() {
        List<IsiKeranjang> hasil = new ArrayList<>();
        for (Map.Entry<String, Integer> e : keranjang.getIsi().entrySet()) {
            Optional<Barang> barang = barangService.ambil(e.getKey());
            if (barang.isPresent()) {
                hasil.add(new IsiKeranjang(barang.get(), e.getValue()));
            } else {
                keranjang.hapus(e.getKey()); // barangnya sudah dihapus staff
            }
        }
        return hasil;
    }

    // hasilnya nama barang, untuk pesan sukses
    public String tambah(String idBarang, int jumlah) {
        Barang barang = barangService.ambil(idBarang)
                .orElseThrow(() -> new PesananException("Barang tidak ditemukan"));
        if (barang.getStok() <= 0) throw new PesananException(barang.getNamaBarang() + " sedang habis");
        if (jumlah < 1) throw new PesananException("Jumlah minimal 1");

        int sudahAda = keranjang.jumlah(barang.getIdBarang());
        if ((long) sudahAda + jumlah > barang.getStok()) {
            throw new PesananException("Stok " + barang.getNamaBarang() + " hanya " + barang.getStok()
                    + (sudahAda > 0 ? ", di keranjangmu sudah ada " + sudahAda : ""));
        }
        keranjang.atur(barang.getIdBarang(), sudahAda + jumlah);
        return barang.getNamaBarang();
    }

    // menyimpan jumlah dan tanggal yang sudah benar. barang yang tidak ada di keranjang diabaikan
    public void simpan(PesanForm form) {
        for (String id : keranjang.getIsi().keySet()) {
            Integer jumlah = form.getJumlah().get(id);
            if (jumlah != null && jumlah >= 1 && jumlah <= 9999) keranjang.atur(id, jumlah);
        }
        if (form.getTglSewa() != null && form.getTglKembali() != null) {
            keranjang.aturTanggal(form.getTglSewa(), form.getTglKembali());
        }
    }

    // form yang sudah terisi barang dan tanggal dari keranjang
    public PesanForm buatForm() {
        PesanForm form = new PesanForm();
        form.setJumlah(keranjang.getIsi());
        form.setTglSewa(keranjang.getTglSewa());
        form.setTglKembali(keranjang.getTglKembali());
        return form;
    }
}
