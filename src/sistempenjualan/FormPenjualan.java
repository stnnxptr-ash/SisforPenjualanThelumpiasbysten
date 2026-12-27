package sistempenjualan;

import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FormPenjualan extends JFrame {
    private final JTextField txtKode = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JComboBox<String> cbVarian = new JComboBox<>(new String[]{
            "Beef Cheese Burger",
            "Bolognese Makaroni",
            "Sosis Pedas",
            "Bakso Pedas",
            "Ayam Suwir Pedas"
    });
    private final JComboBox<String> cbPaket = new JComboBox<>(new String[]{
            "Paket Hemat (3 pcs)",
            "Paket Cukup (6 pcs)",
            "Paket Puas (10 pcs)"
    });
    private final JTextField txtJumlah = new JTextField();
    private final JTextField txtTotal = new JTextField();
    private final JTextField txtCari = new JTextField();

    private final DefaultTableModel model =
            new DefaultTableModel(new String[]{"Kode", "Pembeli", "Varian", "Paket", "Jumlah", "Total Harga"}, 0) {
                @Override
                public boolean isCellEditable(int r, int c) { return false; }
            };
    private final JTable tabel = new JTable(model);
    private final PenjualanDAO dao = new PenjualanDAO();

    private interface Aksi { void run() throws SQLException; }

    public FormPenjualan() {
        super("Sistem Penjualan - The Lumpia's by Sten");

        JPanel input = new JPanel(new GridLayout(7, 2, 5, 5));
        input.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        input.add(new JLabel("Kode Transaksi")); input.add(txtKode);
        input.add(new JLabel("Nama Pembeli"));   input.add(txtNama);
        input.add(new JLabel("Varian Rasa"));    input.add(cbVarian);
        input.add(new JLabel("Paket"));          input.add(cbPaket);
        input.add(new JLabel("Jumlah"));         input.add(txtJumlah);
        input.add(new JLabel("Total Harga"));    input.add(txtTotal);
        input.add(new JLabel("Cari Kode/Nama/Varian")); input.add(txtCari);

        JPanel tombol = new JPanel();
        tombol(tombol, "Simpan", () -> {
            Penjualan p = ambilData();
            if (p == null) return;
            dao.simpan(p);
            selesai("Data penjualan disimpan");
        });
        tombol(tombol, "Ubah", () -> {
            if (!dipilih()) return;
            Penjualan p = ambilData();
            if (p == null) return;
            dao.ubah(p);
            selesai("Data penjualan diubah");
        });
        tombol(tombol, "Hapus", () -> {
            if (!dipilih()) return;
            int jawab = JOptionPane.showConfirmDialog(this, "Hapus data transaksi ini?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (jawab != JOptionPane.YES_OPTION) return;
            dao.hapus(txtKode.getText().trim());
            selesai("Data penjualan dihapus");
        });
        tombol(tombol, "Cari", this::tampilkan);
        tombol(tombol, "Bersih", () -> { bersihkan(); tampilkan(); });

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            int b = tabel.getSelectedRow();
            if (b < 0) return;
            txtKode.setText(model.getValueAt(b, 0).toString());
            txtNama.setText(model.getValueAt(b, 1).toString());
            cbVarian.setSelectedItem(model.getValueAt(b, 2).toString());
            cbPaket.setSelectedItem(model.getValueAt(b, 3).toString());
            txtJumlah.setText(model.getValueAt(b, 4).toString());
            txtTotal.setText(model.getValueAt(b, 5).toString());
            txtKode.setEditable(false); // primary key tidak diubah
        });

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(input, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);
        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        setSize(750, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        coba(this::tampilkan);
    }

    private void tombol(JPanel panel, String teks, Aksi aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> coba(aksi));
        panel.add(b);
    }

    private void coba(Aksi aksi) {
        try {
            aksi.run();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Kesalahan database: " + ex.getMessage());
        }
    }

    private Penjualan ambilData() {
        String kode = txtKode.getText().trim();
        String nama = txtNama.getText().trim();
        String varian = String.valueOf(cbVarian.getSelectedItem());
        String paket = String.valueOf(cbPaket.getSelectedItem());
        String strJumlah = txtJumlah.getText().trim();
        String strTotal = txtTotal.getText().trim();

        if (kode.isEmpty() || nama.isEmpty() || strJumlah.isEmpty() || strTotal.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua isian wajib diisi");
            return null;
        }
        try {
            int jumlah = Integer.parseInt(strJumlah);
            int total = Integer.parseInt(strTotal);
            if (jumlah <= 0 || total <= 0) {
                JOptionPane.showMessageDialog(this, "Jumlah dan Total Harga harus lebih dari 0");
                return null;
            }
            return new Penjualan(kode, nama, varian, paket, jumlah, total);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah dan Total Harga harus berupa angka");
            return null;
        }
    }

    private boolean dipilih() {
        if (tabel.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel dahulu");
            return false;
        }
        return true;
    }

    private void tampilkan() throws SQLException {
        model.setRowCount(0);
        for (Penjualan p : dao.cari(txtCari.getText().trim())) {
            model.addRow(new Object[]{
                    p.getKodeTransaksi(),
                    p.getNamaPembeli(),
                    p.getVarian(),
                    p.getPaket(),
                    p.getJumlah(),
                    p.getTotalHarga()
            });
        }
    }

    private void selesai(String pesan) throws SQLException {
        JOptionPane.showMessageDialog(this, pesan);
        bersihkan();
        tampilkan();
    }

    private void bersihkan() {
        tabel.clearSelection();
        txtKode.setText("");
        txtNama.setText("");
        cbVarian.setSelectedIndex(0);
        cbPaket.setSelectedIndex(0);
        txtJumlah.setText("");
        txtTotal.setText("");
        txtCari.setText("");
        txtKode.setEditable(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormPenjualan().setVisible(true));
    }
}
