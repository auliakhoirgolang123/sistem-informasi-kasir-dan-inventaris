// [Bantuan AI]: Pembuatan kelas domain Pelanggan
// [Tujuan]: Melengkapi entitas domain yang berelasi asosiasi dengan kelas Transaksi
package model;

public class Pelanggan {
    private String idPelanggan;
    private String nama;
    private boolean member; // true jika punya kartu member, false jika pembeli biasa

    public Pelanggan(String idPelanggan, String nama, boolean member) {
        this.idPelanggan = idPelanggan;
        this.nama = nama;
        this.member = member;
    }

    public String getIdPelanggan() { return idPelanggan; }
    public String getNama() { return nama; }
    public boolean isMember() { return member; }
}