package ui;

import dao.PelangganDAO;
import model.Pelanggan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import exception.InputTidakValidException;

public class PanelPelanggan extends JPanel {
    private PelangganDAO pelangganDAO = new PelangganDAO();
    private JTable tabelPelanggan;
    private DefaultTableModel tableModel;

    private JTextField txtId, txtNama, txtCari;
    private JCheckBox chkMember;
    private JComboBox<String> cmbFilterMember;
    private boolean modeEdit = false;

    public PanelPelanggan() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. Form Input Pelanggan
        JPanel panelForm = new JPanel(new GridLayout(3, 2, 5, 5));
        panelForm.setBorder(BorderFactory.createTitledBorder("Form Data Pelanggan"));

        txtId = new JTextField();
        txtId.setEditable(false);
        txtNama = new JTextField();
        chkMember = new JCheckBox("Ya, Pelanggan Member (Diskon Khusus)");

        panelForm.add(new JLabel("ID Pelanggan (Otomatis):"));
        panelForm.add(txtId);
        panelForm.add(new JLabel("Nama Pelanggan:"));
        panelForm.add(txtNama);
        panelForm.add(new JLabel("Status Keanggotaan:"));
        panelForm.add(chkMember);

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
        cmbFilterMember = new JComboBox<>(new String[]{"SEMUA", "MEMBER", "NON_MEMBER"});
        JButton btnCari = new JButton("Cari");
        JButton btnTampilSemua = new JButton("Tampilkan Semua");

        panelCari.add(new JLabel("Kata Kunci (ID/Nama):"));
        panelCari.add(txtCari);
        panelCari.add(new JLabel("Status:"));
        panelCari.add(cmbFilterMember);
        panelCari.add(btnCari);
        panelCari.add(btnTampilSemua);

        JPanel panelAtas = new JPanel(new BorderLayout());
        panelAtas.add(panelForm, BorderLayout.NORTH);
        panelAtas.add(panelTombol, BorderLayout.CENTER);
        panelAtas.add(panelCari, BorderLayout.SOUTH);
        add(panelAtas, BorderLayout.NORTH);

        // 2. Tabel Data Pelanggan
        String[] kolom = {"ID Pelanggan", "Nama Pelanggan", "Status Member"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelPelanggan = new JTable(tableModel);
        add(new JScrollPane(tabelPelanggan), BorderLayout.CENTER);

        // Event: Klik baris tabel -> masuk mode edit
        tabelPelanggan.getSelectionModel().addListSelectionListener(e -> {
            int row = tabelPelanggan.getSelectedRow();
            if (row >= 0) {
                modeEdit = true;
                txtId.setText(tableModel.getValueAt(row, 0).toString());
                txtNama.setText(tableModel.getValueAt(row, 1).toString());
                chkMember.setSelected("Member".equals(tableModel.getValueAt(row, 2).toString()));
            }
        });

        // Event Tombol
        btnTambah.addActionListener(e -> aksiTambah());
        btnUbah.addActionListener(e -> aksiUbah());
        btnHapus.addActionListener(e -> aksiHapus());
        btnReset.addActionListener(e -> resetForm());
        btnCari.addActionListener(e -> aksiCari());
        txtCari.addActionListener(e -> aksiCari());
        cmbFilterMember.addActionListener(e -> aksiCari());
        btnTampilSemua.addActionListener(e -> {
            txtCari.setText("");
            cmbFilterMember.setSelectedIndex(0);
            muatDataTabel();
        });

        muatDataTabel();
        isiIdOtomatis();
    }

    private void isiIdOtomatis() {
        try {
            txtId.setText(pelangganDAO.generateIdOtomatis());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal generate ID: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void muatDataTabel() {
        try {
            tampilkanKeTabel(pelangganDAO.ambilSemua());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + ex.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiCari() {
        String keyword = txtCari.getText().trim();
        String filter = cmbFilterMember.getSelectedItem().toString();
        try {
            tampilkanKeTabel(pelangganDAO.cariPelanggan(keyword, filter));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mencari data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tampilkanKeTabel(List<Pelanggan> daftar) {
        tableModel.setRowCount(0);
        for (Pelanggan p : daftar) {
            tableModel.addRow(new Object[]{
                    p.getIdPelanggan(),
                    p.getNama(),
                    p.isMember() ? "Member" : "Non-Member"
            });
        }
    }

    private Pelanggan ambilInputForm() throws InputTidakValidException {
        String id = txtId.getText().trim();
        String nama = txtNama.getText().trim();
        boolean member = chkMember.isSelected();

        if (id.isEmpty() || nama.isEmpty()) {
            throw new InputTidakValidException("Nama pelanggan wajib diisi dan tidak boleh kosong.");
        }
        return new Pelanggan(id, nama, member);
    }

    private void aksiTambah() {
        if (modeEdit) {
            JOptionPane.showMessageDialog(this, "Sedang dalam mode edit. Klik 'Reset Form' dulu untuk menambah pelanggan baru.");
            return;
        }
        try {
            Pelanggan p = ambilInputForm();
            pelangganDAO.tambah(p);
            JOptionPane.showMessageDialog(this, "Pelanggan " + p.getIdPelanggan() + " berhasil ditambahkan!");
            resetForm();
            muatDataTabel();
        } catch (InputTidakValidException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan pelanggan: " + ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiUbah() {
        if (!modeEdit) {
            JOptionPane.showMessageDialog(this, "Pilih pelanggan di tabel terlebih dahulu!");
            return;
        }
        try {
            Pelanggan p = ambilInputForm();
            pelangganDAO.ubah(p);
            JOptionPane.showMessageDialog(this, "Data pelanggan berhasil diperbarui!");
            resetForm();
            muatDataTabel();
        } catch (InputTidakValidException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memperbarui pelanggan: " + ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiHapus() {
        if (!modeEdit) {
            JOptionPane.showMessageDialog(this, "Pilih pelanggan di tabel terlebih dahulu!");
            return;
        }
        String id = txtId.getText().trim();
        int konfirmasi = JOptionPane.showConfirmDialog(this, "Hapus pelanggan " + id + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                pelangganDAO.hapus(id);
                JOptionPane.showMessageDialog(this, "Pelanggan berhasil dihapus!");
                resetForm();
                muatDataTabel();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus (kemungkinan sudah punya riwayat transaksi): " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resetForm() {
        modeEdit = false;
        txtNama.setText("");
        chkMember.setSelected(false);
        tabelPelanggan.clearSelection();
        isiIdOtomatis();
    }
}