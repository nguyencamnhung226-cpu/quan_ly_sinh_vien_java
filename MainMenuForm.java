package ui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import model.TaiKhoan;

/**
 * Form 2: Màn hình điều hướng chính (Main Menu).
 */
public class MainMenuForm extends JFrame {
    private final TaiKhoan currentUser;

    public MainMenuForm(TaiKhoan user) {
        this.currentUser = user;
        initComponents();
    }

    private void initComponents() {
        setTitle("Trang chủ - Quản lý Sinh viên");
        setSize(520, 320);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        String roleText = currentUser != null ? currentUser.getHoTen() + " [" + currentUser.getVaiTro() + "]" : "Khách";
        JLabel lblHeader = new JLabel("HỆ THỐNG QUẢN LÝ SINH VIÊN", SwingConstants.CENTER);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JLabel lblSub = new JLabel("Người dùng hiện tại: " + roleText, SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JPanel topPanel = new JPanel(new GridLayout(2, 1, 4, 4));
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));
        topPanel.add(lblHeader);
        topPanel.add(lblSub);
        add(topPanel, BorderLayout.NORTH);

        JPanel menuPanel = new JPanel(new GridLayout(2, 2, 14, 14));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JButton btnQuanLySV = new JButton("Quản lý Sinh viên");
        JButton btnQuanLyLop = new JButton("Quản lý Lớp học");
        JButton btnDoiTaiKhoan = new JButton("Đăng xuất / Đổi tài khoản");
        JButton btnThoat = new JButton("Thoát chương trình");

        btnQuanLySV.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnQuanLyLop.setFont(new Font("Segoe UI", Font.BOLD, 13));

        menuPanel.add(btnQuanLySV);
        menuPanel.add(btnQuanLyLop);
        menuPanel.add(btnDoiTaiKhoan);
        menuPanel.add(btnThoat);
        add(menuPanel, BorderLayout.CENTER);

        btnQuanLySV.addActionListener(e -> {
            SinhVienForm svForm = new SinhVienForm(currentUser);
            svForm.setVisible(true);
        });

        btnQuanLyLop.addActionListener(e -> {
            LopForm lopForm = new LopForm();
            lopForm.setVisible(true);
        });

        btnDoiTaiKhoan.addActionListener(e -> {
            new LoginForm().setVisible(true);
            this.dispose();
        });

        btnThoat.addActionListener(e -> System.exit(0));
    }
}
