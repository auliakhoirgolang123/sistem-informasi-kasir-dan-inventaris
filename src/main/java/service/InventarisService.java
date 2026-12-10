// [Bantuan AI]: Pembuatan kelas InventarisService menggunakan Map, List, dan ekspresi Lambda
// [Tujuan]: Memenuhi syarat Generic & Collection (List, Map, sorting/filtering) serta melempar custom exception
package service;

import exception.InputTidakValidException;
import exception.ProdukTidakDitemukanException;
import exception.StokTidakCukupException;
import model.DetailTransaksi;
import model.Produk;
import model.Transaksi;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class InventarisService {
    // Map dengan parameter tipe spesifik: Kunci = kodeProduk (String), Isi = objek Produk
    private Map<String, Produk> katalogProduk = new HashMap<>();
    
    /**
     * Mendaftarkan objek produk baru ke dalam katalog inventaris di memori.
     *
     * @param produk objek turunan {@link Produk} ({@code BukuCetak} atau {@code AlatTulis})
     */
    // 1. Menambah barang ke inventaris dengan validasi
    public void tambahProduk(Produk produk) throws InputTidakValidException {
        if (produk.getHargaDasar() <= 0 || produk.getStok() < 0) {
            throw new InputTidakValidException("Harga harus lebih dari 0 dan stok tidak boleh negatif");
        }
        katalogProduk.put(produk.getKodeProduk(), produk);
    }

    // 2. Mencari barang berdasarkan kode menggunakan Map
    public Produk cariProduk(String kodeProduk) throws ProdukTidakDitemukanException {
        Produk p = katalogProduk.get(kodeProduk);
        if (p == null) {
            throw new ProdukTidakDitemukanException(kodeProduk);
        }
        return p;
    }

    // 3. Mengurutkan semua produk dari harga jual termurah ke termahal (Comparator + Lambda)
    public List<Produk> getProdukUrutHargaTermurah() {
        List<Produk> daftar = new ArrayList<>(katalogProduk.values());
        daftar.sort(Comparator.comparingDouble(p -> p.hitungHargaJual()));
        return daftar;
    }

    // 4. Menyaring produk yang stoknya menipis (< 5) memakai Lambda (Stream filter)
    public List<Produk> getProdukStokMenipis() {
        return katalogProduk.values().stream()
                .filter(p -> p.getStok() < 5)
                .collect(Collectors.toList());
    }
    
    
    /**
    * Memvalidasi ketersediaan stok produk lalu menambahkannya sebagai item ke transaksi.
    *
    * @param transaksi  objek {@link Transaksi} aktif yang sedang diproses
    * @param kodeProduk kode unik produk yang dibeli
    * @param jumlah     kuantitas unit yang diminta pembeli
    * @throws KasirException jika kode produk tidak ditemukan atau stok tidak mencukupi
    */
    // 5. Memproses pembelian 1 item pada transaksi (cek stok + kurangi stok)
    public void prosesItemTransaksi(Transaksi transaksi, String kodeProduk, int jumlahBeli)
            throws ProdukTidakDitemukanException, InputTidakValidException, StokTidakCukupException {
        if (jumlahBeli <= 0) {
            throw new InputTidakValidException("Jumlah beli minimal 1 unit");
        }

        Produk produk = cariProduk(kodeProduk);
        if (produk.getStok() < jumlahBeli) {
            throw new StokTidakCukupException(produk.getNama(), produk.getStok());
        }

        produk.kurangiStok(jumlahBeli);
        transaksi.tambahItem(new DetailTransaksi(produk, jumlahBeli));
    }
}