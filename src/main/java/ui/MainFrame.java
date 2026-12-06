package ui;

import javax.swing.*;

public class MainFrame extends JFrame {
    public MainFrame() {
        setTitle("Sistem Informasi Kasir & Inventaris Toko Buku/ATK");
        setSize(900, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        PanelInventaris panelInventaris = new PanelInventaris();
        PanelPelanggan panelPelanggan = new PanelPelanggan();
        PanelKasir panelKasir = new PanelKasir();
        PanelLaporan panelLaporan = new PanelLaporan();

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("1. Inventaris Produk", panelInventaris);
        tabbedPane.addTab("2. Data Pelanggan", panelPelanggan);
        tabbedPane.addTab("3. Kasir & Transaksi", panelKasir);
        tabbedPane.addTab("4. Laporan & Ekspor CSV", panelLaporan);

        // Auto-refresh data setiap kali pengguna berpindah tab
        tabbedPane.addChangeListener(e -> {
            int idx = tabbedPane.getSelectedIndex();
            if (idx == 0) panelInventaris.muatDataTabel();
            else if (idx == 1) panelPelanggan.muatDataTabel();
            else if (idx == 2) panelKasir.muatDataCombo();
            else if (idx == 3) panelLaporan.muatDataLaporan();
        });

        add(tabbedPane);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}