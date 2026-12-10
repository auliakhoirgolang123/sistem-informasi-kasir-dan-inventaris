// [Bantuan AI]: Pembuatan kelas TransaksiDAO untuk menyimpan transaksi, detail transaksi, dan mengurangi stok produk
// [Tujuan]: Memenuhi syarat transaksi relasional yang mengubah data stok secara aman menggunakan database transaction
package dao;

import model.DetailTransaksi;
import model.Transaksi;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TransaksiDAO {

    // Menyimpan 1 transaksi lengkap + rincian barang + otomatis mengurangi stok di database
    public void simpanTransaksi(Transaksi trx) throws SQLException {
        String sqlTrx = "INSERT INTO transaksi (no_faktur, tanggal, id_pelanggan, total_belanja) VALUES (?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO detail_transaksi (no_faktur, kode_produk, jumlah, subtotal) VALUES (?, ?, ?, ?)";
        String sqlKurangiStok = "UPDATE produk SET stok = stok - ? WHERE kode_produk = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Mulai paket transaksi database

            // 1. Simpan header transaksi
            try (PreparedStatement psTrx = conn.prepareStatement(sqlTrx)) {
                psTrx.setString(1, trx.getNoFaktur());
                psTrx.setDate(2, Date.valueOf(trx.getTanggal()));
                psTrx.setString(3, trx.getPelanggan().getIdPelanggan());
                psTrx.setDouble(4, trx.hitungTotalBelanja());
                psTrx.executeUpdate();
            }

            // 2. Simpan setiap item di keranjang & kurangi stok produknya
            try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
                 PreparedStatement psStok = conn.prepareStatement(sqlKurangiStok)) {
                for (DetailTransaksi item : trx.getDaftarItem()) {
                    psDetail.setString(1, trx.getNoFaktur());
                    psDetail.setString(2, item.getProduk().getKodeProduk());
                    psDetail.setInt(3, item.getJumlah());
                    psDetail.setDouble(4, item.hitungSubtotal());
                    psDetail.executeUpdate();

                    psStok.setInt(1, item.getJumlah());
                    psStok.setString(2, item.getProduk().getKodeProduk());
                    psStok.executeUpdate();
                }
            }

            conn.commit(); // Semua berhasil, simpan permanen!
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback(); // Jika ada yang gagal, batalkan semua perubahan
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    // Mengambil rekap transaksi (JOIN tabel transaksi & pelanggan) untuk laporan / ekspor CSV
    public List<String[]> ambilRekapTransaksi() throws SQLException {
     List<String[]> rekap = new ArrayList<>();
     String sql = "SELECT t.no_faktur, t.tanggal, p.nama, p.member, t.total_belanja " +
                  "FROM transaksi t " +
                  "JOIN pelanggan p ON t.id_pelanggan = p.id_pelanggan " +
                  "ORDER BY t.tanggal DESC, t.no_faktur DESC";

     try (Connection conn = DatabaseConnection.getConnection();
          PreparedStatement ps = conn.prepareStatement(sql);
          ResultSet rs = ps.executeQuery()) {
         while (rs.next()) {
             rekap.add(new String[]{
                     rs.getString("no_faktur"),
                     rs.getDate("tanggal").toString(),
                     rs.getString("nama"),
                     rs.getBoolean("member") ? "Member" : "Non-Member",
                     String.format("%.0f", rs.getDouble("total_belanja"))
             });
         }
     }
     return rekap;
 }
}