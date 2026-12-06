// [Bantuan AI]: Kelas utilitas DatabaseConnection untuk mengelola koneksi JDBC ke MySQL
// [Tujuan]: Menyediakan satu titik koneksi terpusat yang dipakai oleh seluruh kelas DAO
package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/db_kasir_inventaris";
    private static final String USER = "root";
    private static final String PASSWORD = ""; 
    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}