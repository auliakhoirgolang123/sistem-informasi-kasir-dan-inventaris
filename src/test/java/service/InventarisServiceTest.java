package service;

import exception.KasirException;
import exception.StokTidakCukupException;
import model.AlatTulis;
import model.BukuCetak;
import model.DapatDidiskon;
import model.DetailTransaksi;
import model.Pelanggan;
import model.Produk;
import model.Transaksi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class InventarisServiceTest {
    private InventarisService service;
    private Pelanggan pelanggan;

    @BeforeEach
    void setUp() throws KasirException {
        service = new InventarisService();
        pelanggan = new Pelanggan("PL01", "Andi Pratama", true);
        service.tambahProduk(new BukuCetak("BK01", "Pemrograman Java", 100000, 5, "Budi Raharjo"));
        service.tambahProduk(new AlatTulis("AT01", "Pulpen Gel", 10000, 1, "Joyko"));
    }

    // 1. Kasus Normal: Perhitungan polimorfik harga jual antara BukuCetak dan AlatTulis
    @Test
    void testPolimorfismeHargaJualProduk() {
        Produk buku = new BukuCetak("BK02", "Struktur Data", 80000, 10, "Rinaldi Munir");
        Produk atk = new AlatTulis("AT02", "Penghapus", 5000, 10, "Faber-Castell");

        assertTrue(buku.hitungHargaJual() > 0);
        assertTrue(atk.hitungHargaJual() > 0);
        assertNotEquals(buku.getJenisProduk(), atk.getJenisProduk());
    }

    // 2. Kasus Normal: Total belanja gabungan dari beberapa item transaksi
    @Test
    void testHitungTotalBelanjaMultiItem() {
        Produk buku = new BukuCetak("BK01", "Pemrograman Java", 100000, 5, "Budi Raharjo");
        Produk atk = new AlatTulis("AT01", "Pulpen Gel", 10000, 10, "Joyko");

        Transaksi trx = new Transaksi("INV-TEST-01", pelanggan);
        trx.tambahItem(new DetailTransaksi(buku, 2));
        trx.tambahItem(new DetailTransaksi(atk, 3));

        double ekspektasi = (buku.hitungHargaJual() * 2) + (atk.hitungHargaJual() * 3);
        assertEquals(ekspektasi, trx.hitungTotalBelanja(), 0.001);
    }

    // 3. Nilai Batas 1 (Boundary Upper): Jumlah beli tepat sama dengan sisa stok (5 dari 5)
    @Test
    void testNilaiBatasPembelianHabiskanSeluruhStok() throws KasirException {
        Transaksi trx = new Transaksi("INV-TEST-02", pelanggan);
        service.prosesItemTransaksi(trx, "BK01", 5);

        assertEquals(1, trx.getDaftarItem().size());
        assertTrue(trx.hitungTotalBelanja() > 0);
    }

    // 4. Nilai Batas 2 (Boundary Lower): Pembelian minimum 1 unit pada produk berstok 1
    @Test
    void testNilaiBatasMinimalSatuUnit() throws KasirException {
        Transaksi trx = new Transaksi("INV-TEST-03", pelanggan);
        service.prosesItemTransaksi(trx, "AT01", 1);

        assertEquals(1, trx.getDaftarItem().size());
        assertTrue(trx.hitungTotalBelanja() > 0);
    }

    // 5. Keadaan Gagal (Failure State): Melebihi stok yang tersedia memicu StokTidakCukupException
    @Test
    void testKeadaanGagalStokTidakCukup() {
        Transaksi trx = new Transaksi("INV-TEST-04", pelanggan);
        assertThrows(StokTidakCukupException.class, () -> {
            service.prosesItemTransaksi(trx, "BK01", 6);
        });
    }
}