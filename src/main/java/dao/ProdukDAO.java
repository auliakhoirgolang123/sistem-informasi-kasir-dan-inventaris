// [Bantuan AI]: Pembuatan kelas ProdukDAO untuk operasi CRUD tabel produk menggunakan PreparedStatement
// [Tujuan]: Memenuhi syarat lapisan data MySQL/JDBC dengan pola DAO yang aman dari SQL Injection
/**
 * Penerapan Design Pattern: Data Access Object (DAO).
 *
 * Alasan Penggunaan (3 Kalimat):
 * 1. Pola DAO memisahkan logika akses basis data (query SQL dan JDBC) dari logika bisnis serta tampilan antarmuka pengguna (Swing).
 * 2. Pemisahan ini menjaga agar kelas GUI seperti PanelInventaris dan PanelKasir tetap bersih karena cukup memanggil method Java seperti tambah() atau ambilSemua() tanpa perlu menulis SQL.
 * 3. Struktur kode menjadi jauh lebih terorganisir dan mudah diuji secara terpisah tanpa harus menjalankan tampilan grafis terlebih dahulu.
 *
 * Dua Kemungkinan Nyata yang Membuatnya Perlu:
 * 1. Migrasi Basis Data: Jika di masa depan toko beralih dari MySQL ke PostgreSQL atau SQLite, perubahan kode cukup dilakukan di dalam paket dao tanpa menyentuh satu baris pun kode di paket ui maupun model.
 * 2. Penggunaan Ulang di Banyak Fitur: Query pengambilan data produk yang sama dapat dipakai serentak oleh PanelInventaris, dropdown PanelKasir, dan pengujian otomatis JUnit tanpa duplikasi query SQL.
 */

package dao;

import model.AlatTulis;
import model.BukuCetak;
import model.Produk;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProdukDAO {

    // 1. CREATE: Tambah produk baru ke MySQL
    public void tambah(Produk p) throws SQLException {
        String sql = "INSERT INTO produk (kode_produk, nama, harga_dasar, stok, jenis_produk, info_tambahan) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getKodeProduk());
            ps.setString(2, p.getNama());
            ps.setDouble(3, p.getHargaDasar());
            ps.setInt(4, p.getStok());
            ps.setString(5, p.getJenisProduk());
            ps.setString(6, p.getInfoTambahan());
            ps.executeUpdate();
        }
    }

    // 2. READ: Ambil semua data produk dari MySQL
    public List<Produk> ambilSemua() throws SQLException {
        List<Produk> daftar = new ArrayList<>();
        String sql = "SELECT * FROM produk";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mappingResultSet(rs));
            }
        }
        return daftar;
    }

    // 3. READ (Cari): Cari 1 produk berdasarkan kode_produk
    public Produk cariByKode(String kodeProduk) throws SQLException {
        String sql = "SELECT * FROM produk WHERE kode_produk = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeProduk);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mappingResultSet(rs);
                }
            }
        }
        return null;
    }

    // 4. UPDATE: Ubah nama, harga, dan stok produk
    public void ubah(Produk p) throws SQLException {
        String sql = "UPDATE produk SET nama = ?, harga_dasar = ?, stok = ?, info_tambahan = ? WHERE kode_produk = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setDouble(2, p.getHargaDasar());
            ps.setInt(3, p.getStok());
            ps.setString(4, p.getInfoTambahan());
            ps.setString(5, p.getKodeProduk());
            ps.executeUpdate();
        }
    }

    // 5. DELETE: Hapus produk berdasarkan kode_produk
    public void hapus(String kodeProduk) throws SQLException {
        String sql = "DELETE FROM produk WHERE kode_produk = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeProduk);
            ps.executeUpdate();
        }
    }

    // Helper: Mengubah 1 baris hasil query MySQL menjadi objek BukuCetak atau AlatTulis
    private Produk mappingResultSet(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode_produk");
        String nama = rs.getString("nama");
        double harga = rs.getDouble("harga_dasar");
        int stok = rs.getInt("stok");
        String jenis = rs.getString("jenis_produk");
        String info = rs.getString("info_tambahan");

        if ("BUKU".equalsIgnoreCase(jenis)) {
            return new BukuCetak(kode, nama, harga, stok, info);
        } else {
            return new AlatTulis(kode, nama, harga, stok, info);
        }
    }
    
    // 6. SEARCH & FILTER: Cari berdasarkan kode/nama dan filter jenis produk
    public List<Produk> cariProduk(String keyword, String filterJenis) throws SQLException {
        List<Produk> daftar = new ArrayList<>();
        String sql = "SELECT * FROM produk WHERE (kode_produk LIKE ? OR nama LIKE ?)";
        if (!"SEMUA".equalsIgnoreCase(filterJenis)) {
            sql += " AND jenis_produk = ?";
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pola = "%" + keyword + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            if (!"SEMUA".equalsIgnoreCase(filterJenis)) {
                ps.setString(3, filterJenis);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(mappingResultSet(rs));
                }
            }
        }
        return daftar;
    }

    // 7. AUTO-INCREMENT KODE: Ambil kode terakhir di DB lalu lanjutkan (+1)
    public String generateKodeOtomatis(String jenisProduk) throws SQLException {
        String prefix = "BUKU".equalsIgnoreCase(jenisProduk) ? "BK" : "AT";
        String sql = "SELECT kode_produk FROM produk WHERE kode_produk LIKE ? ORDER BY kode_produk DESC LIMIT 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String kodeTerakhir = rs.getString("kode_produk"); // misal: "AT03"
                    String angkaStr = kodeTerakhir.substring(prefix.length()); // ambil "03"
                    int nomorBerikutnya = Integer.parseInt(angkaStr) + 1; // jadi 4
                    return String.format("%s%02d", prefix, nomorBerikutnya); // jadi "AT04"
                }
            }
        }
        return prefix + "01"; // Jika belum ada data sama sekali di kategori itu
    }
    
}