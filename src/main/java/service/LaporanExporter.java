// [Bantuan AI]: Pembuatan kelas LaporanExporter untuk mengekspor rekap transaksi ke file CSV
// [Tujuan]: Memenuhi syarat ekspor laporan ke berkas (File I/O) pada Syarat Teknis 5
package service;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class LaporanExporter {

    /**
    * Mengekspor daftar rekap transaksi hasil query basis data ke berkas berformat CSV.
    *
    * @param dataRekap daftar baris transaksi berbentuk array String
    * @param namaFile  path atau nama berkas tujuan (misalnya {@code laporan_transaksi.csv})
    * @throws IOException jika terjadi kegagalan penulisan berkas ke disk
    */
    public static void eksporRekapKeCSV(List<String[]> dataRekap, String namaFile) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(namaFile))) {
            // Tulis baris judul kolom (Header CSV)
            writer.write("No Faktur,Tanggal,Nama Pelanggan,Status Member,Total Belanja");
            writer.newLine();

            // Tulis setiap baris data transaksi
            for (String[] baris : dataRekap) {
                writer.write(String.join(",", baris));
                writer.newLine();
            }
        }
    }
}