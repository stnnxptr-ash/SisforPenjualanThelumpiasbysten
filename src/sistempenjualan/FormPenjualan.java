package sistempenjualan;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class FormPenjualan extends JFrame {
    private static final Color BRAND_RED = new Color(0xB82925);
    private static final Color CANVAS = new Color(0xF5EDE0);
    private static final Color SURFACE = new Color(0xFFFFFF);
    private static final Color ESPRESSO = new Color(0x3B2314);
    private static final Color TAUPE = new Color(0x6E5B4F);
    private static final Color DANGER = new Color(0x8E1E1A);
    private static final Color BORDER = new Color(0xE2D4C3);
    private static final Color ALT_ROW = new Color(0xFAF5EE);
    private static final Color SELECTED_ROW = new Color(0xF2D7D0);
    private static final Color GRID = new Color(0xEFE5D8);
    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");
    private static final String FONT_FAMILY = pilihFont();

    static {
        Font normal = new Font(FONT_FAMILY, Font.PLAIN, 13);
        UIManager.put("Label.font", normal);
        UIManager.put("Button.font", new Font(FONT_FAMILY, Font.BOLD, 12));
        UIManager.put("TextField.font", normal);
        UIManager.put("ComboBox.font", normal);
        UIManager.put("Table.font", normal);
        UIManager.put("TableHeader.font", new Font(FONT_FAMILY, Font.BOLD, 12));
        UIManager.put("OptionPane.messageFont", normal);
        UIManager.put("OptionPane.buttonFont", new Font(FONT_FAMILY, Font.BOLD, 12));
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
    private final PlaceholderTextField txtCari = new PlaceholderTextField("Cari kode, nama, atau varian");

    private final JLabel lblTotalTransaksi = new JLabel("0 Transaksi");
    private final JLabel lblTotalUnit = new JLabel("0 pcs");
    private final JLabel lblTotalOmzet = new JLabel("Rp 0");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Kode", "Pembeli", "Varian", "Paket", "Jumlah", "Total Harga"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final PenjualanDAO dao = new PenjualanDAO();

    @FunctionalInterface
    private interface Aksi {
        void jalankan() throws java.sql.SQLException;
    }

    public FormPenjualan() {
        super("The Lumpia's by Sten | Sistem Pencatatan Penjualan");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 610));
        setSize(980, 650);
        setLocationRelativeTo(null);

        JPanel halaman = new JPanel(new BorderLayout());
        halaman.setBackground(CANVAS);
        halaman.add(buatHeader(), BorderLayout.NORTH);
        halaman.add(buatKonten(), BorderLayout.CENTER);
        setContentPane(halaman);

        coba(this::tampilkan);
    }

    private JComponent buatHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(BRAND_RED);
        header.setBorder(new EmptyBorder(15, 22, 15, 22));

        JPanel identitas = new JPanel(new BorderLayout(12, 0));
        identitas.setOpaque(false);
        JLabel logo = buatLogo();
        if (logo != null) identitas.add(logo, BorderLayout.WEST);

        JPanel judulBox = new JPanel();
        judulBox.setOpaque(false);
        judulBox.setLayout(new BoxLayout(judulBox, BoxLayout.Y_AXIS));
        JLabel judul = new JLabel("THE LUMPIA'S BY STEN");
        judul.setForeground(CANVAS);
        judul.setFont(font(Font.BOLD, 21));
        JLabel subjudul = new JLabel("Sistem Pencatatan Penjualan");
        subjudul.setForeground(new Color(0xF0DCD0));
        subjudul.setFont(font(Font.PLAIN, 12));
        judulBox.add(judul);
        judulBox.add(Box.createVerticalStrut(3));
        judulBox.add(subjudul);
        identitas.add(judulBox, BorderLayout.CENTER);

        JPanel tanggal = new JPanel();
        tanggal.setOpaque(true);
        tanggal.setBackground(new Color(0xA92320));
        tanggal.setBorder(new CompoundBorder(new LineBorder(new Color(0xD36B65), 1, true),
                new EmptyBorder(7, 12, 7, 12)));
        tanggal.setLayout(new BoxLayout(tanggal, BoxLayout.Y_AXIS));
        JLabel labelHariIni = new JLabel("HARI INI");
        labelHariIni.setForeground(new Color(0xF0DCD0));
        labelHariIni.setFont(font(Font.BOLD, 9));
        labelHariIni.setAlignmentX(Component.RIGHT_ALIGNMENT);
        String hariIni = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID")));
        JLabel labelTanggal = new JLabel(hariIni);
        labelTanggal.setForeground(CANVAS);
        labelTanggal.setFont(font(Font.BOLD, 12));
        labelTanggal.setAlignmentX(Component.RIGHT_ALIGNMENT);
        tanggal.add(labelHariIni);
        tanggal.add(Box.createVerticalStrut(2));
        tanggal.add(labelTanggal);

        header.add(identitas, BorderLayout.CENTER);
        header.add(tanggal, BorderLayout.EAST);
        return header;
    }

    private JLabel buatLogo() {
        File fileLogo = new File("logo_the_lumpias_by_sten.png");
        if (!fileLogo.isFile()) return null;
        try {
            java.awt.image.BufferedImage gambar = ImageIO.read(fileLogo);
            if (gambar == null) return null;
            Image scaled = gambar.getScaledInstance(46, 46, Image.SCALE_SMOOTH);
            JLabel logo = new JLabel(new ImageIcon(scaled));
            logo.setPreferredSize(new Dimension(46, 46));
            return logo;
        } catch (IOException ignored) {
            return null;
        }
    }

    private JComponent buatKonten() {
        JPanel konten = new JPanel(new BorderLayout(0, 9));
        konten.setBackground(CANVAS);
        konten.setBorder(new EmptyBorder(12, 16, 12, 16));
        konten.add(buatKartuForm(), BorderLayout.NORTH);
        konten.add(buatKartuTabel(), BorderLayout.CENTER);
        konten.add(buatRingkasan(), BorderLayout.SOUTH);
        return konten;
    }

    private JPanel buatKartuForm() {
        JPanel kartu = kartu(12, 14, 12, 14);
        kartu.setLayout(new BorderLayout(0, 9));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JLabel judul = new JLabel("Detail Pesanan");
        judul.setForeground(ESPRESSO);
        judul.setFont(font(Font.BOLD, 15));
        JLabel petunjuk = new JLabel("Lengkapi informasi transaksi");
        petunjuk.setForeground(TAUPE);
        petunjuk.setFont(font(Font.PLAIN, 11));
        heading.add(judul, BorderLayout.WEST);
        heading.add(petunjuk, BorderLayout.EAST);

        styleTextField(txtKode);
        styleTextField(txtNama);
        styleTextField(txtJumlah);
        styleTextField(txtTotal);
        styleComboBox(cbVarian);
        styleComboBox(cbPaket);

        JPanel fields = new JPanel(new GridLayout(3, 2, 14, 7));
        fields.setOpaque(false);
        fields.add(buatField("Kode Transaksi", txtKode));
        fields.add(buatField("Nama Pembeli", txtNama));
        fields.add(buatField("Varian Rasa", cbVarian));
        fields.add(buatField("Paket", cbPaket));
        fields.add(buatField("Jumlah", txtJumlah));
        fields.add(buatField("Total Harga (Rp)", txtTotal));

        JPanel actions = new JPanel(new GridLayout(1, 4, 8, 0));
        actions.setOpaque(false);
        actions.add(buatTombol("Simpan", BRAND_RED, CANVAS, () -> {
            Penjualan penjualan = ambilData();
            if (penjualan == null) return;
            dao.simpan(penjualan);
            selesai("Data penjualan berhasil disimpan.");
        }));
        actions.add(buatTombol("Ubah", ESPRESSO, Color.WHITE, () -> {
            if (!dipilih()) return;
            Penjualan penjualan = ambilData();
            if (penjualan == null) return;
            dao.ubah(penjualan);
            selesai("Data penjualan berhasil diubah.");
        }));
        actions.add(buatTombol("Hapus", DANGER, Color.WHITE, () -> {
            if (!dipilih()) return;
            int jawaban = JOptionPane.showConfirmDialog(this, "Hapus data transaksi ini?",
                    "Konfirmasi hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (jawaban != JOptionPane.YES_OPTION) return;
            dao.hapus(txtKode.getText().trim());
            selesai("Data penjualan berhasil dihapus.");
        }));
        actions.add(buatTombol("Bersih", TAUPE, Color.WHITE, () -> {
            bersihkan();
            tampilkan();
        }));

        kartu.add(heading, BorderLayout.NORTH);
        kartu.add(fields, BorderLayout.CENTER);
        kartu.add(actions, BorderLayout.SOUTH);
        return kartu;
    }

    private JPanel buatField(String label, JComponent input) {
        JPanel field = new JPanel();
        field.setOpaque(false);
        field.setLayout(new BoxLayout(field, BoxLayout.Y_AXIS));
        JLabel teks = new JLabel(label);
        teks.setForeground(TAUPE);
        teks.setFont(font(Font.BOLD, 11));
        teks.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        field.add(teks);
        field.add(Box.createVerticalStrut(4));
        field.add(input);
        return field;
    }

    private JPanel buatKartuTabel() {
        JPanel kartu = kartu(10, 14, 12, 14);
        kartu.setLayout(new BorderLayout(0, 8));

        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        JLabel judul = new JLabel("Riwayat Transaksi");
        judul.setForeground(ESPRESSO);
        judul.setFont(font(Font.BOLD, 15));
        toolbar.add(judul, BorderLayout.WEST);

        JPanel pencarian = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        pencarian.setOpaque(false);
        styleTextField(txtCari);
        txtCari.setPreferredSize(new Dimension(215, 34));
        txtCari.setToolTipText("Cari berdasarkan kode transaksi, nama pembeli, atau varian");
        JButton tombolCari = buatTombol("Cari", TAUPE, Color.WHITE, this::tampilkan);
        tombolCari.setPreferredSize(new Dimension(70, 34));
        JButton tombolSemua = buatTombol("Semua", new Color(0xEDE0CE), ESPRESSO, () -> {
            txtCari.setText("");
            tampilkan();
        });
        tombolSemua.setPreferredSize(new Dimension(72, 34));
        txtCari.addActionListener(event -> coba(this::tampilkan));
        pencarian.add(txtCari);
        pencarian.add(tombolCari);
        pencarian.add(tombolSemua);
        toolbar.add(pencarian, BorderLayout.EAST);

        siapkanTabel();
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(new LineBorder(BORDER, 1));
        scroll.getViewport().setBackground(SURFACE);
        scroll.getVerticalScrollBar().setUnitIncrement(14);

        kartu.add(toolbar, BorderLayout.NORTH);
        kartu.add(scroll, BorderLayout.CENTER);
        return kartu;
    }

    private void siapkanTabel() {
        tabel.setRowHeight(32);
        tabel.setFillsViewportHeight(true);
        tabel.setShowVerticalLines(false);
        tabel.setShowHorizontalLines(true);
        tabel.setGridColor(GRID);
        tabel.setIntercellSpacing(new Dimension(0, 1));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setSelectionBackground(SELECTED_ROW);
        tabel.setSelectionForeground(ESPRESSO);
        tabel.setForeground(ESPRESSO);
        tabel.setBackground(SURFACE);
        tabel.setDefaultRenderer(Object.class, new CellRenderer(SwingConstants.LEFT, false));
        tabel.getColumnModel().getColumn(0).setCellRenderer(new CellRenderer(SwingConstants.CENTER, false));
        tabel.getColumnModel().getColumn(4).setCellRenderer(new CellRenderer(SwingConstants.CENTER, false));
        tabel.getColumnModel().getColumn(5).setCellRenderer(new CellRenderer(SwingConstants.RIGHT, true));

        JTableHeaderStyle.pasang(tabel);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.getTableHeader().setPreferredSize(new Dimension(1, 34));
        tabel.getColumnModel().getColumn(0).setPreferredWidth(100);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(130);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(165);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(150);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(70);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(125);

        tabel.getSelectionModel().addListSelectionListener(event -> {
            if (event.getValueIsAdjusting()) return;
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

    private JPanel buatRingkasan() {
        JPanel ringkasan = new JPanel(new GridLayout(1, 3, 1, 0));
        ringkasan.setBackground(BORDER);
        ringkasan.setBorder(new LineBorder(BORDER, 1));
        ringkasan.add(buatItemRingkasan("TOTAL TRANSAKSI", lblTotalTransaksi));
        ringkasan.add(buatItemRingkasan("TOTAL UNIT TERJUAL", lblTotalUnit));
        ringkasan.add(buatItemRingkasan("TOTAL OMZET", lblTotalOmzet));
        ringkasan.setPreferredSize(new Dimension(1, 42));
        return ringkasan;
    }

    private JPanel buatItemRingkasan(String judul, JLabel nilai) {
        JPanel item = new JPanel(new BorderLayout(10, 0));
        item.setBackground(new Color(0xEDE0CE));
        item.setBorder(new EmptyBorder(5, 12, 5, 12));
        JLabel label = new JLabel(judul);
        label.setForeground(TAUPE);
        label.setFont(font(Font.BOLD, 10));
        nilai.setForeground(ESPRESSO);
        nilai.setFont(font(Font.BOLD, 13));
        item.add(label, BorderLayout.WEST);
        item.add(nilai, BorderLayout.EAST);
        return item;
    }

    private JPanel kartu(int atas, int kiri, int bawah, int kanan) {
        JPanel panel = new JPanel();
        panel.setBackground(SURFACE);
        panel.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true),
                new EmptyBorder(atas, kiri, bawah, kanan)));
        return panel;
    }

    private void styleTextField(JTextField field) {
        field.setFont(font(Font.PLAIN, 13));
        field.setForeground(ESPRESSO);
        field.setCaretColor(BRAND_RED);
        field.setBackground(SURFACE);
        field.setBorder(new CompoundBorder(new LineBorder(BORDER, 1), new EmptyBorder(6, 9, 6, 9)));
        field.setPreferredSize(new Dimension(150, 34));
    }

    private void styleComboBox(JComboBox<String> combo) {
        combo.setFont(font(Font.PLAIN, 13));
        combo.setForeground(ESPRESSO);
        combo.setBackground(SURFACE);
        combo.setBorder(new LineBorder(BORDER, 1));
        combo.setPreferredSize(new Dimension(150, 34));
    }

    private JButton buatTombol(String teks, Color latar, Color warnaTeks, Aksi aksi) {
        JButton tombol = new JButton(teks);
        tombol.setFont(font(Font.BOLD, 12));
        tombol.setForeground(warnaTeks);
        tombol.setBackground(latar);
        tombol.setBorder(new EmptyBorder(8, 13, 8, 13));
        tombol.setFocusPainted(false);
        tombol.setBorderPainted(false);
        tombol.setContentAreaFilled(true);
        tombol.setOpaque(true);
        tombol.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tombol.addActionListener(event -> coba(aksi));
        tombol.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                tombol.setBackground(darken(latar));
            }

            @Override
            public void mouseExited(MouseEvent event) {
                tombol.setBackground(latar);
            }
        });
        return tombol;
    }

    private void coba(Aksi aksi) {
        try {
            aksi.jalankan();
        } catch (java.sql.SQLException ex) {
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
            JOptionPane.showMessageDialog(this, "Semua isian wajib diisi.",
                    "Data belum lengkap", JOptionPane.WARNING_MESSAGE);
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
            JOptionPane.showMessageDialog(this, "Pilih transaksi di tabel terlebih dahulu.",
                    "Transaksi belum dipilih", JOptionPane.INFORMATION_MESSAGE);
            return false;
        }
        return true;
    }

    private void tampilkan() throws java.sql.SQLException {
        model.setRowCount(0);
        List<Penjualan> daftar = dao.cari(txtCari.getText().trim());
        long jumlahUnit = 0;
        long totalOmzet = 0;
        for (Penjualan penjualan : daftar) {
            model.addRow(new Object[]{
                    penjualan.getKodeTransaksi(),
                    penjualan.getNamaPembeli(),
                    penjualan.getVarian(),
                    penjualan.getPaket(),
                    penjualan.getJumlah(),
                    penjualan.getTotalHarga()
            });
            jumlahUnit += penjualan.getJumlah();
            totalOmzet += penjualan.getTotalHarga();
        }
        lblTotalTransaksi.setText(model.getRowCount() + " Transaksi");
        lblTotalUnit.setText(NumberFormat.getNumberInstance(ID_LOCALE).format(jumlahUnit) + " pcs");
        lblTotalOmzet.setText(formatRupiah(totalOmzet));
    }

    private void selesai(String pesan) throws java.sql.SQLException {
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

    private static String formatRupiah(long jumlah) {
        return "Rp " + NumberFormat.getNumberInstance(ID_LOCALE).format(jumlah);
    }

    private static Font font(int style, int size) {
        return new Font(FONT_FAMILY, style, size);
    }

    private static String pilihFont() {
        for (String nama : GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()) {
            if ("Segoe UI".equalsIgnoreCase(nama)) return "Segoe UI";
        }
        return "SansSerif";
    }

    private static Color darken(Color warna) {
        return new Color(Math.max(0, (int) (warna.getRed() * 0.88)),
                Math.max(0, (int) (warna.getGreen() * 0.88)),
                Math.max(0, (int) (warna.getBlue() * 0.88)));
    }

    private static class CellRenderer extends DefaultTableCellRenderer {
        private final int alignment;
        private final boolean formatCurrency;
        private final NumberFormat format = NumberFormat.getNumberInstance(ID_LOCALE);

        private CellRenderer(int alignment, boolean formatCurrency) {
            this.alignment = alignment;
            this.formatCurrency = formatCurrency;
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            setFont(font(Font.PLAIN, 13));
            setHorizontalAlignment(alignment);
            setBorder(new EmptyBorder(0, 9, 0, 9));
            setBackground(selected ? SELECTED_ROW : (row % 2 == 0 ? SURFACE : ALT_ROW));
            setForeground(ESPRESSO);
            if (formatCurrency && value instanceof Number angka) {
                setText("Rp " + format.format(angka.longValue()));
            }
            return this;
        }
    }

    private static class JTableHeaderStyle extends DefaultTableCellRenderer {
        private static void pasang(JTable tabel) {
            JTableHeaderStyle renderer = new JTableHeaderStyle();
            renderer.setHorizontalAlignment(SwingConstants.LEFT);
            tabel.getTableHeader().setDefaultRenderer(renderer);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            setOpaque(true);
            setBackground(ESPRESSO);
            setForeground(CANVAS);
            setFont(font(Font.BOLD, 12));
            setBorder(new EmptyBorder(0, 9, 0, 9));
            if (column == 0 || column == 4) setHorizontalAlignment(SwingConstants.CENTER);
            else if (column == 5) setHorizontalAlignment(SwingConstants.RIGHT);
            else setHorizontalAlignment(SwingConstants.LEFT);
            return this;
        }
    }

    private static class PlaceholderTextField extends JTextField {
        private final String placeholder;

        private PlaceholderTextField(String placeholder) {
            this.placeholder = placeholder;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (!getText().isEmpty() || hasFocus()) return;
            Graphics2D g = (Graphics2D) graphics.create();
            g.setColor(new Color(0xA39283));
            g.setFont(getFont());
            Insets insets = getInsets();
            FontMetrics metrics = g.getFontMetrics();
            int y = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
            g.drawString(placeholder, insets.left + 1, y);
            g.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormPenjualan().setVisible(true));
    }
}
