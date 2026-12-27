package sistempenjualan;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PenjualanDAO {

    public void simpan(Penjualan p) throws SQLException {
        String sql = "INSERT INTO penjualan (kode_transaksi, nama_pembeli, varian, paket, jumlah, total_harga) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getKodeTransaksi());
            ps.setString(2, p.getNamaPembeli());
            ps.setString(3, p.getVarian());
            ps.setString(4, p.getPaket());
            ps.setInt(5, p.getJumlah());
            ps.setInt(6, p.getTotalHarga());
            ps.executeUpdate();
        }
    }

    public void ubah(Penjualan p) throws SQLException {
        String sql = "UPDATE penjualan SET nama_pembeli = ?, varian = ?, paket = ?, jumlah = ?, total_harga = ? "
                + "WHERE kode_transaksi = ?";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNamaPembeli());
            ps.setString(2, p.getVarian());
            ps.setString(3, p.getPaket());
            ps.setInt(4, p.getJumlah());
            ps.setInt(5, p.getTotalHarga());
            ps.setString(6, p.getKodeTransaksi());
            ps.executeUpdate();
        }
    }

    public void hapus(String kodeTransaksi) throws SQLException {
        String sql = "DELETE FROM penjualan WHERE kode_transaksi = ?";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kodeTransaksi);
            ps.executeUpdate();
        }
    }

    public List<Penjualan> cari(String kata) throws SQLException {
        List<Penjualan> daftar = new ArrayList<>();
        String sql = "SELECT * FROM penjualan "
                + "WHERE kode_transaksi LIKE ? OR nama_pembeli LIKE ? OR varian LIKE ? "
                + "ORDER BY kode_transaksi";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String pola = "%" + kata + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new Penjualan(
                            rs.getString("kode_transaksi"),
                            rs.getString("nama_pembeli"),
                            rs.getString("varian"),
                            rs.getString("paket"),
                            rs.getInt("jumlah"),
                            rs.getInt("total_harga")
                    ));
                }
            }
        }
        return daftar;
    }
}
