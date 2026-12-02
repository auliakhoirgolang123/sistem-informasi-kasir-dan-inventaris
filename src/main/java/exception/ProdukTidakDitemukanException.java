// [Bantuan AI]: Kelas turunan exception saat pencarian kode produk gagal
// [Tujuan]: Menangani pencarian item di Map inventaris tanpa membuat aplikasi crash
package exception;

public class ProdukTidakDitemukanException extends KasirException {
    public ProdukTidakDitemukanException(String kodeProduk) {
        super("Barang dengan kode '" + kodeProduk + "' tidak ditemukan dalam daftar inventaris.");
    }
}