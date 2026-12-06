// [Bantuan AI]: Kerangka kelas turunan BukuCetak yang mewarisi Produk dan mengimplementasikan DapatDidiskon
// [Tujuan]: Menerapkan inheritance, interface, dan override method untuk polimorfisme
package model;

public class BukuCetak extends Produk implements DapatDidiskon {
    private String penulis;

    public BukuCetak(String kodeProduk, String nama, double hargaDasar, int stok, String penulis) {
        // 'super' mengirim 4 data umum ke constructor kelas induk (Produk)
        super(kodeProduk, nama, hargaDasar, stok);
        this.penulis = penulis;
    }

    public String getPenulis() {
        return penulis;
    }

    // Mengisi rumus wajib dari abstract class Produk
    // Misalnya: Harga jual buku = harga dasar + pajak/keuntungan 5%
    @Override
    public double hitungHargaJual() {
        return getHargaDasar() + (getHargaDasar() * 0.05);
    }

    // COBA KAMU ISI BAGIAN INI (wajib ada karena 'implements DapatDidiskon'):
    // Rumus diskon: hitungHargaJual() dikali (persenDiskon / 100)
    @Override
    public double hitungDiskon(double persenDiskon) {        
        return hitungHargaJual() * (persenDiskon / 100);      
    }
    
    @Override
    public String getJenisProduk() { return "BUKU"; }

    @Override
    public String getInfoTambahan() { return penulis; }
}