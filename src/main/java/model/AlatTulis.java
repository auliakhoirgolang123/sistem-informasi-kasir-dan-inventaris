package model;

// Kelas turunan Produk untuk kategori alat tulis yang mendukung fitur diskon
public class AlatTulis extends Produk implements DapatDidiskon {
    // Atribut khusus yang hanya dimiliki oleh produk alat tulis
    private String merek;

    // Constructor untuk meneruskan data dasar ke kelas induk (super) dan mengisi merek
    public AlatTulis(String kodeProduk, String nama, double hargaDasar, int stok, String merek) {
        super(kodeProduk, nama, hargaDasar, stok);
        this.merek = merek;
    }

    // Mengambil informasi merek alat tulis
    public String getMerek() {
        return merek;
    }
    
    // Menghitung harga jual akhir dengan margin keuntungan 10% dari harga dasar
    @Override
    public double hitungHargaJual() {
        return getHargaDasar() + (getHargaDasar() * 0.10);
    }

    // Menghitung nominal potongan diskon berdasarkan persentase dari harga jual
    @Override
    public double hitungDiskon(double persenDiskon) {       
        return hitungHargaJual() * (persenDiskon / 100);
    }
    
    // Mengembalikan label kategori produk
    @Override
    public String getJenisProduk() { return "ALAT_TULIS"; }

    // Mengembalikan informasi spesifik produk berupa merek
    @Override
    public String getInfoTambahan() { return merek; }
}