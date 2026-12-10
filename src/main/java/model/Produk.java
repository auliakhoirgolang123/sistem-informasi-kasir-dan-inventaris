package model;

// Kelas induk abstrak sebagai cetak biru dasar untuk semua jenis produk
public abstract class Produk {
    // Atribut dasar produk yang dikunci (private) demi keamanan data
    private String kodeProduk;
    private String nama;
    private double hargaDasar;
    private int stok;

    // Constructor untuk mengisi data awal saat objek produk dibuat
    public Produk(String kodeProduk, String nama, double hargaDasar, int stok) {
        this.kodeProduk = kodeProduk;
        this.nama = nama;
        this.hargaDasar = hargaDasar;
        this.stok = stok;
    }

    // Method abstract yang wajib diisi rumusnya oleh masing-masing kelas turunan
    public abstract double hitungHargaJual();
    public abstract String getJenisProduk();
    public abstract String getInfoTambahan();

    // Getter untuk membaca nilai atribut dari luar kelas
    public String getKodeProduk() { return kodeProduk; }
    public String getNama() { return nama; }
    public double getHargaDasar() { return hargaDasar; }
    public int getStok() { return stok; }

    // Memperbarui jumlah stok produk secara langsung
    public void setStok(int stok) {
        this.stok = stok;
    }

    // Mengurangi jumlah stok saat terjadi transaksi
    public void kurangiStok(int jumlah) {
        this.stok -= jumlah;
    }
}