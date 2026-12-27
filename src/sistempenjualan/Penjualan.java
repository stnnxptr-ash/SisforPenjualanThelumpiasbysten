package sistempenjualan;

public class Penjualan {
    private final String kodeTransaksi;
    private final String namaPembeli;
    private final String varian;
    private final String paket;
    private final int jumlah;
    private final int totalHarga;

    public Penjualan(String kodeTransaksi, String namaPembeli, String varian,
                     String paket, int jumlah, int totalHarga) {
        this.kodeTransaksi = kodeTransaksi;
        this.namaPembeli = namaPembeli;
        this.varian = varian;
        this.paket = paket;
        this.jumlah = jumlah;
        this.totalHarga = totalHarga;
    }

    public String getKodeTransaksi() { return kodeTransaksi; }
    public String getNamaPembeli() { return namaPembeli; }
    public String getVarian() { return varian; }
    public String getPaket() { return paket; }
    public int getJumlah() { return jumlah; }
    public int getTotalHarga() { return totalHarga; }
}
