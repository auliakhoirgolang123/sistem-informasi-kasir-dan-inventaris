// [Bantuan AI]: Kelas induk custom exception KasirException
// [Tujuan]: Menjadi superclass bagi seluruh kesalahan bisnis pada sistem kasir dan inventaris
package exception;

public class KasirException extends Exception {
    public KasirException(String pesan) {
        super(pesan);
    }
}