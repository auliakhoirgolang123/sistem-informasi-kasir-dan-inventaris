// [Bantuan AI]: Pembuatan kelas LaporanExporter untuk mengekspor rekap transaksi ke file CSV
// [Tujuan]: Memenuhi syarat ekspor laporan ke berkas (File I/O) pada Syarat Teknis 5
package service;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class LaporanExporter {

    public static void eksporRekapKeCSV(List<String[]> dataRekap, String namaFile) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(namaFile))) {
            // Tulis baris judul kolom (Header CSV)
            writer.write("No Faktur,Tanggal,Nama Pelanggan,Total Belanja");
            writer.newLine();

            // Tulis setiap baris data transaksi
            for (String[] baris : dataRekap) {
                writer.write(String.join(",", baris));
                writer.newLine();
            }
        }
    }
}