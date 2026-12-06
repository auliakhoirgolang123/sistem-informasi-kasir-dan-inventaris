// [Bantuan AI]: Pembuatan kelas TestCheckpoint2 untuk menguji CRUD DAO, transaksi database, dan ekspor CSV
// [Tujuan]: Memverifikasi bahwa seluruh lapisan data (MySQL + File I/O) berjalan tanpa error sebelum pemeriksaan Checkpoint 2
import dao.PelangganDAO;
import dao.ProdukDAO;
import dao.TransaksiDAO;
import model.BukuCetak;
import model.DetailTransaksi;
import model.Pelanggan;
import model.Produk;
import model.Transaksi;
import service.LaporanExporter;

import java.util.List;

public class TestCheckpoint2 {
    public static void main(String[] args) {
        ProdukDAO produkDAO = new ProdukDAO();
        PelangganDAO pelangganDAO = new PelangganDAO();
        TransaksiDAO transaksiDAO = new TransaksiDAO();

        try {
            System.out.println("=== 1. BACA SEMUA PRODUK DARI MYSQL ===");
            for (Produk p : produkDAO.ambilSemua()) {
                System.out.printf("[%s] %s | Stok: %d | Harga Jual: Rp%.0f\n",
                        p.getKodeProduk(), p.getNama(), p.getStok(), p.hitungHargaJual());
            }

            System.out.println("\n=== 2. UJI CRUD (TAMBAH & HAPUS PRODUK SEMENTARA) ===");
            BukuCetak bukuBaru = new BukuCetak("BK99", "Clean Code", 120000, 5, "Robert C. Martin");
            produkDAO.tambah(bukuBaru);
            System.out.println("Berhasil INSERT BK99 ke MySQL.");
            
            produkDAO.hapus("BK99");
            System.out.println("Berhasil DELETE BK99 dari MySQL.");

            System.out.println("\n=== 3. UJI TRANSAKSI & PENGURANGAN STOK OTOMATIS ===");
            Pelanggan pl = pelangganDAO.cariById("PL01");
            Produk bk01 = produkDAO.cariByKode("BK01");
            System.out.println("Stok BK01 SEBELUM transaksi: " + bk01.getStok());

            // Buat nomor faktur unik memakai waktu saat ini agar tidak bentrok Primary Key saat dijalankan ulang
            String noFaktur = "INV-" + System.currentTimeMillis();
            Transaksi trx = new Transaksi(noFaktur, pl);
            trx.tambahItem(new DetailTransaksi(bk01, 2)); // Beli 2 buku BK01

            transaksiDAO.simpanTransaksi(trx);
            System.out.println("Transaksi " + noFaktur + " berhasil disimpan!");

            Produk bk01Setelah = produkDAO.cariByKode("BK01");
            System.out.println("Stok BK01 SESUDAH transaksi: " + bk01Setelah.getStok());

            System.out.println("\n=== 4. EKSPOR REKAP TRANSAKSI KE CSV ===");
            List<String[]> rekap = transaksiDAO.ambilRekapTransaksi();
            LaporanExporter.eksporRekapKeCSV(rekap, "laporan_transaksi.csv");
            System.out.println("Berhasil ekspor " + rekap.size() + " transaksi ke file 'laporan_transaksi.csv'!");

        } catch (Exception e) {
            System.out.println("Terjadi kesalahan: " + e.getMessage());
            e.printStackTrace();
        }
    }
}