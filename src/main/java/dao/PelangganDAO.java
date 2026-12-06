// [Bantuan AI]: Pembuatan kelas PelangganDAO untuk operasi CRUD tabel pelanggan menggunakan PreparedStatement
// [Tujuan]: Memenuhi syarat CRUD lengkap untuk setiap entitas utama di basis data MySQL
package dao;

import model.Pelanggan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PelangganDAO {

    // 1. CREATE
    public void tambah(Pelanggan p) throws SQLException {
        String sql = "INSERT INTO pelanggan (id_pelanggan, nama, member) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getIdPelanggan());
            ps.setString(2, p.getNama());
            ps.setBoolean(3, p.isMember());
            ps.executeUpdate();
        }
    }

    // 2. READ ALL
    public List<Pelanggan> ambilSemua() throws SQLException {
        List<Pelanggan> daftar = new ArrayList<>();
        String sql = "SELECT * FROM pelanggan";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new Pelanggan(
                        rs.getString("id_pelanggan"),
                        rs.getString("nama"),
                        rs.getBoolean("member")
                ));
            }
        }
        return daftar;
    }

    // 3. READ BY ID
    public Pelanggan cariById(String idPelanggan) throws SQLException {
        String sql = "SELECT * FROM pelanggan WHERE id_pelanggan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPelanggan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Pelanggan(
                            rs.getString("id_pelanggan"),
                            rs.getString("nama"),
                            rs.getBoolean("member")
                    );
                }
            }
        }
        return null;
    }

    // 4. UPDATE
    public void ubah(Pelanggan p) throws SQLException {
        String sql = "UPDATE pelanggan SET nama = ?, member = ? WHERE id_pelanggan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setBoolean(2, p.isMember());
            ps.setString(3, p.getIdPelanggan());
            ps.executeUpdate();
        }
    }

    // 5. DELETE
    public void hapus(String idPelanggan) throws SQLException {
        String sql = "DELETE FROM pelanggan WHERE id_pelanggan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPelanggan);
            ps.executeUpdate();
        }
    }
}