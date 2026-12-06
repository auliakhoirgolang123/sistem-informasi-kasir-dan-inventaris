// [Bantuan AI]: Pembuatan panel GUI Swing untuk menampilkan rekap transaksi dan ekspor CSV
// [Tujuan]: Menghubungkan TransaksiDAO dan LaporanExporter ke antarmuka pengguna
package ui;

import dao.TransaksiDAO;
import service.LaporanExporter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PanelLaporan extends JPanel {
    private TransaksiDAO transaksiDAO = new TransaksiDAO();
    private JTable tabelLaporan;
    private DefaultTableModel tableModel;

    public PanelLaporan() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. Tabel Rekap Transaksi
        String[] kolom = {"No Faktur", "Tanggal", "Nama Pelanggan", "Total Belanja (Rp)"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelLaporan = new JTable(tableModel);
        add(new JScrollPane(tabelLaporan), BorderLayout.CENTER);

        // 2. Tombol Aksi di Bawah
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnRefresh = new JButton("Refresh Laporan");
        JButton btnEkspor = new JButton("Ekspor ke CSV");
        panelTombol.add(btnRefresh);
        panelTombol.add(btnEkspor);
        add(panelTombol, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> muatDataLaporan());
        btnEkspor.addActionListener(e -> aksiEksporCSV());

        muatDataLaporan();
    }

    public void muatDataLaporan() {
        tableModel.setRowCount(0);
        try {
            List<String[]> rekap = transaksiDAO.ambilRekapTransaksi();
            for (String[] baris : rekap) {
                tableModel.addRow(baris);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiEksporCSV() {
        try {
            List<String[]> rekap = transaksiDAO.ambilRekapTransaksi();
            LaporanExporter.eksporRekapKeCSV(rekap, "laporan_transaksi.csv");
            JOptionPane.showMessageDialog(this, "Laporan berhasil diekspor ke file 'laporan_transaksi.csv'!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengekspor CSV: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}