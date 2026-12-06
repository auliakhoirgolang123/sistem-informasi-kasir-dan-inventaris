// [Bantuan AI]: Kerangka abstract class Produk beserta atribut dasar dan method abstract hitungHargaJual
// [Tujuan]: Menjadi kelas induk untuk menerapkan pewarisan dan polimorfisme tanpa instanceof
package model;

public abstract class Produk {
    private String kodeProduk;
    private String nama;
    private double hargaDasar;
    private int stok;

    public Produk(String kodeProduk, String nama, double hargaDasar, int stok) {
        this.kodeProduk = kodeProduk;
        this.nama = nama;
        this.hargaDasar = hargaDasar;
        this.stok = stok;
    }

    // Method abstract: wajib diisi rumusnya oleh masing-masing kelas turunan
    public abstract double hitungHargaJual();
    
    public abstract String getJenisProduk();
    public abstract String getInfoTambahan();

    // Getter untuk mengambil nilai atribut
    public String getKodeProduk() { return kodeProduk; }
    public String getNama() { return nama; }
    public double getHargaDasar() { return hargaDasar; }
    public int getStok() { return stok; }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public void kurangiStok(int jumlah) {
        this.stok = this.stok - jumlah;
    }
}