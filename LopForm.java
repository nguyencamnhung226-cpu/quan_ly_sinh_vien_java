package ui;

import dao.LopDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Lop;

/**
 * Form 3: Quản lý Lớp học (hỗ trợ thêm/sửa/xóa lớp phục vụ phân loại sinh viên).
 */
public class LopForm extends JFrame {
    private final LopDAO lopDAO = new LopDAO();
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtMaLop, txtTenLop, txtMaKhoa, txtNienKhoa;
    private JButton btnThem, btnSua, btnXoa, btnLamMoi;

    public LopForm() {
        initComponents();
        loadData();
    }

    private void initComponents() {
        setTitle("Quản lý Lớp học");
        setSize(720, 440);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel inputPanel = new JPanel(new GridLayout(2, 4, 8, 8));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Thông tin lớp học"));

        txtMaLop = new JTextField();
        txtTenLop = new JTextField();
        txtMaKhoa = new JTextField("CNTT");
        txtNienKhoa = new JTextField("2025-2029");

        inputPanel.add(new JLabel("Mã lớp:"));
        inputPanel.add(txtMaLop);
        inputPanel.add(new JLabel("Tên lớp:"));
        inputPanel.add(txtTenLop);
        inputPanel.add(new JLabel("Mã khoa:"));
        inputPanel.add(txtMaKhoa);
        inputPanel.add(new JLabel("Niên khóa:"));
        inputPanel.add(txtNienKhoa);

        add(inputPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{"Mã lớp", "Tên lớp", "Mã khoa", "Niên khóa"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        btnThem = new JButton("Thêm");
        btnSua = new JButton("Sửa");
        btnXoa = new JButton("Xóa");
        btnLamMoi = new JButton("Làm mới");

        btnPanel.add(btnThem);
        btnPanel.add(btnSua);
        btnPanel.add(btnXoa);
        btnPanel.add(btnLamMoi);
        add(btnPanel, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtMaLop.setText(tableModel.getValueAt(row, 0).toString());
                txtTenLop.setText(tableModel.getValueAt(row, 1).toString());
                txtMaKhoa.setText(tableModel.getValueAt(row, 2).toString());
                Object nk = tableModel.getValueAt(row, 3);
                txtNienKhoa.setText(nk != null ? nk.toString() : "");
                txtMaLop.setEditable(false);
            }
        });

        btnThem.addActionListener(e -> themLop());
        btnSua.addActionListener(e -> suaLop());
        btnXoa.addActionListener(e -> xoaLop());
        btnLamMoi.addActionListener(e -> lamMoi());
    }

    private void loadData() {
        try {
            tableModel.setRowCount(0);
            List<Lop> list = lopDAO.getAllLop();
            for (Lop l : list) {
                tableModel.addRow(new Object[]{l.getMaLop(), l.getTenLop(), l.getMaKhoa(), l.getNienKhoa()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải danh sách lớp: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void themLop() {
        String maLop = txtMaLop.getText().trim();
        String tenLop = txtTenLop.getText().trim();
        String maKhoa = txtMaKhoa.getText().trim();
        String nienKhoa = txtNienKhoa.getText().trim();

        if (maLop.isEmpty() || tenLop.isEmpty() || maKhoa.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ Mã lớp, Tên lớp và Mã khoa.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (lopDAO.insertLop(new Lop(maLop, tenLop, maKhoa, nienKhoa))) {
                JOptionPane.showMessageDialog(this, "Thêm lớp thành công!");
                loadData();
                lamMoi();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi thêm lớp (kiểm tra Mã lớp trùng hoặc Mã khoa tồn tại): " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void suaLop() {
        String maLop = txtMaLop.getText().trim();
        String tenLop = txtTenLop.getText().trim();
        String maKhoa = txtMaKhoa.getText().trim();
        String nienKhoa = txtNienKhoa.getText().trim();

        if (maLop.isEmpty() || tenLop.isEmpty() || maKhoa.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn lớp cần sửa và nhập đủ thông tin.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (lopDAO.updateLop(new Lop(maLop, tenLop, maKhoa, nienKhoa))) {
                JOptionPane.showMessageDialog(this, "Cập nhật lớp thành công!");
                loadData();
                lamMoi();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi sửa lớp: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xoaLop() {
        String maLop = txtMaLop.getText().trim();
        if (maLop.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn lớp cần xóa.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa lớp " + maLop + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (lopDAO.deleteLop(maLop)) {
                    JOptionPane.showMessageDialog(this, "Xóa lớp thành công!");
                    loadData();
                    lamMoi();
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Không thể xóa lớp (có thể lớp đang có sinh viên): " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void lamMoi() {
        txtMaLop.setText("");
        txtTenLop.setText("");
        txtMaKhoa.setText("CNTT");
        txtNienKhoa.setText("2025-2029");
        txtMaLop.setEditable(true);
        table.clearSelection();
    }
}
