package ui;

import dao.ProdukDAO;
import model.AlatTulis;
import model.BukuCetak;
import model.Produk;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class PanelInventaris extends JPanel {
    private ProdukDAO produkDAO = new ProdukDAO();
    private JTable tabelProduk;
    private DefaultTableModel tableModel;

    private JTextField txtKode, txtNama, txtHarga, txtStok, txtInfo, txtCari;
    private JComboBox<String> cmbJenis, cmbFilterJenis;
    private boolean modeEdit = false;

    public PanelInventaris() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. Bagian Atas: Form Input Produk
        JPanel panelForm = new JPanel(new GridLayout(6, 2, 5, 5));
        panelForm.setBorder(BorderFactory.createTitledBorder("Form Data Produk"));

        txtKode = new JTextField();
        txtKode.setEditable(false); // Kode diisi otomatis oleh sistem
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

        // Panel Pencarian & Filter
        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelCari.setBorder(BorderFactory.createTitledBorder("Pencarian & Filter"));
        txtCari = new JTextField(18);
        cmbFilterJenis = new JComboBox<>(new String[]{"SEMUA", "BUKU", "ALAT_TULIS"});
        JButton btnCari = new JButton("Cari");
        JButton btnTampilSemua = new JButton("Tampilkan Semua");

        panelCari.add(new JLabel("Kata Kunci (Kode/Nama):"));
        panelCari.add(txtCari);
        panelCari.add(new JLabel("Jenis:"));
        panelCari.add(cmbFilterJenis);
        panelCari.add(btnCari);
        panelCari.add(btnTampilSemua);

        JPanel panelAtas = new JPanel(new BorderLayout());
        panelAtas.add(panelForm, BorderLayout.NORTH);
        panelAtas.add(panelTombol, BorderLayout.CENTER);
        panelAtas.add(panelCari, BorderLayout.SOUTH);
        add(panelAtas, BorderLayout.NORTH);

        // 2. Bagian Tengah: Tabel Data Produk
        String[] kolom = {"Kode", "Nama Produk", "Jenis", "Info Tambahan", "Harga Dasar", "Harga Jual", "Stok"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelProduk = new JTable(tableModel);
        add(new JScrollPane(tabelProduk), BorderLayout.CENTER);

        // Event: Ganti jenis produk -> update kode otomatis (hanya saat bukan mode edit)
        cmbJenis.addActionListener(e -> {
            if (!modeEdit) {
                isiKodeOtomatis();
            }
        });

        // Event: Klik baris tabel -> masuk mode edit
        tabelProduk.getSelectionModel().addListSelectionListener(e -> {
            int row = tabelProduk.getSelectedRow();
            if (row >= 0) {
                modeEdit = true;
                txtKode.setText(tableModel.getValueAt(row, 0).toString());
                txtNama.setText(tableModel.getValueAt(row, 1).toString());
                cmbJenis.setSelectedItem(tableModel.getValueAt(row, 2).toString());
                cmbJenis.setEnabled(false); // Kunci jenis saat edit agar kode tidak bentrok
                txtInfo.setText(tableModel.getValueAt(row, 3).toString());
                txtHarga.setText(tableModel.getValueAt(row, 4).toString());
                txtStok.setText(tableModel.getValueAt(row, 6).toString());
            }
        });

        // Event Tombol
        btnTambah.addActionListener(e -> aksiTambah());
        btnUbah.addActionListener(e -> aksiUbah());
        btnHapus.addActionListener(e -> aksiHapus());
        btnReset.addActionListener(e -> resetForm());
        btnCari.addActionListener(e -> aksiCari());
        txtCari.addActionListener(e -> aksiCari()); // Bisa tekan Enter langsung untuk mencari
        cmbFilterJenis.addActionListener(e -> aksiCari());
        btnTampilSemua.addActionListener(e -> {
            txtCari.setText("");
            cmbFilterJenis.setSelectedIndex(0);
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
            JOptionPane.showMessageDialog(this, "Gagal generate kode: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void muatDataTabel() {
        try {
            tampilkanKeTabel(produkDAO.ambilSemua());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + ex.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiCari() {
        String keyword = txtCari.getText().trim();
        String filterJenis = cmbFilterJenis.getSelectedItem().toString();
        try {
            tampilkanKeTabel(produkDAO.cariProduk(keyword, filterJenis));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mencari data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tampilkanKeTabel(List<Produk> daftar) {
        tableModel.setRowCount(0);
        for (Produk p : daftar) {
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

    private Produk ambilInputForm() throws NumberFormatException {
        String kode = txtKode.getText().trim();
        String nama = txtNama.getText().trim();
        double harga = Double.parseDouble(txtHarga.getText().trim());
        int stok = Integer.parseInt(txtStok.getText().trim());
        String jenis = cmbJenis.getSelectedItem().toString();
        String info = txtInfo.getText().trim();

        if (kode.isEmpty() || nama.isEmpty() || info.isEmpty() || harga <= 0 || stok < 0) {
            throw new IllegalArgumentException("Semua kolom wajib diisi, harga > 0, dan stok >= 0.");
        }

        if ("BUKU".equals(jenis)) {
            return new BukuCetak(kode, nama, harga, stok, info);
        } else {
            return new AlatTulis(kode, nama, harga, stok, info);
        }
    }

    private void aksiTambah() {
        if (modeEdit) {
            JOptionPane.showMessageDialog(this, "Sedang dalam mode edit. Klik 'Reset Form' dulu untuk menambah produk baru.");
            return;
        }
        try {
            Produk p = ambilInputForm();
            produkDAO.tambah(p);
            JOptionPane.showMessageDialog(this, "Produk " + p.getKodeProduk() + " berhasil ditambahkan!");
            resetForm();
            muatDataTabel();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menambah: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiUbah() {
        if (!modeEdit) {
            JOptionPane.showMessageDialog(this, "Pilih produk di tabel terlebih dahulu untuk diubah!");
            return;
        }
        try {
            Produk p = ambilInputForm();
            produkDAO.ubah(p);
            JOptionPane.showMessageDialog(this, "Produk berhasil diperbarui!");
            resetForm();
            muatDataTabel();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiHapus() {
        if (!modeEdit) {
            JOptionPane.showMessageDialog(this, "Pilih produk di tabel terlebih dahulu!");
            return;
        }
        String kode = txtKode.getText().trim();
        int konfirmasi = JOptionPane.showConfirmDialog(this, "Hapus produk " + kode + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                produkDAO.hapus(kode);
                JOptionPane.showMessageDialog(this, "Produk berhasil dihapus!");
                resetForm();
                muatDataTabel();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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