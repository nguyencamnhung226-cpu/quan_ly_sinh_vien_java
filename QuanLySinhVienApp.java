/*
================================================================================
ĐỒ ÁN MÔN: LẬP TRÌNH HOÀN THIỆN PHẦN MỀM - QUẢN LÝ SINH VIÊN (JAVA SWING + SQL)
HƯỚNG DẪN TẠO CƠ SỞ DỮ LIỆU TRÊN SQL SERVER (CHẠY ĐOẠN SCRIPT NÀY TRONG SSMS):
================================================================================

IF DB_ID('QLSV_SQL') IS NULL
    CREATE DATABASE QLSV_SQL;
GO
USE QLSV_SQL;
GO

CREATE TABLE dbo.KHOA (
    MaKhoa VARCHAR(20) NOT NULL PRIMARY KEY,
    TenKhoa NVARCHAR(100) NOT NULL,
    SoDienThoai VARCHAR(15) NULL,
    DiaChi NVARCHAR(200) NULL
);
GO

CREATE TABLE dbo.LOP (
    MaLop VARCHAR(20) NOT NULL PRIMARY KEY,
    TenLop NVARCHAR(100) NOT NULL,
    MaKhoa VARCHAR(20) NOT NULL FOREIGN KEY REFERENCES dbo.KHOA(MaKhoa),
    NienKhoa VARCHAR(20) NULL
);
GO

CREATE TABLE dbo.SINHVIEN (
    MaSV VARCHAR(20) NOT NULL PRIMARY KEY,
    HoTen NVARCHAR(100) NOT NULL,
    NgaySinh DATE NOT NULL,
    GioiTinh NVARCHAR(10) NOT NULL,
    Email VARCHAR(100) NULL,
    SoDienThoai VARCHAR(15) NULL,
    DiaChi NVARCHAR(200) NULL,
    MaLop VARCHAR(20) NOT NULL FOREIGN KEY REFERENCES dbo.LOP(MaLop),
    DiemTB FLOAT NULL
);
GO

CREATE TABLE dbo.TAIKHOAN (
    TenDangNhap VARCHAR(50) NOT NULL PRIMARY KEY,
    MatKhau VARCHAR(100) NOT NULL,
    HoTen NVARCHAR(100) NOT NULL,
    VaiTro VARCHAR(20) NOT NULL
);
GO

INSERT INTO dbo.KHOA VALUES ('CNTT', N'Công nghệ thông tin', '02438691001', N'Tòa nhà A');
INSERT INTO dbo.KHOA VALUES ('KT', N'Kinh tế & Quản trị', '02438691002', N'Tòa nhà B');
GO

INSERT INTO dbo.LOP VALUES ('CNTT01', N'Công nghệ thông tin K19A', 'CNTT', '2025-2029');
INSERT INTO dbo.LOP VALUES ('CNTT02', N'Công nghệ thông tin K19B', 'CNTT', '2025-2029');
INSERT INTO dbo.LOP VALUES ('KT01', N'Kế toán - Tài chính K19A', 'KT', '2025-2029');
GO

INSERT INTO dbo.SINHVIEN VALUES
('SV001', N'Nguyễn Văn An', '2007-03-15', N'Nam', 'an.nv@sv.edu.vn', '0912345678', N'Hoàng Mai, Hà Nội', 'CNTT01', 8.4),
('SV002', N'Trần Thị Bình', '2007-07-22', N'Nữ', 'binh.tt@sv.edu.vn', '0912345679', N'Hai Bà Trưng, Hà Nội', 'CNTT01', 8.9),
('SV003', N'Lê Minh Cường', '2007-01-10', N'Nam', 'cuong.lm@sv.edu.vn', '0912345680', N'Hải Dương', 'CNTT02', 7.6);
GO

INSERT INTO dbo.TAIKHOAN VALUES ('admin', '123456', N'Quản trị hệ thống', 'ADMIN');
INSERT INTO dbo.TAIKHOAN VALUES ('giangvien', '123456', N'Cán bộ đào tạo', 'USER');
GO
================================================================================
*/

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;

/**
 * Ứng dụng Quản lý Sinh viên hoàn chỉnh trong 1 file duy nhất (Java Swing + JDBC + SQL Server).
 * Bao gồm 4 Form: LoginForm, MainMenuForm, LopForm, SinhVienForm.
 */
public class QuanLySinhVienApp {

    // ==================== 1. CẤU HÌNH KẾT NỐI SQL SERVER ====================
    static class DBConnection {
        private static final String HOST = "localhost";
        private static final String PORT = "1433";
        private static final String DB_NAME = "QLSV_SQL";
        private static final String USERNAME = "sa";
        private static final String PASSWORD = "123"; // Đổi mật khẩu sa theo máy của bạn

        private static final String URL =
                "jdbc:sqlserver://" + HOST + ":" + PORT
                + ";databaseName=" + DB_NAME
                + ";encrypt=true;trustServerCertificate=true;";

        public static Connection getConnection() throws SQLException {
            try {
                Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            } catch (ClassNotFoundException ex) {
                throw new SQLException("Chưa thêm thư viện mssql-jdbc-*.jar vào Libraries của project.", ex);
            }
            return DriverManager.getConnection(URL, USERNAME, PASSWORD);
        }

        public static boolean testConnection() {
            try (Connection conn = getConnection()) {
                return conn != null && !conn.isClosed();
            } catch (SQLException ex) {
                return false;
            }
        }
    }

    // ==================== 2. CÁC LỚP DỮ LIỆU (MODEL) ====================
    static class TaiKhoan {
        String tenDangNhap;
        String matKhau;
        String hoTen;
        String vaiTro;

        TaiKhoan(String tenDangNhap, String matKhau, String hoTen, String vaiTro) {
            this.tenDangNhap = tenDangNhap;
            this.matKhau = matKhau;
            this.hoTen = hoTen;
            this.vaiTro = vaiTro;
        }
    }

    static class Lop {
        String maLop;
        String tenLop;
        String maKhoa;
        String nienKhoa;

        Lop(String maLop, String tenLop, String maKhoa, String nienKhoa) {
            this.maLop = maLop;
            this.tenLop = tenLop;
            this.maKhoa = maKhoa;
            this.nienKhoa = nienKhoa;
        }

        @Override
        public String toString() {
            return maLop + " - " + tenLop;
        }
    }

    static class SinhVien {
        String maSV;
        String hoTen;
        Date ngaySinh;
        String gioiTinh;
        String email;
        String soDienThoai;
        String diaChi;
        String maLop;
        String tenLop;
        Double diemTB;

        SinhVien() {}

        SinhVien(String maSV, String hoTen, Date ngaySinh, String gioiTinh,
                 String email, String soDienThoai, String diaChi,
                 String maLop, Double diemTB) {
            this.maSV = maSV;
            this.hoTen = hoTen;
            this.ngaySinh = ngaySinh;
            this.gioiTinh = gioiTinh;
            this.email = email;
            this.soDienThoai = soDienThoai;
            this.diaChi = diaChi;
            this.maLop = maLop;
            this.diemTB = diemTB;
        }
    }

    // ==================== 3. LỚP TRUY VẤN CSDL (DAO) ====================
    static class DatabaseDAO {
        public static TaiKhoan dangNhap(String user, String pass) throws SQLException {
            String sql = "SELECT TenDangNhap, MatKhau, HoTen, VaiTro FROM dbo.TAIKHOAN WHERE TenDangNhap = ? AND MatKhau = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, user);
                ps.setString(2, pass);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new TaiKhoan(
                                rs.getString("TenDangNhap"),
                                rs.getString("MatKhau"),
                                rs.getString("HoTen"),
                                rs.getString("VaiTro")
                        );
                    }
                }
            }
            return null;
        }

        public static List<Lop> getAllLop() throws SQLException {
            List<Lop> list = new ArrayList<>();
            String sql = "SELECT MaLop, TenLop, MaKhoa, NienKhoa FROM dbo.LOP ORDER BY MaLop";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Lop(
                            rs.getString("MaLop"),
                            rs.getString("TenLop"),
                            rs.getString("MaKhoa"),
                            rs.getString("NienKhoa")
                    ));
                }
            }
            return list;
        }

        public static boolean insertLop(Lop lop) throws SQLException {
            String sql = "INSERT INTO dbo.LOP (MaLop, TenLop, MaKhoa, NienKhoa) VALUES (?, ?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, lop.maLop);
                ps.setString(2, lop.tenLop);
                ps.setString(3, lop.maKhoa);
                ps.setString(4, lop.nienKhoa);
                return ps.executeUpdate() > 0;
            }
        }

        public static boolean updateLop(Lop lop) throws SQLException {
            String sql = "UPDATE dbo.LOP SET TenLop = ?, MaKhoa = ?, NienKhoa = ? WHERE MaLop = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, lop.tenLop);
                ps.setString(2, lop.maKhoa);
                ps.setString(3, lop.nienKhoa);
                ps.setString(4, lop.maLop);
                return ps.executeUpdate() > 0;
            }
        }

        public static boolean deleteLop(String maLop) throws SQLException {
            String sql = "DELETE FROM dbo.LOP WHERE MaLop = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, maLop);
                return ps.executeUpdate() > 0;
            }
        }

        public static List<SinhVien> getAllSinhVien() throws SQLException {
            List<SinhVien> list = new ArrayList<>();
            String sql = "SELECT sv.MaSV, sv.HoTen, sv.NgaySinh, sv.GioiTinh, sv.Email, " +
                         "sv.SoDienThoai, sv.DiaChi, sv.MaLop, l.TenLop, sv.DiemTB " +
                         "FROM dbo.SINHVIEN sv LEFT JOIN dbo.LOP l ON sv.MaLop = l.MaLop " +
                         "ORDER BY sv.MaSV";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapSinhVien(rs));
                }
            }
            return list;
        }

        public static boolean existsByMaSV(String maSV) throws SQLException {
            String sql = "SELECT 1 FROM dbo.SINHVIEN WHERE MaSV = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, maSV);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        }

        public static boolean insertSinhVien(SinhVien sv) throws SQLException {
            String sql = "INSERT INTO dbo.SINHVIEN (MaSV, HoTen, NgaySinh, GioiTinh, Email, SoDienThoai, DiaChi, MaLop, DiemTB) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, sv.maSV);
                ps.setString(2, sv.hoTen);
                ps.setDate(3, sv.ngaySinh);
                ps.setString(4, sv.gioiTinh);
                ps.setString(5, sv.email);
                ps.setString(6, sv.soDienThoai);
                ps.setString(7, sv.diaChi);
                ps.setString(8, sv.maLop);
                if (sv.diemTB == null) ps.setNull(9, Types.DOUBLE);
                else ps.setDouble(9, sv.diemTB);
                return ps.executeUpdate() > 0;
            }
        }

        public static boolean updateSinhVien(SinhVien sv) throws SQLException {
            String sql = "UPDATE dbo.SINHVIEN SET HoTen = ?, NgaySinh = ?, GioiTinh = ?, Email = ?, " +
                         "SoDienThoai = ?, DiaChi = ?, MaLop = ?, DiemTB = ? WHERE MaSV = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, sv.hoTen);
                ps.setDate(2, sv.ngaySinh);
                ps.setString(3, sv.gioiTinh);
                ps.setString(4, sv.email);
                ps.setString(5, sv.soDienThoai);
                ps.setString(6, sv.diaChi);
                ps.setString(7, sv.maLop);
                if (sv.diemTB == null) ps.setNull(8, Types.DOUBLE);
                else ps.setDouble(8, sv.diemTB);
                ps.setString(9, sv.maSV);
                return ps.executeUpdate() > 0;
            }
        }

        public static boolean deleteSinhVien(String maSV) throws SQLException {
            String sql = "DELETE FROM dbo.SINHVIEN WHERE MaSV = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, maSV);
                return ps.executeUpdate() > 0;
            }
        }

        public static List<SinhVien> searchSinhVien(String keyword, String maLopFilter) throws SQLException {
            List<SinhVien> list = new ArrayList<>();
            StringBuilder sql = new StringBuilder(
                    "SELECT sv.MaSV, sv.HoTen, sv.NgaySinh, sv.GioiTinh, sv.Email, " +
                    "sv.SoDienThoai, sv.DiaChi, sv.MaLop, l.TenLop, sv.DiemTB " +
                    "FROM dbo.SINHVIEN sv LEFT JOIN dbo.LOP l ON sv.MaLop = l.MaLop " +
                    "WHERE (sv.MaSV LIKE ? OR sv.HoTen LIKE ? OR sv.Email LIKE ?)"
            );
            boolean filterLop = maLopFilter != null && !maLopFilter.isEmpty() && !"ALL".equals(maLopFilter);
            if (filterLop) sql.append(" AND sv.MaLop = ?");
            sql.append(" ORDER BY sv.MaSV");

            String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
                if (filterLop) ps.setString(4, maLopFilter);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapSinhVien(rs));
                    }
                }
            }
            return list;
        }

        private static SinhVien mapSinhVien(ResultSet rs) throws SQLException {
            SinhVien sv = new SinhVien();
            sv.maSV = rs.getString("MaSV");
            sv.hoTen = rs.getString("HoTen");
            sv.ngaySinh = rs.getDate("NgaySinh");
            sv.gioiTinh = rs.getString("GioiTinh");
            sv.email = rs.getString("Email");
            sv.soDienThoai = rs.getString("SoDienThoai");
            sv.diaChi = rs.getString("DiaChi");
            sv.maLop = rs.getString("MaLop");
            sv.tenLop = rs.getString("TenLop");
            double d = rs.getDouble("DiemTB");
            sv.diemTB = rs.wasNull() ? null : d;
            return sv;
        }
    }

    // ==================== 4. FORM 1: ĐĂNG NHẬP ====================
    static class LoginForm extends JFrame {
        private JTextField txtUser;
        private JPasswordField txtPass;

        LoginForm() {
            setTitle("Form 1: Đăng nhập - Quản lý Sinh viên");
            setSize(430, 260);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLayout(new BorderLayout(10, 10));

            JLabel lblTitle = new JLabel("ĐĂNG NHẬP HỆ THỐNG QUẢN LÝ SINH VIÊN", SwingConstants.CENTER);
            lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
            lblTitle.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));
            add(lblTitle, BorderLayout.NORTH);

            JPanel pnl = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(6, 12, 6, 12);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            gbc.gridx = 0; gbc.gridy = 0;
            pnl.add(new JLabel("Tên đăng nhập:"), gbc);
            gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
            txtUser = new JTextField("admin");
            pnl.add(txtUser, gbc);

            gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
            pnl.add(new JLabel("Mật khẩu:"), gbc);
            gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1.0;
            txtPass = new JPasswordField("123456");
            pnl.add(txtPass, gbc);
            add(pnl, BorderLayout.CENTER);

            JPanel btnPnl = new JPanel();
            JButton btnLogin = new JButton("Đăng nhập");
            JButton btnTest = new JButton("Kiểm tra SQL");
            JButton btnExit = new JButton("Thoát");
            btnPnl.add(btnLogin); btnPnl.add(btnTest); btnPnl.add(btnExit);
            btnPnl.setBorder(BorderFactory.createEmptyBorder(0, 10, 12, 10));
            add(btnPnl, BorderLayout.SOUTH);

            btnTest.addActionListener(e -> {
                if (DBConnection.testConnection()) {
                    JOptionPane.showMessageDialog(this, "Kết nối SQL Server (QLSV_SQL) thành công!");
                } else {
                    JOptionPane.showMessageDialog(this, "Kết nối thất bại. Kiểm tra lại SQL Server và DBConnection.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            });

            btnLogin.addActionListener(e -> {
                String u = txtUser.getText().trim();
                String p = new String(txtPass.getPassword());
                if (u.isEmpty() || p.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Nhập đầy đủ tên đăng nhập và mật khẩu.");
                    return;
                }
                try {
                    TaiKhoan tk = DatabaseDAO.dangNhap(u, p);
                    if (tk != null) {
                        JOptionPane.showMessageDialog(this, "Đăng nhập thành công! Xin chào " + tk.hoTen);
                        new MainMenuForm(tk).setVisible(true);
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(this, "Sai tài khoản hoặc mật khẩu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Lỗi CSDL: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            });

            btnExit.addActionListener(e -> System.exit(0));
            getRootPane().setDefaultButton(btnLogin);
        }
    }

    // ==================== 5. FORM 2: MENU CHÍNH ====================
    static class MainMenuForm extends JFrame {
        private final TaiKhoan currentUser;

        MainMenuForm(TaiKhoan user) {
            this.currentUser = user;
            setTitle("Form 2: Trang chủ - Quản lý Sinh viên");
            setSize(500, 300);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLayout(new BorderLayout(10, 10));

            JLabel lblHeader = new JLabel("HỆ THỐNG QUẢN LÝ SINH VIÊN", SwingConstants.CENTER);
            lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
            JLabel lblSub = new JLabel("Tài khoản: " + user.hoTen + " [" + user.vaiTro + "]", SwingConstants.CENTER);

            JPanel top = new JPanel(new GridLayout(2, 1, 4, 4));
            top.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));
            top.add(lblHeader); top.add(lblSub);
            add(top, BorderLayout.NORTH);

            JPanel center = new JPanel(new GridLayout(2, 2, 12, 12));
            center.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
            JButton btnSV = new JButton("Quản lý Sinh viên");
            JButton btnLop = new JButton("Quản lý Lớp học");
            JButton btnLogout = new JButton("Đăng xuất");
            JButton btnExit = new JButton("Thoát");

            btnSV.setFont(new Font("Segoe UI", Font.BOLD, 13));
            btnLop.setFont(new Font("Segoe UI", Font.BOLD, 13));
            center.add(btnSV); center.add(btnLop); center.add(btnLogout); center.add(btnExit);
            add(center, BorderLayout.CENTER);

            btnSV.addActionListener(e -> new SinhVienForm(currentUser).setVisible(true));
            btnLop.addActionListener(e -> new LopForm().setVisible(true));
            btnLogout.addActionListener(e -> {
                new LoginForm().setVisible(true);
                dispose();
            });
            btnExit.addActionListener(e -> System.exit(0));
        }
    }

    // ==================== 6. FORM 3: QUẢN LÝ LỚP ====================
    static class LopForm extends JFrame {
        private JTable table;
        private DefaultTableModel model;
        private JTextField txtMaLop, txtTenLop, txtMaKhoa, txtNienKhoa;

        LopForm() {
            setTitle("Form 3: Quản lý Lớp học");
            setSize(700, 420);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setLayout(new BorderLayout(8, 8));

            JPanel input = new JPanel(new GridLayout(2, 4, 8, 8));
            input.setBorder(BorderFactory.createTitledBorder("Thông tin lớp học"));
            txtMaLop = new JTextField();
            txtTenLop = new JTextField();
            txtMaKhoa = new JTextField("CNTT");
            txtNienKhoa = new JTextField("2025-2029");

            input.add(new JLabel("Mã lớp:")); input.add(txtMaLop);
            input.add(new JLabel("Tên lớp:")); input.add(txtTenLop);
            input.add(new JLabel("Mã khoa:")); input.add(txtMaKhoa);
            input.add(new JLabel("Niên khóa:")); input.add(txtNienKhoa);
            add(input, BorderLayout.NORTH);

            model = new DefaultTableModel(new Object[]{"Mã lớp", "Tên lớp", "Mã khoa", "Niên khóa"}, 0) {
                @Override
                public boolean isCellEditable(int r, int c) { return false; }
            };
            table = new JTable(model);
            add(new JScrollPane(table), BorderLayout.CENTER);

            JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
            JButton btnThem = new JButton("Thêm");
            JButton btnSua = new JButton("Sửa");
            JButton btnXoa = new JButton("Xóa");
            JButton btnMoi = new JButton("Làm mới");
            btns.add(btnThem); btns.add(btnSua); btns.add(btnXoa); btns.add(btnMoi);
            add(btns, BorderLayout.SOUTH);

            table.getSelectionModel().addListSelectionListener(e -> {
                int r = table.getSelectedRow();
                if (r >= 0) {
                    txtMaLop.setText(model.getValueAt(r, 0).toString());
                    txtTenLop.setText(model.getValueAt(r, 1).toString());
                    txtMaKhoa.setText(model.getValueAt(r, 2).toString());
                    Object nk = model.getValueAt(r, 3);
                    txtNienKhoa.setText(nk != null ? nk.toString() : "");
                    txtMaLop.setEditable(false);
                }
            });

            btnThem.addActionListener(e -> {
                try {
                    if (txtMaLop.getText().trim().isEmpty() || txtTenLop.getText().trim().isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Nhập Mã lớp và Tên lớp.");
                        return;
                    }
                    DatabaseDAO.insertLop(new Lop(txtMaLop.getText().trim(), txtTenLop.getText().trim(), txtMaKhoa.getText().trim(), txtNienKhoa.getText().trim()));
                    JOptionPane.showMessageDialog(this, "Thêm lớp thành công!");
                    loadData();
                    clearForm();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
                }
            });

            btnSua.addActionListener(e -> {
                try {
                    DatabaseDAO.updateLop(new Lop(txtMaLop.getText().trim(), txtTenLop.getText().trim(), txtMaKhoa.getText().trim(), txtNienKhoa.getText().trim()));
                    JOptionPane.showMessageDialog(this, "Sửa lớp thành công!");
                    loadData();
                    clearForm();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
                }
            });

            btnXoa.addActionListener(e -> {
                String ma = txtMaLop.getText().trim();
                if (ma.isEmpty()) return;
                if (JOptionPane.showConfirmDialog(this, "Xóa lớp " + ma + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    try {
                        DatabaseDAO.deleteLop(ma);
                        JOptionPane.showMessageDialog(this, "Xóa lớp thành công!");
                        loadData();
                        clearForm();
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(this, "Lỗi xóa lớp: " + ex.getMessage());
                    }
                }
            });

            btnMoi.addActionListener(e -> clearForm());
            loadData();
        }

        private void loadData() {
            try {
                model.setRowCount(0);
                for (Lop l : DatabaseDAO.getAllLop()) {
                    model.addRow(new Object[]{l.maLop, l.tenLop, l.maKhoa, l.nienKhoa});
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Lỗi tải lớp: " + ex.getMessage());
            }
        }

        private void clearForm() {
            txtMaLop.setText("");
            txtTenLop.setText("");
            txtMaKhoa.setText("CNTT");
            txtNienKhoa.setText("2025-2029");
            txtMaLop.setEditable(true);
            table.clearSelection();
        }
    }

    // ==================== 7. FORM 4: QUẢN LÝ SINH VIÊN ====================
    static class SinhVienForm extends JFrame {
        private JTable table;
        private DefaultTableModel model;
        private JTextField txtMaSV, txtHoTen, txtNgaySinh, txtEmail, txtSDT, txtDiaChi, txtDiemTB, txtSearch;
        private JComboBox<String> cboGioiTinh, cboLopFilter;
        private JComboBox<Lop> cboLop;

        SinhVienForm(TaiKhoan user) {
            setTitle("Form 4: Quản lý Sinh viên (Thêm, Sửa, Xóa, Tìm kiếm)");
            setSize(1020, 620);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setLayout(new BorderLayout(8, 8));

            JPanel formPanel = new JPanel(new GridLayout(3, 6, 8, 8));
            formPanel.setBorder(BorderFactory.createTitledBorder("Thông tin chi tiết sinh viên"));

            txtMaSV = new JTextField();
            txtHoTen = new JTextField();
            txtNgaySinh = new JTextField("2007-01-01");
            cboGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
            txtEmail = new JTextField();
            txtSDT = new JTextField();
            txtDiaChi = new JTextField();
            cboLop = new JComboBox<>();
            txtDiemTB = new JTextField();

            formPanel.add(new JLabel("Mã SV (*):")); formPanel.add(txtMaSV);
            formPanel.add(new JLabel("Họ tên (*):")); formPanel.add(txtHoTen);
            formPanel.add(new JLabel("Ngày sinh (yyyy-MM-dd):")); formPanel.add(txtNgaySinh);
            formPanel.add(new JLabel("Giới tính:")); formPanel.add(cboGioiTinh);
            formPanel.add(new JLabel("Email:")); formPanel.add(txtEmail);
            formPanel.add(new JLabel("Số điện thoại:")); formPanel.add(txtSDT);
            formPanel.add(new JLabel("Địa chỉ:")); formPanel.add(txtDiaChi);
            formPanel.add(new JLabel("Lớp (*):")); formPanel.add(cboLop);
            formPanel.add(new JLabel("Điểm TB (0-10):")); formPanel.add(txtDiemTB);

            JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
            searchPanel.setBorder(BorderFactory.createTitledBorder("Tìm kiếm & Lọc dữ liệu"));
            txtSearch = new JTextField(24);
            cboLopFilter = new JComboBox<>();
            JButton btnTim = new JButton("Tìm kiếm");
            JButton btnTatCa = new JButton("Hiển thị tất cả");
            searchPanel.add(new JLabel("Từ khóa (Mã/Tên/Email):")); searchPanel.add(txtSearch);
            searchPanel.add(new JLabel("Lọc theo lớp:")); searchPanel.add(cboLopFilter);
            searchPanel.add(btnTim); searchPanel.add(btnTatCa);

            JPanel north = new JPanel(new BorderLayout(4, 4));
            north.add(formPanel, BorderLayout.CENTER);
            north.add(searchPanel, BorderLayout.SOUTH);
            add(north, BorderLayout.NORTH);

            model = new DefaultTableModel(
                    new Object[]{"Mã SV", "Họ tên", "Ngày sinh", "Giới tính", "Email", "SĐT", "Địa chỉ", "Mã lớp", "Tên lớp", "Điểm TB"}, 0
            ) {
                @Override
                public boolean isCellEditable(int r, int c) { return false; }
            };
            table = new JTable(model);
            add(new JScrollPane(table), BorderLayout.CENTER);

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
            JButton btnThem = new JButton("Thêm");
            JButton btnSua = new JButton("Sửa");
            JButton btnXoa = new JButton("Xóa");
            JButton btnMoi = new JButton("Làm mới");
            actions.add(btnThem); actions.add(btnSua); actions.add(btnXoa); actions.add(btnMoi);
            add(actions, BorderLayout.SOUTH);

            if (user != null && !"ADMIN".equalsIgnoreCase(user.vaiTro)) {
                btnXoa.setEnabled(false);
            }

            table.getSelectionModel().addListSelectionListener(e -> {
                int r = table.getSelectedRow();
                if (r >= 0) {
                    txtMaSV.setText(str(model.getValueAt(r, 0)));
                    txtHoTen.setText(str(model.getValueAt(r, 1)));
                    txtNgaySinh.setText(str(model.getValueAt(r, 2)));
                    cboGioiTinh.setSelectedItem(str(model.getValueAt(r, 3)));
                    txtEmail.setText(str(model.getValueAt(r, 4)));
                    txtSDT.setText(str(model.getValueAt(r, 5)));
                    txtDiaChi.setText(str(model.getValueAt(r, 6)));
                    selectLop(str(model.getValueAt(r, 7)));
                    txtDiemTB.setText(str(model.getValueAt(r, 9)));
                    txtMaSV.setEditable(false);
                }
            });

            btnThem.addActionListener(e -> {
                try {
                    SinhVien sv = readForm();
                    if (DatabaseDAO.existsByMaSV(sv.maSV)) {
                        JOptionPane.showMessageDialog(this, "Mã SV đã tồn tại!");
                        return;
                    }
                    DatabaseDAO.insertSinhVien(sv);
                    JOptionPane.showMessageDialog(this, "Thêm sinh viên thành công!");
                    loadTable();
                    clearForm();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
                }
            });

            btnSua.addActionListener(e -> {
                try {
                    SinhVien sv = readForm();
                    DatabaseDAO.updateSinhVien(sv);
                    JOptionPane.showMessageDialog(this, "Cập nhật sinh viên thành công!");
                    loadTable();
                    clearForm();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
                }
            });

            btnXoa.addActionListener(e -> {
                String ma = txtMaSV.getText().trim();
                if (ma.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Chọn sinh viên cần xóa trên bảng.");
                    return;
                }
                if (JOptionPane.showConfirmDialog(this, "Xóa sinh viên " + ma + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    try {
                        DatabaseDAO.deleteSinhVien(ma);
                        JOptionPane.showMessageDialog(this, "Xóa sinh viên thành công!");
                        loadTable();
                        clearForm();
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(this, "Lỗi xóa: " + ex.getMessage());
                    }
                }
            });

            btnTim.addActionListener(e -> {
                try {
                    render(DatabaseDAO.searchSinhVien(txtSearch.getText().trim(), (String) cboLopFilter.getSelectedItem()));
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Lỗi tìm kiếm: " + ex.getMessage());
                }
            });

            btnTatCa.addActionListener(e -> {
                txtSearch.setText("");
                cboLopFilter.setSelectedIndex(0);
                loadTable();
            });

            btnMoi.addActionListener(e -> clearForm());

            loadLop();
            loadTable();
        }

        private void loadLop() {
            try {
                cboLop.removeAllItems();
                cboLopFilter.removeAllItems();
                cboLopFilter.addItem("ALL");
                for (Lop l : DatabaseDAO.getAllLop()) {
                    cboLop.addItem(l);
                    cboLopFilter.addItem(l.maLop);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Lỗi tải lớp: " + ex.getMessage());
            }
        }

        private void selectLop(String maLop) {
            for (int i = 0; i < cboLop.getItemCount(); i++) {
                Lop l = cboLop.getItemAt(i);
                if (l != null && maLop.equals(l.maLop)) {
                    cboLop.setSelectedIndex(i);
                    return;
                }
            }
        }

        private void loadTable() {
            try {
                render(DatabaseDAO.getAllSinhVien());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Lỗi tải sinh viên: " + ex.getMessage());
            }
        }

        private void render(List<SinhVien> list) {
            model.setRowCount(0);
            for (SinhVien sv : list) {
                model.addRow(new Object[]{
                        sv.maSV, sv.hoTen, sv.ngaySinh, sv.gioiTinh,
                        sv.email, sv.soDienThoai, sv.diaChi, sv.maLop, sv.tenLop, sv.diemTB
                });
            }
        }

        private SinhVien readForm() {
            String ma = txtMaSV.getText().trim();
            String ten = txtHoTen.getText().trim();
            String ns = txtNgaySinh.getText().trim();
            Lop lop = (Lop) cboLop.getSelectedItem();
            if (ma.isEmpty() || ten.isEmpty() || ns.isEmpty() || lop == null) {
                throw new IllegalArgumentException("Vui lòng nhập Mã SV, Họ tên, Ngày sinh và chọn Lớp.");
            }
            Date ngaySinh = Date.valueOf(ns);
            Double diem = null;
            String dStr = txtDiemTB.getText().trim();
            if (!dStr.isEmpty()) {
                diem = Double.parseDouble(dStr);
                if (diem < 0 || diem > 10) throw new IllegalArgumentException("Điểm TB phải từ 0 đến 10.");
            }
            return new SinhVien(ma, ten, ngaySinh, (String) cboGioiTinh.getSelectedItem(),
                    txtEmail.getText().trim(), txtSDT.getText().trim(), txtDiaChi.getText().trim(),
                    lop.maLop, diem);
        }

        private void clearForm() {
            txtMaSV.setText("");
            txtHoTen.setText("");
            txtNgaySinh.setText("2007-01-01");
            cboGioiTinh.setSelectedIndex(0);
            txtEmail.setText("");
            txtSDT.setText("");
            txtDiaChi.setText("");
            txtDiemTB.setText("");
            txtMaSV.setEditable(true);
            if (cboLop.getItemCount() > 0) cboLop.setSelectedIndex(0);
            table.clearSelection();
        }

        private String str(Object o) {
            return o == null ? "" : o.toString();
        }
    }

    // ==================== 8. HÀM MAIN KHỞI CHẠY ====================
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
