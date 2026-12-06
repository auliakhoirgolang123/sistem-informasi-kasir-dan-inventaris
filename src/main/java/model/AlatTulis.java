// [Bantuan AI]: Kerangka kelas turunan AlatTulis yang mewarisi Produk dan mengimplementasikan DapatDidiskon
// [Tujuan]: Memenuhi syarat minimal dua kelas turunan abstract class dan dua implementasi interface
package model;

public class AlatTulis extends Produk implements DapatDidiskon {
    private String merek;

    public AlatTulis(String kodeProduk, String nama, double hargaDasar, int stok, String merek) {
        super(kodeProduk, nama, hargaDasar, stok);
        this.merek = merek;
    }

    public String getMerek() {
        return merek;
    }
    
    @Override
    public double hitungHargaJual() {
        return getHargaDasar() + (getHargaDasar() * 0.10);
    }

    // COBA KAMU ISI BARIS INI (sama seperti di BukuCetak):
    @Override
    public double hitungDiskon(double persenDiskon) {       
        return hitungHargaJual() * (persenDiskon / 100);
    }
    
    @Override
    public String getJenisProduk() { return "ALAT_TULIS"; }

    @Override
    public String getInfoTambahan() { return merek; }
}