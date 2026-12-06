// [Bantuan AI]: Pembuatan panel GUI Swing untuk transaksi kasir dan keranjang belanja
// [Tujuan]: Memproses transaksi penjualan, validasi stok, dan menyimpan ke MySQL lewat TransaksiDAO
package ui;

import dao.PelangganDAO;
import dao.ProdukDAO;
import dao.TransaksiDAO;
import model.DetailTransaksi;
import model.Pelanggan;
import model.Produk;
import model.Transaksi;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PanelKasir extends JPanel {
    private PelangganDAO pelangganDAO = new PelangganDAO();
    private ProdukDAO produkDAO = new ProdukDAO();
    private TransaksiDAO transaksiDAO = new TransaksiDAO();

    private JComboBox<String> cmbPelanggan, cmbProduk;
    private JTextField txtJumlah;
    private JLabel lblTotal;
    private JTable tabelKeranjang;
    private DefaultTableModel tableModel;

    private List<Pelanggan> daftarPelanggan = new ArrayList<>();
    private List<Produk> daftarProduk = new ArrayList<>();
    private List<DetailTransaksi> keranjang = new ArrayList<>();

    public PanelKasir() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. Bagian Atas: Form Pilih Pelanggan & Barang
        JPanel panelInput = new JPanel(new GridLayout(3, 2, 5, 5));
        panelInput.setBorder(BorderFactory.createTitledBorder("Input Transaksi Kasir"));

        cmbPelanggan = new JComboBox<>();
        cmbProduk = new JComboBox<>();
        txtJumlah = new JTextField("1");

        panelInput.add(new JLabel("Pilih Pelanggan:"));
        panelInput.add(cmbPelanggan);
        panelInput.add(new JLabel("Pilih Produk:"));
        panelInput.add(cmbProduk);
        panelInput.add(new JLabel("Jumlah Beli:"));
        panelInput.add(txtJumlah);

        JPanel panelTombolAtas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambahKeranjang = new JButton("Tambah ke Keranjang");
        JButton btnReset = new JButton("Kosongkan Keranjang");
        panelTombolAtas.add(btnTambahKeranjang);
        panelTombolAtas.add(btnReset);

        JPanel panelAtas = new JPanel(new BorderLayout());
        panelAtas.add(panelInput, BorderLayout.CENTER);
        panelAtas.add(panelTombolAtas, BorderLayout.SOUTH);
        add(panelAtas, BorderLayout.NORTH);

        // 2. Bagian Tengah: Tabel Keranjang Belanja
        String[] kolom = {"Kode", "Nama Produk", "Harga Jual", "Jumlah", "Subtotal"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelKeranjang = new JTable(tableModel);
        add(new JScrollPane(tabelKeranjang), BorderLayout.CENTER);

        // 3. Bagian Bawah: Total & Tombol Simpan Transaksi
        JPanel panelBawah = new JPanel(new BorderLayout());
        lblTotal = new JLabel("Total Belanja: Rp 0");
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 16));
        JButton btnSimpan = new JButton("Simpan & Bayar Transaksi");

        panelBawah.add(lblTotal, BorderLayout.WEST);
        panelBawah.add(btnSimpan, BorderLayout.EAST);
        add(panelBawah, BorderLayout.SOUTH);

        // Event Tombol
        btnTambahKeranjang.addActionListener(e -> aksiTambahKeranjang());
        btnReset.addActionListener(e -> resetKeranjang());
        btnSimpan.addActionListener(e -> aksiSimpanTransaksi());

        muatDataCombo();
    }

    public void muatDataCombo() {
        try {
            daftarPelanggan = pelangganDAO.ambilSemua();
            cmbPelanggan.removeAllItems();
            for (Pelanggan p : daftarPelanggan) {
                cmbPelanggan.addItem(p.getIdPelanggan() + " - " + p.getNama());
            }

            daftarProduk = produkDAO.ambilSemua();
            cmbProduk.removeAllItems();
            for (Produk p : daftarProduk) {
                cmbProduk.addItem(p.getKodeProduk() + " - " + p.getNama() + " (Stok: " + p.getStok() + ")");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiTambahKeranjang() {
        int idxProduk = cmbProduk.getSelectedIndex();
        if (idxProduk < 0) return;

        try {
            int jumlah = Integer.parseInt(txtJumlah.getText().trim());
            Produk produkDipilih = daftarProduk.get(idxProduk);

            if (jumlah <= 0) {
                JOptionPane.showMessageDialog(this, "Jumlah beli harus lebih dari 0!", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Hitung dulu berapa banyak produk ini yang sudah ada di keranjang
            int jumlahDiKeranjang = 0;
            for (DetailTransaksi item : keranjang) {
                if (item.getProduk().getKodeProduk().equals(produkDipilih.getKodeProduk())) {
                    jumlahDiKeranjang += item.getJumlah();
                }
            }

            // Cek apakah (yang sudah di keranjang + yang baru mau ditambah) melebihi stok
            int sisaStokTersedia = produkDipilih.getStok() - jumlahDiKeranjang;
            if (jumlah > sisaStokTersedia) {
                JOptionPane.showMessageDialog(this,
                        "Stok tidak cukup!\nStok di gudang: " + produkDipilih.getStok() +
                        "\nSudah di keranjang: " + jumlahDiKeranjang +
                        "\nMaksimal bisa tambah: " + sisaStokTersedia,
                        "Stok Kurang", JOptionPane.WARNING_MESSAGE);
                return;
            }

            DetailTransaksi item = new DetailTransaksi(produkDipilih, jumlah);
            keranjang.add(item);

            tableModel.addRow(new Object[]{
                    produkDipilih.getKodeProduk(),
                    produkDipilih.getNama(),
                    String.format("%.0f", produkDipilih.hitungHargaJual()),
                    jumlah,
                    String.format("%.0f", item.hitungSubtotal())
            });

            hitungUlangTotal();
            txtJumlah.setText("1");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah beli harus berupa angka!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hitungUlangTotal() {
        double total = 0;
        for (DetailTransaksi item : keranjang) {
            total += item.hitungSubtotal();
        }
        lblTotal.setText(String.format("Total Belanja: Rp %.0f", total));
    }

    private void aksiSimpanTransaksi() {
        if (keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang belanja masih kosong!");
            return;
        }
        int idxPelanggan = cmbPelanggan.getSelectedIndex();
        if (idxPelanggan < 0) return;

        Pelanggan pelanggan = daftarPelanggan.get(idxPelanggan);
        String noFaktur = "INV-" + System.currentTimeMillis();
        Transaksi trx = new Transaksi(noFaktur, pelanggan);
        for (DetailTransaksi item : keranjang) {
            trx.tambahItem(item);
        }

        try {
            transaksiDAO.simpanTransaksi(trx);
            JOptionPane.showMessageDialog(this,
                    "Transaksi " + noFaktur + " berhasil disimpan!\nTotal: Rp " + String.format("%.0f", trx.hitungTotalBelanja()));
            resetKeranjang();
            muatDataCombo(); // Refresh stok terbaru di dropdown
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan transaksi: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetKeranjang() {
        keranjang.clear();
        tableModel.setRowCount(0);
        lblTotal.setText("Total Belanja: Rp 0");
    }
}