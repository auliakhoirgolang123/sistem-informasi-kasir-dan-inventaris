// [Bantuan AI]: Pembuatan kelas ProdukDAO untuk operasi CRUD tabel produk menggunakan PreparedStatement
// [Tujuan]: Memenuhi syarat lapisan data MySQL/JDBC dengan pola DAO yang aman dari SQL Injection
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
}