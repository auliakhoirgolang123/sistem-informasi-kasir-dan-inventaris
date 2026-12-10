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


## Class Diagram

```mermaid
classDiagram
    %% ===== PACKAGE MODEL =====
    class DapatDidiskon {
        <<interface>>
        +hitungDiskon() double
    }

    class Produk {
        <<abstract>>
        -String kodeProduk
        -String nama
        -double hargaDasar
        -int stok
        +hitungHargaJual()* double
        +getJenisProduk()* String
        +getInfoTambahan()* String
    }

    class BukuCetak {
        -String penulis
        +hitungHargaJual() double
        +hitungDiskon() double
        +getJenisProduk() String
        +getInfoTambahan() String
    }

    class AlatTulis {
        -String merek
        +hitungHargaJual() double
        +hitungDiskon() double
        +getJenisProduk() String
        +getInfoTambahan() String
    }

    class Pelanggan {
        -String idPelanggan
        -String nama
        -boolean member
    }

    class DetailTransaksi {
        -Produk produk
        -int jumlah
        +hitungSubtotal() double
    }

    class Transaksi {
        -String noFaktur
        -LocalDate tanggal
        -Pelanggan pelanggan
        -List~DetailTransaksi~ daftarItem
        +tambahItem(DetailTransaksi) void
        +hitungTotalBelanja() double
    }

    %% ===== PACKAGE EXCEPTION =====
    class KasirException {
        <<exception>>
    }
    class StokTidakCukupException
    class ProdukTidakDitemukanException
    class InputTidakValidException

    %% ===== PACKAGE DAO =====
    class DatabaseConnection {
        +getConnection()$ Connection
    }

    class ProdukDAO {
        +tambah(Produk) void
        +ambilSemua() List~Produk~
        +cariByKode(String) Produk
        +ubah(Produk) void
        +hapus(String) void
    }

    class PelangganDAO {
        +tambah(Pelanggan) void
        +ambilSemua() List~Pelanggan~
        +cariById(String) Pelanggan
        +ubah(Pelanggan) void
        +hapus(String) void
    }

    class TransaksiDAO {
        +simpanTransaksi(Transaksi) void
        +ambilRekapTransaksi() List~String[]~
    }

    %% ===== PACKAGE SERVICE =====
    class InventarisService {
        -Map~String, Produk~ katalogProduk
        +tambahProduk(Produk) void
        +prosesItemTransaksi(Transaksi, String, int) void
    }

    class LaporanExporter {
        +eksporRekapKeCSV(List~String[]~, String)$ void
    }

    %% ===== PACKAGE UI =====
    class MainFrame
    class PanelInventaris
    class PanelKasir
    class PanelLaporan
    class PanelPelanggan

    %% ===== RELASI MODEL =====
    DapatDidiskon <|.. Produk : implements
    Produk <|-- BukuCetak : extends
    Produk <|-- AlatTulis : extends
    Transaksi "1" *-- "1..*" DetailTransaksi : memiliki
    DetailTransaksi "*" --> "1" Produk : merujuk
    Transaksi "*" --> "1" Pelanggan : dilakukan oleh

    %% ===== RELASI EXCEPTION =====
    KasirException <|-- StokTidakCukupException
    KasirException <|-- ProdukTidakDitemukanException
    KasirException <|-- InputTidakValidException

    %% ===== RELASI DAO & SERVICE =====
    ProdukDAO ..> DatabaseConnection : uses
    PelangganDAO ..> DatabaseConnection : uses
    TransaksiDAO ..> DatabaseConnection : uses
    ProdukDAO ..> Produk : CRUD
    PelangganDAO ..> Pelanggan : CRUD
    TransaksiDAO ..> Transaksi : simpan
    InventarisService ..> KasirException : throws

    %% ===== RELASI UI =====
    MainFrame *-- PanelInventaris
    MainFrame *-- PanelKasir
    MainFrame *-- PanelLaporan
    MainFrame *-- PanelPelanggan
    MainFrame *-- PanelPelanggan
    PanelPelanggan --> PelangganDAO
    PanelInventaris --> ProdukDAO
    PanelKasir --> ProdukDAO
    PanelKasir --> PelangganDAO
    PanelKasir --> TransaksiDAO
    PanelLaporan --> TransaksiDAO
    PanelLaporan ..> LaporanExporter : uses
    PanelPelanggan --> PelangganDAO
```l