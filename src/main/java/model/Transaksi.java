// [Bantuan AI]: Kerangka kelas Transaksi dengan relasi asosiasi ke Pelanggan dan komposisi List<DetailTransaksi>
// [Tujuan]: Memenuhi syarat 5 kelas domain dan pemrosesan koleksi objek bertipe induk secara polimorfis
package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Transaksi {
    private String noFaktur;
    private LocalDate tanggal;
    private Pelanggan pelanggan;
    private List<DetailTransaksi> daftarItem;

    public Transaksi(String noFaktur, Pelanggan pelanggan) {
        this.noFaktur = noFaktur;
        this.tanggal = LocalDate.now(); // Otomatis mengambil tanggal hari ini
        this.pelanggan = pelanggan;
        this.daftarItem = new ArrayList<>(); // Menyiapkan keranjang belanja kosong
    }

    /**
    * Menambahkan satu baris rincian belanja ke dalam daftar item transaksi.
    *
    * @param item objek {@link DetailTransaksi} yang berisi produk dan kuantitas pembelian
    */
    // Menambahkan 1 baris barang ke keranjang transaksi
    public void tambahItem(DetailTransaksi item) {
        this.daftarItem.add(item);
    }
    

    /**
    * Menghitung total nominal belanja seluruh item dalam faktur ini secara polimorfik.
    *
    * @return total harga jual seluruh item dalam satuan Rupiah
    */
    // Menghitung total seluruh belanjaan dalam satu struk
    public double hitungTotalBelanja() {
        double total = 0;
        for (DetailTransaksi item : daftarItem) {
            total += item.hitungSubtotal();
        }
        return total;
    }

    public String getNoFaktur() { return noFaktur; }
    public LocalDate getTanggal() { return tanggal; }
    public Pelanggan getPelanggan() { return pelanggan; }
    public List<DetailTransaksi> getDaftarItem() { return daftarItem; }
}