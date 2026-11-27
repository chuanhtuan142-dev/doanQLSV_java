package doanqlsv;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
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
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class DoanQLSV extends JFrame {

    private JTextField txtMaSV, txtHoTen, txtNgaySinh, txtLop, txtDiemTB, txtTimKiem;
    private JComboBox<String> cboGioiTinh;
    private JButton btnThem, btnSua, btnXoa, btnLamMoi, btnTimKiem;
    private JTable tblSinhVien;
    private DefaultTableModel tableModel;

    public DoanQLSV() {
        initUI();
        loadData("");
    }

    // Tự động dựng toàn bộ giao diện chuẩn chỉnh
    private void initUI() {
        setTitle("PHẦN MỀM QUẢN LÝ SINH VIÊN");
        setSize(850, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // 1. Tiêu đề phía trên
        JLabel lblTitle = new JLabel("QUẢN LÝ THÔNG TIN SINH VIÊN", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        add(lblTitle, BorderLayout.NORTH);

        // 2. Khu vực nhập liệu & Nút bấm ở giữa
        JPanel pnlCenter = new JPanel(new BorderLayout(10, 10));
        pnlCenter.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));

        JPanel pnlInput = new JPanel(new GridLayout(3, 4, 10, 10));
        pnlInput.setBorder(BorderFactory.createTitledBorder("Thông tin sinh viên"));

        txtMaSV = new JTextField();
        txtHoTen = new JTextField();
        txtNgaySinh = new JTextField();
        cboGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ"});
        txtLop = new JTextField();
        txtDiemTB = new JTextField();

        pnlInput.add(new JLabel("Mã sinh viên:"));
        pnlInput.add(txtMaSV);
        pnlInput.add(new JLabel("Họ và tên:"));
        pnlInput.add(txtHoTen);

        pnlInput.add(new JLabel("Ngày sinh (YYYY-MM-DD):"));
        pnlInput.add(txtNgaySinh);
        pnlInput.add(new JLabel("Giới tính:"));
        pnlInput.add(cboGioiTinh);

        pnlInput.add(new JLabel("Lớp:"));
        pnlInput.add(txtLop);
        pnlInput.add(new JLabel("Điểm trung bình:"));
        pnlInput.add(txtDiemTB);

        pnlCenter.add(pnlInput, BorderLayout.NORTH);

        // Thanh công cụ nút bấm + Tìm kiếm
        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnThem = new JButton("Thêm");
        btnSua = new JButton("Sửa");
        btnXoa = new JButton("Xóa");
        btnLamMoi = new JButton("Làm mới");
        txtTimKiem = new JTextField(15);
        btnTimKiem = new JButton("Tìm kiếm");

        pnlButtons.add(btnThem);
        pnlButtons.add(btnSua);
        pnlButtons.add(btnXoa);
        pnlButtons.add(btnLamMoi);
        pnlButtons.add(new JLabel("  |  Tìm (Mã/Tên):"));
        pnlButtons.add(txtTimKiem);
        pnlButtons.add(btnTimKiem);

        pnlCenter.add(pnlButtons, BorderLayout.CENTER);
        add(pnlCenter, BorderLayout.CENTER);

        // 3. Bảng dữ liệu phía dưới
        tableModel = new DefaultTableModel(
                new Object[]{"Mã SV", "Họ Tên", "Ngày Sinh", "Giới Tính", "Lớp", "Điểm TB"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Không cho sửa trực tiếp trên ô của bảng
            }
        };
        tblSinhVien = new JTable(tableModel);
        tblSinhVien.setRowHeight(24);
        JScrollPane scrollPane = new JScrollPane(tblSinhVien);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));
        scrollPane.setPreferredSize(new java.awt.Dimension(800, 260));
        add(scrollPane, BorderLayout.SOUTH);

        // Gắn sự kiện cho các nút và bảng
        btnThem.addActionListener(e -> themSinhVien());
        btnSua.addActionListener(e -> suaSinhVien());
        btnXoa.addActionListener(e -> xoaSinhVien());
        btnLamMoi.addActionListener(e -> {
            clearForm();
            loadData("");
        });
        btnTimKiem.addActionListener(e -> loadData(txtTimKiem.getText()));

        tblSinhVien.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblSinhVien.getSelectedRow();
                if (row >= 0) {
                    txtMaSV.setText(tableModel.getValueAt(row, 0).toString());
                    txtHoTen.setText(tableModel.getValueAt(row, 1).toString());
                    txtNgaySinh.setText(tableModel.getValueAt(row, 2).toString());
                    cboGioiTinh.setSelectedItem(tableModel.getValueAt(row, 3).toString());
                    txtLop.setText(tableModel.getValueAt(row, 4).toString());
                    txtDiemTB.setText(tableModel.getValueAt(row, 5).toString());
                    txtMaSV.setEditable(false);
                }
            }
        });
    }

    private boolean validateInput() {
        String maSV = txtMaSV.getText().trim();
        String hoTen = txtHoTen.getText().trim();
        String ngaySinh = txtNgaySinh.getText().trim();
        String lop = txtLop.getText().trim();
        String diemStr = txtDiemTB.getText().trim();

        if (maSV.isEmpty() || hoTen.isEmpty() || ngaySinh.isEmpty() || lop.isEmpty() || diemStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!");
            return false;
        }
        if (!ngaySinh.matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(this, "Ngày sinh phải đúng định dạng YYYY-MM-DD (VD: 2004-05-12)!");
            return false;
        }
        try {
            float diem = Float.parseFloat(diemStr);
            if (diem < 0 || diem > 10) {
                JOptionPane.showMessageDialog(this, "Điểm TB phải từ 0 đến 10!");
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Điểm TB phải là số!");
            return false;
        }
        return true;
    }

    private void clearForm() {
        txtMaSV.setText("");
        txtHoTen.setText("");
        txtNgaySinh.setText("");
        cboGioiTinh.setSelectedIndex(0);
        txtLop.setText("");
        txtDiemTB.setText("");
        txtTimKiem.setText("");
        txtMaSV.setEditable(true);
        txtMaSV.requestFocus();
    }

    private void loadData(String keyword) {
        tableModel.setRowCount(0);
        String sql = "SELECT MaSV, HoTen, NgaySinh, GioiTinh, Lop, DiemTB FROM SinhVien";
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        if (hasKeyword) {
            sql += " WHERE MaSV LIKE ? OR HoTen LIKE ?";
        }

        try (Connection conn = DatabaseHelper.getConnection()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Không kết nối được CSDL! Kiểm tra lại SQL Server và DatabaseHelper.");
                return;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                if (hasKeyword) {
                    String pattern = "%" + keyword.trim() + "%";
                    ps.setString(1, pattern);
                    ps.setString(2, pattern);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        tableModel.addRow(new Object[]{
                            rs.getString("MaSV"),
                            rs.getString("HoTen"),
                            rs.getString("NgaySinh"),
                            rs.getString("GioiTinh"),
                            rs.getString("Lop"),
                            rs.getFloat("DiemTB")
                        });
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu: " + e.getMessage());
        }
    }

    private void themSinhVien() {
        if (!validateInput()) return;
        String sql = "INSERT INTO SinhVien(MaSV, HoTen, NgaySinh, GioiTinh, Lop, DiemTB) VALUES(?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtMaSV.getText().trim());
            ps.setString(2, txtHoTen.getText().trim());
            ps.setString(3, txtNgaySinh.getText().trim());
            ps.setString(4, cboGioiTinh.getSelectedItem().toString());
            ps.setString(5, txtLop.getText().trim());
            ps.setFloat(6, Float.parseFloat(txtDiemTB.getText().trim()));
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Thêm sinh viên thành công!");
            loadData("");
            clearForm();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi thêm (có thể trùng Mã SV): " + e.getMessage());
        }
    }

    private void suaSinhVien() {
        if (txtMaSV.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hãy click chọn một sinh viên trên bảng để sửa!");
            return;
        }
        if (!validateInput()) return;
        String sql = "UPDATE SinhVien SET HoTen=?, NgaySinh=?, GioiTinh=?, Lop=?, DiemTB=? WHERE MaSV=?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtHoTen.getText().trim());
            ps.setString(2, txtNgaySinh.getText().trim());
            ps.setString(3, cboGioiTinh.getSelectedItem().toString());
            ps.setString(4, txtLop.getText().trim());
            ps.setFloat(5, Float.parseFloat(txtDiemTB.getText().trim()));
            ps.setString(6, txtMaSV.getText().trim());
            if (ps.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
                loadData("");
                clearForm();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi sửa: " + e.getMessage());
        }
    }

    private void xoaSinhVien() {
        String maSV = txtMaSV.getText().trim();
        if (maSV.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hãy chọn sinh viên cần xóa trên bảng!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Xóa sinh viên mã " + maSV + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM SinhVien WHERE MaSV=?";
            try (Connection conn = DatabaseHelper.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, maSV);
                if (ps.executeUpdate() > 0) {
                    JOptionPane.showMessageDialog(this, "Xóa thành công!");
                    loadData("");
                    clearForm();
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Lỗi xóa: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DoanQLSV().setVisible(true));
    }
}