package com.Syafiq.pinjamanuang;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.sql.*;
import java.util.ArrayList; // PENTING: Untuk menyimpan ID di balik layar
import java.util.Vector;

public class AppPinjaman extends JFrame {
    private JPanel mainPanel;
    private CardLayout cardLayout;

    // --- KONEKSI DATABASE ---
    private static final String DB_URL = "jdbc:mysql://localhost:3306/db_peminjaman";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";
    private Connection conn;

    // --- WARNA & FONT ---
    private final Color brandColor = new Color(41, 128, 185);    // Biru Utama
    private final Color darkBg = new Color(44, 62, 80);          // Background Login
    private final Color lightBg = new Color(236, 240, 241);      // Background CRUD
    private final Font fontTitle = new Font("Segoe UI", Font.BOLD, 24);
    private final Font fontLabel = new Font("Segoe UI", Font.PLAIN, 14);

    // Komponen Input
    private JTextField txtNama, txtJumlah, txtLama;
    private JTable table;
    private DefaultTableModel tableModel;

    // --- PENYIMPANAN ID RAHASIA ---
    // Karena kolom ID di tabel dihilangkan, kita simpan ID di sini agar tetap bisa diedit/hapus
    private ArrayList<Integer> idStorage = new ArrayList<>();
    private int selectedId = -1;

    public AppPinjaman() {
        setTitle("Sistem Informasi Peminjaman Uang");
        setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Coba koneksi database
        connectToDatabase();

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(createLoginPanel(), "login");
        mainPanel.add(createCRUDPanel(), "crud");

        add(mainPanel);
    }

    private void connectToDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            System.out.println("Database Terhubung!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal Konek MySQL! Pastikan XAMPP Aktif & Library Terpasang.");
        }
    }

    // ==========================================
    // 1. HALAMAN LOGIN
    // ==========================================
    private JPanel createLoginPanel() {
        JPanel basePanel = new JPanel(new GridBagLayout());
        basePanel.setBackground(darkBg);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(Color.LIGHT_GRAY, 1, true),
                new EmptyBorder(40, 50, 40, 50)
        ));

        // Judul Login
        JLabel lblTitle = new JLabel("LOGIN PEMINJAMAN UANG");
        lblTitle.setFont(fontTitle);
        lblTitle.setForeground(new Color(50, 50, 50));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Input Username
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(fontLabel);
        lblUser.setAlignmentX(Component.CENTER_ALIGNMENT);
        JTextField txtUser = createMatteTextField(false);

        // Input Password
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(fontLabel);
        lblPass.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPasswordField txtPass = (JPasswordField) createMatteTextField(true);

        // Tombol Masuk
        JButton btnLogin = new JButton("MASUK");
        styleButton(btnLogin, brandColor);
        btnLogin.setPreferredSize(new Dimension(200, 40));
        btnLogin.setMaximumSize(new Dimension(200, 40));
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Susun Komponen
        card.add(lblTitle);
        card.add(Box.createRigidArea(new Dimension(0, 30)));
        card.add(lblUser);
        card.add(txtUser);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        card.add(lblPass);
        card.add(txtPass);
        card.add(Box.createRigidArea(new Dimension(0, 30)));
        card.add(btnLogin);

        basePanel.add(card);

        // Aksi Login
        btnLogin.addActionListener(e -> {
            String user = txtUser.getText();
            String pass = new String(txtPass.getPassword());

            if (user.equals("admin") && pass.equals("admin")) {
                txtUser.setText(""); txtPass.setText(""); // Reset field
                cardLayout.show(mainPanel, "crud");
                loadData(); // Muat data saat login berhasil
            } else {
                JOptionPane.showMessageDialog(this, "Username/Password Salah!");
            }
        });

        return basePanel;
    }

    // ==========================================
    // 2. HALAMAN UTAMA (CRUD) - ID DIHILANGKAN
    // ==========================================
    private JPanel createCRUDPanel() {
        JPanel basePanel = new JPanel(new BorderLayout());
        basePanel.setBackground(lightBg);

        // Header Biru dengan Tombol Keluar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(brandColor);
        header.setPreferredSize(new Dimension(0, 60));
        header.setBorder(new EmptyBorder(0, 20, 0, 20));

        JLabel title = new JLabel("MANAJEMEN DATA PEMINJAMAN");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        JButton btnLogout = new JButton("⬅ Keluar");
        btnLogout.setBackground(brandColor); // Warna sama dgn header
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setBorder(null);
        btnLogout.setFocusPainted(false);
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Aksi Logout -> Kembali ke Login
        btnLogout.addActionListener(e -> {
            resetForm();
            cardLayout.show(mainPanel, "login");
        });

        header.add(title, BorderLayout.WEST);
        header.add(btnLogout, BorderLayout.EAST);
        basePanel.add(header, BorderLayout.NORTH);

        // Form Input (ID TELAH DIHAPUS)
        JPanel formPanel = new JPanel(null);
        formPanel.setBackground(Color.WHITE);
        formPanel.setPreferredSize(new Dimension(0, 200)); // Tinggi disesuaikan
        formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        int xLabel = 40, xInput = 180, wInput = 600, hInput = 30, gap = 40;
        int currentY = 20; // Posisi Y awal (mulai langsung dari Nama)

        // Komponen Input (Tanpa ID)
        JLabel l2 = new JLabel("Nama"); l2.setBounds(xLabel, currentY, 150, hInput); formPanel.add(l2);
        txtNama = new JTextField(); txtNama.setBounds(xInput, currentY, wInput, hInput); formPanel.add(txtNama);

        JLabel l3 = new JLabel("Jumlah (Rp)"); l3.setBounds(xLabel, currentY + gap, 150, hInput); formPanel.add(l3);
        txtJumlah = new JTextField(); txtJumlah.setBounds(xInput, currentY + gap, wInput, hInput); formPanel.add(txtJumlah);

        JLabel l4 = new JLabel("Tenor (Bulan)"); l4.setBounds(xLabel, currentY + gap * 2, 150, hInput); formPanel.add(l4);
        txtLama = new JTextField(); txtLama.setBounds(xInput, currentY + gap * 2, wInput, hInput); formPanel.add(txtLama);

        // Tombol Aksi
        int btnY = 150;
        JButton btnSimpan = new JButton("Simpan"); btnSimpan.setBounds(xInput, btnY, 100, 35);
        styleButton(btnSimpan, new Color(46, 204, 113)); formPanel.add(btnSimpan);

        JButton btnUpdate = new JButton("Update"); btnUpdate.setBounds(xInput + 110, btnY, 100, 35);
        styleButton(btnUpdate, new Color(243, 156, 18)); formPanel.add(btnUpdate);

        JButton btnHapus = new JButton("Hapus"); btnHapus.setBounds(xInput + 220, btnY, 100, 35);
        styleButton(btnHapus, new Color(231, 76, 60)); formPanel.add(btnHapus);

        JButton btnReset = new JButton("Reset"); btnReset.setBounds(xInput + 330, btnY, 100, 35);
        styleButton(btnReset, Color.GRAY); formPanel.add(btnReset);

        basePanel.add(formPanel, BorderLayout.CENTER);

        // Tabel (KOLOM ID DIHAPUS DARI SINI JUGA)
        String[] columns = {"NAMA", "JUMLAH", "TENOR", "TOTAL + BUNGA", "CICILAN/BLN"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(0, 300));
        basePanel.add(scroll, BorderLayout.SOUTH);

        // --- LOGIKA DATABASE ---

        // SIMPAN
        btnSimpan.addActionListener(e -> {
            try {
                String sql = "INSERT INTO peminjaman (nama, jumlah, lama, total, cicilan) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement p = conn.prepareStatement(sql);
                double jml = Double.parseDouble(txtJumlah.getText());
                int lama = Integer.parseInt(txtLama.getText());
                double total = jml * 1.1;

                p.setString(1, txtNama.getText()); p.setDouble(2, jml); p.setInt(3, lama);
                p.setDouble(4, total); p.setDouble(5, total / lama);
                p.executeUpdate();
                loadData(); resetForm();
                JOptionPane.showMessageDialog(this, "Berhasil Simpan!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Input Error: " + ex.getMessage()); }
        });

        // KLIK TABEL (Mengambil ID dari penyimpanan rahasia)
        table.getSelectionModel().addListSelectionListener(e -> {
            if (table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                // Mengambil ID dari ArrayList rahasia karena tidak ada di tabel
                selectedId = idStorage.get(row);

                txtNama.setText(table.getValueAt(row, 0).toString()); // Kolom 0 sekarang Nama
                txtJumlah.setText(table.getValueAt(row, 1).toString().replaceAll("[^0-9]", ""));
                txtLama.setText(table.getValueAt(row, 2).toString().replace(" Bulan", ""));
            }
        });

        // UPDATE
        btnUpdate.addActionListener(e -> {
            if (selectedId == -1) {
                JOptionPane.showMessageDialog(this, "Klik data di tabel dulu!");
                return;
            }
            try {
                String sql = "UPDATE peminjaman SET nama=?, jumlah=?, lama=?, total=?, cicilan=? WHERE id=?";
                PreparedStatement p = conn.prepareStatement(sql);
                double jml = Double.parseDouble(txtJumlah.getText());
                int lama = Integer.parseInt(txtLama.getText());

                p.setString(1, txtNama.getText()); p.setDouble(2, jml); p.setInt(3, lama);
                p.setDouble(4, jml * 1.1); p.setDouble(5, (jml * 1.1) / lama);
                p.setInt(6, selectedId); // Gunakan ID rahasia
                p.executeUpdate();
                loadData(); resetForm();
                JOptionPane.showMessageDialog(this, "Berhasil Update!");
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        // HAPUS
        btnHapus.addActionListener(e -> {
            if (selectedId == -1) {
                JOptionPane.showMessageDialog(this, "Klik data di tabel dulu!");
                return;
            }
            if (JOptionPane.showConfirmDialog(this, "Hapus data ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try {
                    conn.createStatement().executeUpdate("DELETE FROM peminjaman WHERE id=" + selectedId);
                    loadData(); resetForm();
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        });

        btnReset.addActionListener(e -> resetForm());

        return basePanel;
    }

    // --- HELPER METHODS ---

    private void loadData() {
        tableModel.setRowCount(0);
        idStorage.clear(); // Bersihkan penyimpanan ID lama
        if (conn == null) return;
        try {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM peminjaman");
            while (rs.next()) {
                // 1. Simpan ID ke ArrayList rahasia (agar tetap bisa diedit/hapus)
                idStorage.add(rs.getInt("id"));

                // 2. Masukkan data ke Tabel (TANPA ID)
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("nama"));
                row.add("Rp " + String.format("%,.0f", rs.getDouble("jumlah")));
                row.add(rs.getInt("lama") + " Bulan");
                row.add("Rp " + String.format("%,.0f", rs.getDouble("total")));
                row.add("Rp " + String.format("%,.0f", rs.getDouble("cicilan")));
                tableModel.addRow(row);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void resetForm() {
        txtNama.setText(""); txtJumlah.setText(""); txtLama.setText("");
        selectedId = -1; // Reset ID rahasia
        table.clearSelection();
    }

    private JTextField createMatteTextField(boolean isPassword) {
        JTextField field = isPassword ? new JPasswordField(20) : new JTextField(20);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 2, 0, Color.LIGHT_GRAY),
                new EmptyBorder(5, 5, 5, 5)));
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { field.setBorder(BorderFactory.createCompoundBorder(new MatteBorder(0, 0, 2, 0, brandColor), new EmptyBorder(5, 5, 5, 5))); }
            public void focusLost(FocusEvent e) { field.setBorder(BorderFactory.createCompoundBorder(new MatteBorder(0, 0, 2, 0, Color.LIGHT_GRAY), new EmptyBorder(5, 5, 5, 5))); }
        });
        return field;
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBorder(new EmptyBorder(8, 15, 8, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void styleTable(JTable table) {
        table.setRowHeight(30);
        table.getTableHeader().setBackground(brandColor);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) table.getColumnModel().getColumn(i).setCellRenderer(center);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AppPinjaman().setVisible(true));
    }
}