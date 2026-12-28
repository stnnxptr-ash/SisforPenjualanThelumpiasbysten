package sistempenjualan;

import java.awt.*;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class FormPenjualan extends JFrame {
    private static final Color NAVY = new Color(31, 54, 67);
    private static final Color INK = new Color(40, 53, 61);
    private static final Color MUTED = new Color(117, 130, 137);
    private static final Color ORANGE = new Color(230, 126, 55);
    private static final Color CANVAS = new Color(246, 248, 249);
    private static final Color BORDER = new Color(226, 232, 235);
    private static final Color GREEN = new Color(52, 112, 91);
    private static final Color RED = new Color(185, 76, 69);

    static {
        Font base = new Font("Segoe UI", Font.PLAIN, 13);
        UIManager.put("Label.font", base);
        UIManager.put("Button.font", base.deriveFont(Font.BOLD));
        UIManager.put("TextField.font", base);
        UIManager.put("ComboBox.font", base);
        UIManager.put("Table.font", base);
        UIManager.put("TableHeader.font", base.deriveFont(Font.BOLD));
    }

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
    private final JLabel lblJumlahData = new JLabel("0 transaksi");

    private final DefaultTableModel model =
            new DefaultTableModel(new String[]{"Kode transaksi", "Nama pembeli", "Varian", "Paket", "Jumlah", "Total harga"}, 0) {
                @Override
                public boolean isCellEditable(int r, int c) { return false; }
            };
    private final JTable tabel = new JTable(model);
    private final PenjualanDAO dao = new PenjualanDAO();

    private interface Aksi { void run() throws SQLException; }

    public FormPenjualan() {
        super("Penjualan | The Lumpia's by Sten");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1020, 650));
        setSize(1180, 760);
        setLocationRelativeTo(null);

        JPanel halaman = new JPanel(new BorderLayout());
        halaman.setBackground(CANVAS);
        halaman.add(buatHeader(), BorderLayout.NORTH);
        halaman.add(buatKonten(), BorderLayout.CENTER);
        setContentPane(halaman);

        coba(this::tampilkan);
    }

    private JComponent buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(18, 28, 18, 28));

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("THE LUMPIA'S BY STEN  /  SISTEM PENJUALAN");
        brand.setForeground(new Color(255, 201, 151));
        brand.setFont(brand.getFont().deriveFont(Font.BOLD, 11f));
        JLabel judul = new JLabel("Kelola penjualan");
        judul.setForeground(Color.WHITE);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 25f));
        JLabel subjudul = new JLabel("Catat pesanan dan lihat transaksi dengan lebih mudah.");
        subjudul.setForeground(new Color(207, 218, 221));
        subjudul.setFont(subjudul.getFont().deriveFont(13f));

        teks.add(brand);
        teks.add(Box.createVerticalStrut(5));
        teks.add(judul);
        teks.add(Box.createVerticalStrut(3));
        teks.add(subjudul);

        JLabel badge = new JLabel("PANEL PENJUALAN");
        badge.setOpaque(true);
        badge.setBackground(new Color(48, 76, 87));
        badge.setForeground(new Color(239, 245, 245));
        badge.setFont(badge.getFont().deriveFont(Font.BOLD, 10f));
        badge.setBorder(new CompoundBorder(new LineBorder(new Color(76, 101, 111)),
                new EmptyBorder(9, 12, 9, 12)));

        header.add(teks, BorderLayout.CENTER);
        header.add(badge, BorderLayout.EAST);
        JPanel aksen = new JPanel();
        aksen.setBackground(ORANGE);
        aksen.setPreferredSize(new Dimension(1, 4));
        JPanel pembungkus = new JPanel(new BorderLayout());
        pembungkus.add(header, BorderLayout.CENTER);
        pembungkus.add(aksen, BorderLayout.SOUTH);
        return pembungkus;
    }

    private JComponent buatKonten() {
        JPanel konten = new JPanel(new BorderLayout(16, 0));
        konten.setBackground(CANVAS);
        konten.setBorder(new EmptyBorder(20, 22, 22, 22));

        JPanel formCard = buatKartuForm();
        formCard.setPreferredSize(new Dimension(330, 10));
        konten.add(formCard, BorderLayout.WEST);
        konten.add(buatKartuTabel(), BorderLayout.CENTER);
        return konten;
    }

    private JPanel buatKartuForm() {
        JPanel kartu = kartu();
        kartu.setLayout(new BorderLayout(0, 12));

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.add(judulKartu("Data transaksi", "Isi detail pesanan di bawah ini."));
        isi.add(Box.createVerticalStrut(12));

        styleInput(txtKode);
        styleInput(txtNama);
        styleInput(txtJumlah);
        styleInput(txtTotal);
        styleCombo(cbVarian);
        styleCombo(cbPaket);

        tambahField(isi, "Kode transaksi", txtKode);
        tambahField(isi, "Nama pembeli", txtNama);
        tambahField(isi, "Varian rasa", cbVarian);
        tambahField(isi, "Paket", cbPaket);
        tambahField(isi, "Jumlah (pcs)", txtJumlah);
        tambahField(isi, "Total harga (Rp)", txtTotal);

        JPanel aksi = new JPanel(new GridLayout(2, 2, 8, 8));
        aksi.setOpaque(false);
        aksi.add(buatTombol("Simpan", GREEN, Color.WHITE, new Color(43, 96, 77), () -> {
            Penjualan p = ambilData();
            if (p == null) return;
            dao.simpan(p);
            selesai("Data penjualan berhasil disimpan.");
        }));
        aksi.add(buatTombol("Ubah", NAVY, Color.WHITE, new Color(24, 43, 54), () -> {
            if (!dipilih()) return;
            Penjualan p = ambilData();
            if (p == null) return;
            dao.ubah(p);
            selesai("Data penjualan berhasil diubah.");
        }));
        aksi.add(buatTombol("Hapus", new Color(255, 246, 244), RED, new Color(249, 232, 229), () -> {
            if (!dipilih()) return;
            int jawab = JOptionPane.showConfirmDialog(this, "Hapus data transaksi ini?",
                    "Konfirmasi hapus", JOptionPane.YES_NO_OPTION);
            if (jawab != JOptionPane.YES_OPTION) return;
            dao.hapus(txtKode.getText().trim());
            selesai("Data penjualan berhasil dihapus.");
        }));
        aksi.add(buatTombol("Bersihkan", Color.WHITE, INK, new Color(242, 245, 246), () -> {
            bersihkan();
            tampilkan();
        }));

        kartu.add(isi, BorderLayout.CENTER);
        kartu.add(aksi, BorderLayout.SOUTH);
        return kartu;
    }

    private JPanel buatKartuTabel() {
        JPanel kartu = kartu();
        kartu.setLayout(new BorderLayout(0, 16));

        JPanel bagianAtas = new JPanel(new BorderLayout(12, 12));
        bagianAtas.setOpaque(false);
        bagianAtas.add(judulKartu("Daftar transaksi", "Cari dan pilih transaksi untuk melihat atau mengubah detail."), BorderLayout.NORTH);

        JPanel barCari = new JPanel(new BorderLayout(8, 0));
        barCari.setOpaque(false);
        txtCari.setToolTipText("Cari kode transaksi, nama pembeli, atau varian");
        styleInput(txtCari);
        txtCari.setPreferredSize(new Dimension(280, 39));
        JButton tombolCari = buatTombol("Cari", ORANGE, Color.WHITE, new Color(210, 108, 40), this::tampilkan);
        tombolCari.setPreferredSize(new Dimension(92, 39));
        txtCari.addActionListener(e -> coba(this::tampilkan));
        barCari.add(txtCari, BorderLayout.CENTER);
        barCari.add(tombolCari, BorderLayout.EAST);
        bagianAtas.add(barCari, BorderLayout.SOUTH);

        siapkanTabel();
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(new LineBorder(BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        JLabel petunjuk = new JLabel("Pilih satu baris untuk memuat data transaksi.");
        petunjuk.setForeground(MUTED);
        petunjuk.setFont(petunjuk.getFont().deriveFont(11f));
        lblJumlahData.setForeground(MUTED);
        lblJumlahData.setFont(lblJumlahData.getFont().deriveFont(Font.BOLD, 11f));
        bawah.add(petunjuk, BorderLayout.WEST);
        bawah.add(lblJumlahData, BorderLayout.EAST);

        kartu.add(bagianAtas, BorderLayout.NORTH);
        kartu.add(scroll, BorderLayout.CENTER);
        kartu.add(bawah, BorderLayout.SOUTH);
        return kartu;
    }

    private void siapkanTabel() {
        tabel.setFillsViewportHeight(true);
        tabel.setRowHeight(38);
        tabel.setShowVerticalLines(false);
        tabel.setShowHorizontalLines(true);
        tabel.setGridColor(new Color(238, 241, 243));
        tabel.setIntercellSpacing(new Dimension(0, 1));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setSelectionBackground(new Color(255, 239, 224));
        tabel.setSelectionForeground(INK);
        tabel.setForeground(INK);
        tabel.setBackground(Color.WHITE);
        tabel.setFillsViewportHeight(true);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.getTableHeader().setPreferredSize(new Dimension(1, 42));
        tabel.getTableHeader().setBackground(new Color(242, 245, 246));
        tabel.getTableHeader().setForeground(NAVY);
        tabel.getTableHeader().setBorder(new LineBorder(BORDER));
        tabel.setDefaultRenderer(Object.class, new RendererTabel(false));
        tabel.getColumnModel().getColumn(5).setCellRenderer(new RendererTabel(true));
        tabel.getColumnModel().getColumn(0).setPreferredWidth(115);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(150);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(170);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(160);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(72);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(130);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int baris = tabel.getSelectedRow();
            if (baris < 0) return;
            txtKode.setText(model.getValueAt(baris, 0).toString());
            txtNama.setText(model.getValueAt(baris, 1).toString());
            cbVarian.setSelectedItem(model.getValueAt(baris, 2).toString());
            cbPaket.setSelectedItem(model.getValueAt(baris, 3).toString());
            txtJumlah.setText(model.getValueAt(baris, 4).toString());
            txtTotal.setText(model.getValueAt(baris, 5).toString());
            txtKode.setEditable(false);
        });
    }

    private JPanel kartu() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(new CompoundBorder(new LineBorder(BORDER), new EmptyBorder(18, 18, 18, 18)));
        return panel;
    }

    private JPanel judulKartu(String judul, String deskripsi) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel labelJudul = new JLabel(judul);
        labelJudul.setForeground(INK);
        labelJudul.setFont(labelJudul.getFont().deriveFont(Font.BOLD, 17f));
        JLabel labelDeskripsi = new JLabel(deskripsi);
        labelDeskripsi.setForeground(MUTED);
        labelDeskripsi.setFont(labelDeskripsi.getFont().deriveFont(11.5f));
        panel.add(labelJudul);
        panel.add(Box.createVerticalStrut(4));
        panel.add(labelDeskripsi);
        return panel;
    }

    private void tambahField(JPanel panel, String label, JComponent komponen) {
        JLabel teks = new JLabel(label);
        teks.setForeground(new Color(76, 91, 99));
        teks.setFont(teks.getFont().deriveFont(Font.BOLD, 11.5f));
        teks.setAlignmentX(Component.LEFT_ALIGNMENT);
        komponen.setAlignmentX(Component.LEFT_ALIGNMENT);
        komponen.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        panel.add(teks);
        panel.add(Box.createVerticalStrut(4));
        panel.add(komponen);
        panel.add(Box.createVerticalStrut(8));
    }

    private void styleInput(JTextField field) {
        field.setForeground(INK);
        field.setCaretColor(ORANGE);
        field.setBorder(new CompoundBorder(new LineBorder(BORDER), new EmptyBorder(8, 10, 8, 10)));
        field.setPreferredSize(new Dimension(180, 36));
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setForeground(INK);
        combo.setBackground(Color.WHITE);
        combo.setBorder(new LineBorder(BORDER));
        combo.setPreferredSize(new Dimension(180, 36));
    }

    private JButton buatTombol(String teks, Color latar, Color depan, Color hover, Aksi aksi) {
        JButton tombol = new JButton(teks);
        tombol.setForeground(depan);
        tombol.setBackground(latar);
        tombol.setBorder(new CompoundBorder(new LineBorder(
                latar.equals(Color.WHITE) ? BORDER : latar, 1, true), new EmptyBorder(9, 10, 9, 10)));
        tombol.setFocusPainted(false);
        tombol.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tombol.setOpaque(true);
        tombol.addActionListener(e -> coba(aksi));
        tombol.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) { tombol.setBackground(hover); }
            @Override public void mouseExited(java.awt.event.MouseEvent e) { tombol.setBackground(latar); }
        });
        return tombol;
    }

    private void coba(Aksi aksi) {
        try {
            aksi.run();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Kesalahan database: " + ex.getMessage(),
                    "Terjadi kesalahan", JOptionPane.ERROR_MESSAGE);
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
            JOptionPane.showMessageDialog(this, "Semua isian wajib diisi.", "Data belum lengkap", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        try {
            int jumlah = Integer.parseInt(strJumlah);
            int total = Integer.parseInt(strTotal);
            if (jumlah <= 0 || total <= 0) {
                JOptionPane.showMessageDialog(this, "Jumlah dan total harga harus lebih dari 0.",
                        "Periksa kembali data", JOptionPane.WARNING_MESSAGE);
                return null;
            }
            return new Penjualan(kode, nama, varian, paket, jumlah, total);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah dan total harga harus berupa angka.",
                    "Format angka tidak sesuai", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    private boolean dipilih() {
        if (tabel.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi dari tabel terlebih dahulu.",
                    "Transaksi belum dipilih", JOptionPane.INFORMATION_MESSAGE);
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
        lblJumlahData.setText(model.getRowCount() + " transaksi");
    }

    private void selesai(String pesan) throws SQLException {
        JOptionPane.showMessageDialog(this, pesan, "Berhasil", JOptionPane.INFORMATION_MESSAGE);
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

    private static class RendererTabel extends DefaultTableCellRenderer {
        private final NumberFormat rupiah = NumberFormat.getNumberInstance(new Locale("id", "ID"));
        private final boolean formatRupiah;

        private RendererTabel(boolean formatRupiah) {
            this.formatRupiah = formatRupiah;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            setBorder(new EmptyBorder(0, 10, 0, 10));
            if (!selected) setBackground(row % 2 == 0 ? Color.WHITE : new Color(250, 251, 252));
            if (formatRupiah && value instanceof Number angka) {
                setText("Rp " + rupiah.format(angka.longValue()));
            }
            if (column == 4) setHorizontalAlignment(SwingConstants.CENTER);
            else if (column == 5) setHorizontalAlignment(SwingConstants.RIGHT);
            else setHorizontalAlignment(SwingConstants.LEFT);
            return this;
        }

    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormPenjualan().setVisible(true));
    }
}
