# Sistem Informasi Kasir & Inventaris (Toko Buku / ATK)

Aplikasi desktop berbasis **Java 17 (Swing)** dan **MySQL (JDBC)** untuk mengelola inventaris produk, transaksi kasir dengan pengurangan stok otomatis, serta rekap laporan transaksi ke format CSV.

## Fitur Utama
1. **Inventaris Produk (CRUD):** Tambah, ubah, hapus, dan tampilkan data produk (`BukuCetak` dan `AlatTulis`) dengan perhitungan harga jual otomatis.
2. **Kasir & Transaksi:** Pemilihan pelanggan dan produk, keranjang belanja dengan validasi stok ganda, penyimpanan transaksi relasional (`commit`/`rollback`), serta pengurangan stok otomatis di database.
3. **Laporan & Ekspor CSV:** Menampilkan riwayat transaksi dari MySQL (`JOIN` tabel `transaksi` dan `pelanggan`) dan mengekspornya ke file `laporan_transaksi.csv`.

## Arsitektur & Struktur Paket
* `model` — Kelas domain OOP (`DapatDidiskon`, `Produk`, `BukuCetak`, `AlatTulis`, `Pelanggan`, `DetailTransaksi`, `Transaksi`).
* `exception` — Custom exception (`KasirException` beserta 3 kelas turunannya).
* `dao` — Akses basis data MySQL dengan JDBC, pola DAO, dan `PreparedStatement` (`DatabaseConnection`, `ProdukDAO`, `PelangganDAO`, `TransaksiDAO`).
* `service` — Logika bisnis dan ekspor berkas (`InventarisService`, `LaporanExporter`).
* `ui` — Antarmuka grafis Java Swing (`MainFrame`, `PanelInventaris`, `PanelKasir`, `PanelLaporan`).

## Prasyarat
* **Java Development Kit (JDK) 17**
* **Apache Maven**
* **MySQL / XAMPP**

## Cara Menjalankan
1. Nyalakan service **MySQL** (via XAMPP atau MySQL Server).
2. Impor skrip SQL `db_kasir_inventaris.sql` ke phpMyAdmin untuk membuat database `db_kasir_inventaris` beserta 4 tabel berelasi dan data contoh.
3. Sesuaikan konfigurasi `USER` dan `PASSWORD` di `src/main/java/dao/DatabaseConnection.java` jika MySQL kamu menggunakan password.
4. Buka proyek di NetBeans/IntelliJ, jalankan **Build with Dependencies** (Maven) untuk mengunduh `mysql-connector-j`.
5. Jalankan file **`ui/MainFrame.java`**.