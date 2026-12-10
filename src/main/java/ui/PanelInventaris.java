// [Bantuan AI]: Panel GUI Swing untuk CRUD inventaris, pencarian/filter, pengurutan Comparator/lambda, dan validasi InputTidakValidException
// [Tujuan]: Memenuhi syarat Generic/Collection (Comparator/lambda) dan penanganan custom exception di antarmuka pengguna
package ui;

import dao.ProdukDAO;
import exception.InputTidakValidException;
import model.AlatTulis;
import model.BukuCetak;
import model.Produk;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PanelInventaris extends JPanel {
    private ProdukDAO produkDAO = new ProdukDAO();
    private JTable tabelProduk;
    private DefaultTableModel tableModel;
    private List<Produk> daftarProdukSaatIni = new ArrayList<>();

    private JTextField txtKode, txtNama, txtHarga, txtStok, txtInfo, txtCari;
    private JComboBox<String> cmbJenis, cmbFilterJenis, cmbUrutkan;
    private boolean modeEdit = false;

    public PanelInventaris() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. Form Input Produk
        JPanel panelForm = new JPanel(new GridLayout(6, 2, 5, 5));
        panelForm.setBorder(BorderFactory.createTitledBorder("Form Data Produk"));

        txtKode = new JTextField();
        txtKode.setEditable(false);
        txtNama = new JTextField();
        txtHarga = new JTextField();
        txtStok = new JTextField();
        cmbJenis = new JComboBox<>(new String[]{"BUKU", "ALAT_TULIS"});
        txtInfo = new JTextField();

        panelForm.add(new JLabel("Jenis Produk:"));
        panelForm.add(cmbJenis);
        panelForm.add(new JLabel("Kode Produk (Otomatis):"));
        panelForm.add(txtKode);
        panelForm.add(new JLabel("Nama Produk:"));
        panelForm.add(txtNama);
        panelForm.add(new JLabel("Harga Dasar (Rp):"));
        panelForm.add(txtHarga);
        panelForm.add(new JLabel("Stok:"));
        panelForm.add(txtStok);
        panelForm.add(new JLabel("Penulis (Buku) / Merek (ATK):"));
        panelForm.add(txtInfo);

        // Tombol Aksi
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Reset Form");

        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnReset);

        // Panel Pencarian, Filter & Pengurutan (Comparator/Lambda)
        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelCari.setBorder(BorderFactory.createTitledBorder("Pencarian, Filter & Pengurutan"));
        txtCari = new JTextField(13);
        cmbFilterJenis = new JComboBox<>(new String[]{"SEMUA", "BUKU", "ALAT_TULIS"});
        cmbUrutkan = new JComboBox<>(new String[]{
                "Urutan Default",
                "Harga Termurah",
                "Harga Termahal",
                "Stok Terdikit",
                "Nama (A-Z)"
        });
        JButton btnCari = new JButton("Cari");
        JButton btnTampilSemua = new JButton("Reset Filter");

        panelCari.add(new JLabel("Cari:"));
        panelCari.add(txtCari);
        panelCari.add(new JLabel("Jenis:"));
        panelCari.add(cmbFilterJenis);
        panelCari.add(new JLabel("Urutkan:"));
        panelCari.add(cmbUrutkan);
        panelCari.add(btnCari);
        panelCari.add(btnTampilSemua);

        JPanel panelAtas = new JPanel(new BorderLayout());
        panelAtas.add(panelForm, BorderLayout.NORTH);
        panelAtas.add(panelTombol, BorderLayout.CENTER);
        panelAtas.add(panelCari, BorderLayout.SOUTH);
        add(panelAtas, BorderLayout.NORTH);

        // 2. Tabel Data Produk
        String[] kolom = {"Kode", "Nama Produk", "Jenis", "Info Tambahan", "Harga Dasar", "Harga Jual", "Stok"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelProduk = new JTable(tableModel);
        add(new JScrollPane(tabelProduk), BorderLayout.CENTER);

        // Event Listeners
        cmbJenis.addActionListener(e -> {
            if (!modeEdit) isiKodeOtomatis();
        });

        tabelProduk.getSelectionModel().addListSelectionListener(e -> {
            int row = tabelProduk.getSelectedRow();
            if (row >= 0) {
                modeEdit = true;
                txtKode.setText(tableModel.getValueAt(row, 0).toString());
                txtNama.setText(tableModel.getValueAt(row, 1).toString());
                cmbJenis.setSelectedItem(tableModel.getValueAt(row, 2).toString());
                cmbJenis.setEnabled(false);
                txtInfo.setText(tableModel.getValueAt(row, 3).toString());
                txtHarga.setText(tableModel.getValueAt(row, 4).toString());
                txtStok.setText(tableModel.getValueAt(row, 6).toString());
            }
        });

        btnTambah.addActionListener(e -> aksiTambah());
        btnUbah.addActionListener(e -> aksiUbah());
        btnHapus.addActionListener(e -> aksiHapus());
        btnReset.addActionListener(e -> resetForm());
        btnCari.addActionListener(e -> aksiCari());
        txtCari.addActionListener(e -> aksiCari());
        cmbFilterJenis.addActionListener(e -> aksiCari());
        cmbUrutkan.addActionListener(e -> urutkanDanTampilkan());
        btnTampilSemua.addActionListener(e -> {
            txtCari.setText("");
            cmbFilterJenis.setSelectedIndex(0);
            cmbUrutkan.setSelectedIndex(0);
            muatDataTabel();
        });

        muatDataTabel();
        isiKodeOtomatis();
    }

    private void isiKodeOtomatis() {
        try {
            String jenis = cmbJenis.getSelectedItem().toString();
            txtKode.setText(produkDAO.generateKodeOtomatis(jenis));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyiapkan kode otomatis: " + ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void muatDataTabel() {
        try {
            daftarProdukSaatIni = produkDAO.ambilSemua();
            urutkanDanTampilkan();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data produk: " + ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiCari() {
        String keyword = txtCari.getText().trim();
        String filterJenis = cmbFilterJenis.getSelectedItem().toString();
        try {
            daftarProdukSaatIni = produkDAO.cariProduk(keyword, filterJenis);
            urutkanDanTampilkan();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mencari data: " + ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Mengurutkan List<Produk> menggunakan Comparator dan ekspresi Lambda
    private void urutkanDanTampilkan() {
        List<Produk> hasilUrut = new ArrayList<>(daftarProdukSaatIni);
        String pilihanUrut = cmbUrutkan.getSelectedItem().toString();

        switch (pilihanUrut) {
            case "Harga Termurah":
                hasilUrut.sort(Comparator.comparingDouble(Produk::hitungHargaJual));
                break;
            case "Harga Termahal":
                hasilUrut.sort((p1, p2) -> Double.compare(p2.hitungHargaJual(), p1.hitungHargaJual()));
                break;
            case "Stok Terdikit":
                hasilUrut.sort(Comparator.comparingInt(Produk::getStok));
                break;
            case "Nama (A-Z)":
                hasilUrut.sort((p1, p2) -> p1.getNama().compareToIgnoreCase(p2.getNama()));
                break;
            default:
                break;
        }

        tableModel.setRowCount(0);
        for (Produk p : hasilUrut) {
            tableModel.addRow(new Object[]{
                    p.getKodeProduk(),
                    p.getNama(),
                    p.getJenisProduk(),
                    p.getInfoTambahan(),
                    String.format("%.0f", p.getHargaDasar()),
                    String.format("%.0f", p.hitungHargaJual()),
                    p.getStok()
            });
        }
    }

    private Produk ambilInputForm() throws InputTidakValidException {
        String kode = txtKode.getText().trim();
        String nama = txtNama.getText().trim();
        String info = txtInfo.getText().trim();
        String jenis = cmbJenis.getSelectedItem().toString();

        if (kode.isEmpty() || nama.isEmpty() || info.isEmpty()) {
            throw new InputTidakValidException("Nama produk dan penulis/merek tidak boleh kosong.");
        }

        double harga;
        int stok;
        try {
            harga = Double.parseDouble(txtHarga.getText().trim());
            stok = Integer.parseInt(txtStok.getText().trim());
        } catch (NumberFormatException ex) {
            throw new InputTidakValidException("Harga dasar dan stok harus berupa angka yang valid.");
        }

        if (harga <= 0) {
            throw new InputTidakValidException("Harga dasar harus lebih besar dari Rp 0.");
        }
        if (stok < 0) {
            throw new InputTidakValidException("Jumlah stok tidak boleh bernilai negatif.");
        }

        return "BUKU".equals(jenis)
                ? new BukuCetak(kode, nama, harga, stok, info)
                : new AlatTulis(kode, nama, harga, stok, info);
    }

    private void aksiTambah() {
        if (modeEdit) {
            JOptionPane.showMessageDialog(this, "Sedang dalam mode edit. Klik 'Reset Form' terlebih dahulu.");
            return;
        }
        try {
            Produk p = ambilInputForm();
            produkDAO.tambah(p);
            JOptionPane.showMessageDialog(this, "Produk " + p.getKodeProduk() + " berhasil ditambahkan!");
            resetForm();
            muatDataTabel();
        } catch (InputTidakValidException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan ke database: " + ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiUbah() {
        if (!modeEdit) {
            JOptionPane.showMessageDialog(this, "Pilih baris produk pada tabel terlebih dahulu!");
            return;
        }
        try {
            Produk p = ambilInputForm();
            produkDAO.ubah(p);
            JOptionPane.showMessageDialog(this, "Data produk berhasil diperbarui!");
            resetForm();
            muatDataTabel();
        } catch (InputTidakValidException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memperbarui database: " + ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiHapus() {
        if (!modeEdit) {
            JOptionPane.showMessageDialog(this, "Pilih baris produk pada tabel terlebih dahulu!");
            return;
        }
        String kode = txtKode.getText().trim();
        int konfirmasi = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus produk " + kode + "?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                produkDAO.hapus(kode);
                JOptionPane.showMessageDialog(this, "Produk berhasil dihapus!");
                resetForm();
                muatDataTabel();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Produk tidak dapat dihapus karena sudah tercatat pada riwayat transaksi.", "Gagal Menghapus", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resetForm() {
        modeEdit = false;
        cmbJenis.setEnabled(true);
        txtNama.setText("");
        txtHarga.setText("");
        txtStok.setText("");
        txtInfo.setText("");
        tabelProduk.clearSelection();
        isiKodeOtomatis();
    }
}