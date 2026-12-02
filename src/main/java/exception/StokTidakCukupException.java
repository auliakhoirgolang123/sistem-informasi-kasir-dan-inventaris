// [Bantuan AI]: Kelas turunan exception untuk validasi ketersediaan stok barang
// [Tujuan]: Memberikan pesan kesalahan yang jelas kepada pengguna saat stok kurang
package exception;

public class StokTidakCukupException extends KasirException {
    public StokTidakCukupException(String namaProduk, int sisaStok) {
        super("Maaf, stok '" + namaProduk + "' tidak mencukupi. Sisa stok saat ini hanya " + sisaStok + " unit.");
    }
}