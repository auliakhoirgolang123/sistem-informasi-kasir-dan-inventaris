// [Bantuan AI]: Kerangka kelas DetailTransaksi dengan perhitungan subtotal polimorfis
// [Tujuan]: Menerapkan polimorfisme tanpa instanceof dan relasi komposisi dengan Transaksi
package model;

public class DetailTransaksi {
    private Produk produk;
    private int jumlah;

    public DetailTransaksi(Produk produk, int jumlah) {
        this.produk = produk;
        this.jumlah = jumlah;
    }

    public Produk getProduk() { return produk; }
    public int getJumlah() { return jumlah; }

    // COBA KAMU ISI BARIS INI:
    // Rumus subtotal = harga jual satuan produk dikali jumlah yang dibeli
    public double hitungSubtotal() {        
        return produk.hitungHargaJual() * jumlah;
    }
}