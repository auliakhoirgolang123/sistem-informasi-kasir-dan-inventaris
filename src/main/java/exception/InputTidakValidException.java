// [Bantuan AI]: Kelas turunan exception untuk validasi angka/input tidak valid
// [Tujuan]: Mencegah nilai negatif atau kosong masuk ke perhitungan kasir
package exception;

public class InputTidakValidException extends KasirException {
    public InputTidakValidException(String keterangan) {
        super("Masukan tidak valid: " + keterangan + ". Silakan periksa kembali angka atau teks yang dimasukkan.");
    }
}

