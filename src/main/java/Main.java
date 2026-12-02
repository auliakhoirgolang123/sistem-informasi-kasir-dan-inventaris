// [Bantuan AI]: Pembuatan kelas Main untuk simulasi pengujian Checkpoint 1
// [Tujuan]: Mendemonstrasikan polimorfisme tanpa instanceof, sorting/filtering, dan penanganan eksepsi tanpa crash
import exception.KasirException;
import model.AlatTulis;
import model.BukuCetak;
import model.Pelanggan;
import model.Produk;
import model.Transaksi;
import service.InventarisService;

public class Main {
    public static void main(String[] args) {
        InventarisService service = new InventarisService();

        System.out.println("=== 1. MENGISI DATA INVENTARIS ===");
        try {
            service.tambahProduk(new BukuCetak("BK01", "Pemrograman Java Dasar", 80000, 10, "Budi Raharjo"));
            service.tambahProduk(new BukuCetak("BK02", "Struktur Data & Algoritma", 95000, 3, "Rinaldi Munir"));
            service.tambahProduk(new AlatTulis("AT01", "Pulpen Gel Hitam", 5000, 50, "Snowman"));
            service.tambahProduk(new AlatTulis("AT02", "Buku Tulis Campus 50 Lbr", 12000, 4, "Sidu"));
            System.out.println("Berhasil menambahkan 4 produk ke inventaris!\n");
        } catch (KasirException e) {
            System.out.println("Error Input: " + e.getMessage());
        }

        System.out.println("=== 2. DAFTAR PRODUK URUT HARGA TERMURAH (POLIMORFISME & LAMBDA) ===");
        for (Produk p : service.getProdukUrutHargaTermurah()) {
            // Diproses sebagai tipe induk 'Produk' tanpa instanceof!
            System.out.printf("[%s] %s - Harga Jual: Rp%.0f (Stok: %d)\n",
                    p.getKodeProduk(), p.getNama(), p.hitungHargaJual(), p.getStok());
        }

        System.out.println("\n=== 3. PERINGATAN STOK MENIPIS (< 5) ===");
        for (Produk p : service.getProdukStokMenipis()) {
            System.out.println("- " + p.getNama() + " (Sisa: " + p.getStok() + ")");
        }

        System.out.println("\n=== 4. SIMULASI TRANSAKSI KASIR ===");
        Pelanggan pelanggan1 = new Pelanggan("PL01", "Andi Pratama", true);
        Transaksi trx1 = new Transaksi("INV-2026-001", pelanggan1);

        try {
            service.prosesItemTransaksi(trx1, "BK01", 2);
            service.prosesItemTransaksi(trx1, "AT01", 5);
            System.out.println("Transaksi " + trx1.getNoFaktur() + " atas nama " + trx1.getPelanggan().getNama());
            System.out.printf("Total Belanja: Rp%.0f\n", trx1.hitungTotalBelanja());
        } catch (KasirException e) {
            System.out.println("Gagal transaksi: " + e.getMessage());
        }

        System.out.println("\n=== 5. UJI PENANGANAN ERROR (CUSTOM EXCEPTION) ===");
        try {
            // Sengaja membeli melebihi stok yang tersedia (BK02 stoknya cuma 3)
            service.prosesItemTransaksi(trx1, "BK02", 10);
        } catch (KasirException e) {
            // Aplikasi menangkap error dengan ramah dan TIDAK crash
            System.out.println("Pesan Error Tertangkap: " + e.getMessage());
        }

        try {
            // Sengaja mencari kode barang yang tidak ada
            service.cariProduk("XX99");
        } catch (KasirException e) {
            System.out.println("Pesan Error Tertangkap: " + e.getMessage());
        }

        System.out.println("\nProgram selesai berjalan normal tanpa crash!");
    }
}