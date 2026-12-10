// [Bantuan AI]: Panel GUI Swing untuk rekap laporan transaksi dan ekspor CSV menggunakan SwingWorker
// [Tujuan]: Menjalankan operasi penulisan berkas CSV di background thread agar UI tetap responsif
package ui;

import dao.TransaksiDAO;
import service.LaporanExporter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class PanelLaporan extends JPanel {
    private TransaksiDAO transaksiDAO = new TransaksiDAO();
    private JTable tabelLaporan;
    private DefaultTableModel tableModel;
    private JButton btnEkspor;
    private JLabel lblStatus;

    public PanelLaporan() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Bagian Atas: Tombol Aksi & Status
        JPanel panelAtas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRefresh = new JButton("Muat Ulang Data");
        btnEkspor = new JButton("Ekspor Laporan ke CSV");
        lblStatus = new JLabel("Siap mengekspor laporan.");

        panelAtas.add(btnRefresh);
        panelAtas.add(btnEkspor);
        panelAtas.add(lblStatus);
        add(panelAtas, BorderLayout.NORTH);

        // Bagian Tengah: Tabel Rekap Transaksi
        String[] kolom = {"No. Faktur", "Tanggal", "Nama Pelanggan", "Status Member", "Total Belanja (Rp)"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelLaporan = new JTable(tableModel);
        add(new JScrollPane(tabelLaporan), BorderLayout.CENTER);

        btnRefresh.addActionListener(e -> muatDataLaporan());
        btnEkspor.addActionListener(e -> aksiEksporCSV());

        muatDataLaporan();
    }

    public void muatDataLaporan() {
        try {
            List<String[]> rekap = transaksiDAO.ambilRekapTransaksi();
            tableModel.setRowCount(0);
            for (String[] baris : rekap) {
                tableModel.addRow(baris);
            }
            lblStatus.setText("Total transaksi tercatat: " + rekap.size());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan: " + ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Menjalankan proses ekspor CSV menggunakan SwingWorker di background thread
    private void aksiEksporCSV() {
        btnEkspor.setEnabled(false);
        lblStatus.setText("Sedang mengekspor ke CSV di latar belakang...");

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                List<String[]> data = transaksiDAO.ambilRekapTransaksi();
                String namaFile = "laporan_transaksi.csv";
                LaporanExporter.eksporRekapKeCSV(data, namaFile);
                return namaFile;
            }

            @Override
            protected void done() {
                btnEkspor.setEnabled(true);
                try {
                    String hasilFile = get();
                    lblStatus.setText("Berhasil diekspor ke: " + hasilFile);
                    JOptionPane.showMessageDialog(PanelLaporan.this,
                            "Laporan berhasil diekspor ke berkas:\n" + hasilFile,
                            "Ekspor Selesai", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    lblStatus.setText("Gagal mengekspor laporan.");
                    JOptionPane.showMessageDialog(PanelLaporan.this,
                            "Terjadi kesalahan saat mengekspor CSV: " + ex.getMessage(),
                            "Gagal Ekspor", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
}