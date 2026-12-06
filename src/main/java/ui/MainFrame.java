// [Bantuan AI]: Jendela utama aplikasi GUI Kasir & Inventaris dengan 3 tab terintegrasi
// [Tujuan]: Menyatukan panel Inventaris, Kasir, dan Laporan serta melakukan auto-refresh saat berpindah tab
package ui;

import javax.swing.*;

public class MainFrame extends JFrame {
    public MainFrame() {
        setTitle("Sistem Informasi Kasir & Inventaris Toko Buku/ATK");
        setSize(900, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        PanelInventaris panelInventaris = new PanelInventaris();
        PanelKasir panelKasir = new PanelKasir();
        PanelLaporan panelLaporan = new PanelLaporan();

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("1. Inventaris Produk", panelInventaris);
        tabbedPane.addTab("2. Kasir & Transaksi", panelKasir);
        tabbedPane.addTab("3. Laporan & Ekspor CSV", panelLaporan);

        // Auto-refresh data setiap kali pengguna berpindah tab
        tabbedPane.addChangeListener(e -> {
            int idx = tabbedPane.getSelectedIndex();
            if (idx == 0) panelInventaris.muatDataTabel();
            else if (idx == 1) panelKasir.muatDataCombo();
            else if (idx == 2) panelLaporan.muatDataLaporan();
        });

        add(tabbedPane);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}