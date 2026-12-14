package ui;

import dao.LopDAO;
import dao.SinhVienDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Lop;
import model.SinhVien;
import model.TaiKhoan;

/**
 * Form 4: Quản lý Sinh viên (chức năng chính: Thêm, Sửa, Xóa, Tìm kiếm, Làm mới).
 */
public class SinhVienForm extends JFrame {
    private final SinhVienDAO svDAO = new SinhVienDAO();
    private final LopDAO lopDAO = new LopDAO();
    private final TaiKhoan currentUser;

    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField txtMaSV, txtHoTen, txtNgaySinh, txtEmail, txtSDT, txtDiaChi, txtDiemTB, txtSearch;
    private JComboBox<String> cboGioiTinh;
    private JComboBox<Lop> cboLopForm;
    private JComboBox<String> cboLopFilter;

    private JButton btnThem, btnSua, btnXoa, btnLamMoi, btnTimKiem, btnHienTatCa;

    public SinhVienForm(TaiKhoan user) {
        this.currentUser = user;
        initComponents();
        loadLopComboBoxes();
        loadSinhVienTable();
        applyRolePermission();
    }

    private void initComponents() {
        setTitle("Quản lý Sinh viên - Java Swing & SQL Server");
        setSize(1020, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        // Khu vực nhập liệu
        JPanel formPanel = new JPanel(new GridLayout(3, 6, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Thông tin sinh viên"));

        txtMaSV = new JTextField();
        txtHoTen = new JTextField();
        txtNgaySinh = new JTextField("2007-01-01");
        cboGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
        txtEmail = new JTextField();
        txtSDT = new JTextField();
        txtDiaChi = new JTextField();
        cboLopForm = new JComboBox<>();
        txtDiemTB = new JTextField();

        formPanel.add(new JLabel("Mã SV (*):"));
        formPanel.add(txtMaSV);
        formPanel.add(new JLabel("Họ tên (*):"));
        formPanel.add(txtHoTen);
        formPanel.add(new JLabel("Ngày sinh (yyyy-MM-dd):"));
        formPanel.add(txtNgaySinh);

        formPanel.add(new JLabel("Giới tính:"));
        formPanel.add(cboGioiTinh);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(txtEmail);
        formPanel.add(new JLabel("Số điện thoại:"));
        formPanel.add(txtSDT);

        formPanel.add(new JLabel("Địa chỉ:"));
        formPanel.add(txtDiaChi);
        formPanel.add(new JLabel("Lớp (*):"));
        formPanel.add(cboLopForm);
        formPanel.add(new JLabel("Điểm TB (0-10):"));
        formPanel.add(txtDiemTB);

        // Khu vực tìm kiếm + nút chức năng
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Tìm kiếm & Lọc sinh viên"));
        txtSearch = new JTextField(24);
        cboLopFilter = new JComboBox<>();
        btnTimKiem = new JButton("Tìm kiếm");
        btnHienTatCa = new JButton("Hiển thị tất cả");

        searchPanel.add(new JLabel("Từ khóa (Mã SV / Tên / Email):"));
        searchPanel.add(txtSearch);
        searchPanel.add(new JLabel("Lọc theo lớp:"));
        searchPanel.add(cboLopFilter);
        searchPanel.add(btnTimKiem);
        searchPanel.add(btnHienTatCa);

        JPanel northContainer = new JPanel(new BorderLayout(4, 4));
        northContainer.add(formPanel, BorderLayout.CENTER);
        northContainer.add(searchPanel, BorderLayout.SOUTH);
        add(northContainer, BorderLayout.NORTH);

        // Bảng hiển thị danh sách sinh viên
        tableModel = new DefaultTableModel(
                new Object[]{"Mã SV", "Họ tên", "Ngày sinh", "Giới tính", "Email", "SĐT", "Địa chỉ", "Mã lớp", "Tên lớp", "Điểm TB"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Thanh nút CRUD
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        btnThem = new JButton("Thêm");
        btnSua = new JButton("Sửa");
        btnXoa = new JButton("Xóa");
        btnLamMoi = new JButton("Làm mới");

        actionPanel.add(btnThem);
        actionPanel.add(btnSua);
        actionPanel.add(btnXoa);
        actionPanel.add(btnLamMoi);
        add(actionPanel, BorderLayout.SOUTH);

        // Sự kiện chọn dòng trên bảng
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtMaSV.setText(safeStr(tableModel.getValueAt(row, 0)));
                txtHoTen.setText(safeStr(tableModel.getValueAt(row, 1)));
                txtNgaySinh.setText(safeStr(tableModel.getValueAt(row, 2)));
                cboGioiTinh.setSelectedItem(safeStr(tableModel.getValueAt(row, 3)));
                txtEmail.setText(safeStr(tableModel.getValueAt(row, 4)));
                txtSDT.setText(safeStr(tableModel.getValueAt(row, 5)));
                txtDiaChi.setText(safeStr(tableModel.getValueAt(row, 6)));
                selectLopInCombo(safeStr(tableModel.getValueAt(row, 7)));
                txtDiemTB.setText(safeStr(tableModel.getValueAt(row, 9)));
                txtMaSV.setEditable(false);
            }
        });

        btnThem.addActionListener(e -> handleThem());
        btnSua.addActionListener(e -> handleSua());
        btnXoa.addActionListener(e -> handleXoa());
        btnLamMoi.addActionListener(e -> handleLamMoi());
        btnTimKiem.addActionListener(e -> handleTimKiem());
        btnHienTatCa.addActionListener(e -> {
            txtSearch.setText("");
            cboLopFilter.setSelectedIndex(0);
            loadSinhVienTable();
        });
    }

    private void applyRolePermission() {
        if (currentUser != null && !"ADMIN".equalsIgnoreCase(currentUser.getVaiTro())) {
            btnXoa.setEnabled(false);
            btnXoa.setToolTipText("Chỉ tài khoản ADMIN mới có quyền xóa sinh viên.");
        }
    }

    private void loadLopComboBoxes() {
        try {
            cboLopForm.removeAllItems();
            cboLopFilter.removeAllItems();
            cboLopFilter.addItem("ALL");

            List<Lop> list = lopDAO.getAllLop();
            for (Lop l : list) {
                cboLopForm.addItem(l);
                cboLopFilter.addItem(l.getMaLop());
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải danh sách lớp: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void selectLopInCombo(String maLop) {
        for (int i = 0; i < cboLopForm.getItemCount(); i++) {
            Lop l = cboLopForm.getItemAt(i);
            if (l != null && maLop.equals(l.getMaLop())) {
                cboLopForm.setSelectedIndex(i);
                return;
            }
        }
    }

    private void loadSinhVienTable() {
        try {
            renderSinhVien(svDAO.getAllSinhVien());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải danh sách sinh viên: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void renderSinhVien(List<SinhVien> list) {
        tableModel.setRowCount(0);
        for (SinhVien sv : list) {
            tableModel.addRow(new Object[]{
                    sv.getMaSV(),
                    sv.getHoTen(),
                    sv.getNgaySinh(),
                    sv.getGioiTinh(),
                    sv.getEmail(),
                    sv.getSoDienThoai(),
                    sv.getDiaChi(),
                    sv.getMaLop(),
                    sv.getTenLop(),
                    sv.getDiemTB()
            });
        }
    }

    private SinhVien readFormData() throws IllegalArgumentException {
        String maSV = txtMaSV.getText().trim();
        String hoTen = txtHoTen.getText().trim();
        String ngaySinhStr = txtNgaySinh.getText().trim();
        String gioiTinh = (String) cboGioiTinh.getSelectedItem();
        String email = txtEmail.getText().trim();
        String sdt = txtSDT.getText().trim();
        String diaChi = txtDiaChi.getText().trim();
        Lop selectedLop = (Lop) cboLopForm.getSelectedItem();
        String diemStr = txtDiemTB.getText().trim();

        if (maSV.isEmpty() || hoTen.isEmpty() || ngaySinhStr.isEmpty() || selectedLop == null) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ Mã SV, Họ tên, Ngày sinh và chọn Lớp.");
        }

        Date ngaySinh;
        try {
            ngaySinh = Date.valueOf(ngaySinhStr);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Ngày sinh phải theo định dạng yyyy-MM-dd (ví dụ: 2007-05-20).");
        }

        Double diemTB = null;
        if (!diemStr.isEmpty()) {
            try {
                diemTB = Double.parseDouble(diemStr);
                if (diemTB < 0 || diemTB > 10) {
                    throw new IllegalArgumentException("Điểm trung bình phải nằm trong khoảng từ 0 đến 10.");
                }
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Điểm trung bình phải là số hợp lệ (ví dụ: 8.5).");
            }
        }

        return new SinhVien(maSV, hoTen, ngaySinh, gioiTinh, email, sdt, diaChi, selectedLop.getMaLop(), diemTB);
    }

    private void handleThem() {
        try {
            SinhVien sv = readFormData();
            if (svDAO.existsByMaSV(sv.getMaSV())) {
                JOptionPane.showMessageDialog(this, "Mã sinh viên " + sv.getMaSV() + " đã tồn tại.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (svDAO.insertSinhVien(sv)) {
                JOptionPane.showMessageDialog(this, "Thêm sinh viên thành công!");
                loadSinhVienTable();
                handleLamMoi();
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dữ liệu chưa hợp lệ", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi thêm sinh viên: " + ex.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSua() {
        try {
            SinhVien sv = readFormData();
            if (svDAO.updateSinhVien(sv)) {
                JOptionPane.showMessageDialog(this, "Cập nhật thông tin sinh viên thành công!");
                loadSinhVienTable();
                handleLamMoi();
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy mã sinh viên để cập nhật.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dữ liệu chưa hợp lệ", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi cập nhật sinh viên: " + ex.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleXoa() {
        String maSV = txtMaSV.getText().trim();
        if (maSV.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sinh viên cần xóa trên bảng.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa sinh viên có mã " + maSV + " không?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );
        if (choice == JOptionPane.YES_OPTION) {
            try {
                if (svDAO.deleteSinhVien(maSV)) {
                    JOptionPane.showMessageDialog(this, "Xóa sinh viên thành công!");
                    loadSinhVienTable();
                    handleLamMoi();
                } else {
                    JOptionPane.showMessageDialog(this, "Không tìm thấy sinh viên để xóa.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Lỗi xóa sinh viên: " + ex.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleTimKiem() {
        String keyword = txtSearch.getText().trim();
        String lopFilter = (String) cboLopFilter.getSelectedItem();
        try {
            List<SinhVien> results = svDAO.searchSinhVien(keyword, lopFilter);
            renderSinhVien(results);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tìm kiếm sinh viên: " + ex.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleLamMoi() {
        txtMaSV.setText("");
        txtHoTen.setText("");
        txtNgaySinh.setText("2007-01-01");
        cboGioiTinh.setSelectedIndex(0);
        txtEmail.setText("");
        txtSDT.setText("");
        txtDiaChi.setText("");
        txtDiemTB.setText("");
        txtMaSV.setEditable(true);
        if (cboLopForm.getItemCount() > 0) {
            cboLopForm.setSelectedIndex(0);
        }
        table.clearSelection();
    }

    private String safeStr(Object obj) {
        return obj == null ? "" : obj.toString();
    }
}
