package GUI;

public class Peminjaman {

    public String nama;
    public double jumlah;
    public int tenor;
    public int lama;
    public double total;
    public double cicilan;

    public Peminjaman(String nama, double jumlah, int tenor, int lama) {
        this.nama = nama;
        this.jumlah = jumlah;
        this.tenor = tenor;
        this.lama = lama;

        // tanpa bunga
        this.total = jumlah;
        this.cicilan = total / tenor;
    }
}
