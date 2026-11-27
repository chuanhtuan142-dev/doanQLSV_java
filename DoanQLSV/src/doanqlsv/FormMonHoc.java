package doanqlsv;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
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
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class FormMonHoc extends JFrame {

    private static final String FILE_NAME = "monhoc_data.txt";

    private JTextField txtMaMH;
    private JTextField txtTenMH;
    private JTextField txtSoTinChi;
    private JTextField txtGiangVien;
    private JTextField txtTimKiem;

    private JButton btnThem;
    private JButton btnSua;
    private JButton btnXoa;
    private JButton btnLamMoi;
    private JButton btnTimKiem;

    private JTable table;
    private DefaultTableModel tableModel;

    private static class MonHoc {
        String maMH;
        String tenMH;
        String soTinChi;
        String giangVien;

        MonHoc(String maMH, String tenMH, String soTinChi, String giangVien) {
            this.maMH = maMH;
            this.tenMH = tenMH;
            this.soTinChi = soTinChi;
            this.giangVien = giangVien;
        }
    }

    public FormMonHoc() {
        setTitle("FORM 2 - QUẢN LÝ MÔN HỌC");
        setSize(820, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initComponents();
        loadData("");
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        JLabel lblTitle = new JLabel("QUẢN LÝ THÔNG TIN MÔN HỌC", JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(new Color(15, 76, 129));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(12, 10, 4, 10));
        add(lblTitle, BorderLayout.NORTH);

        JPanel pnlCenter = new JPanel(new BorderLayout(8, 8));
        pnlCenter.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));

        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createTitledBorder("Thông tin môn học"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtMaMH = new JTextField(15);
        txtTenMH = new JTextField(20);
        txtSoTinChi = new JTextField(15);
        txtGiangVien = new JTextField(20);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        pnlForm.add(new JLabel("Mã môn học:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        pnlForm.add(txtMaMH, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        pnlForm.add(new JLabel("Tên môn học:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        pnlForm.add(txtTenMH, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        pnlForm.add(new JLabel("Số tín chỉ:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        pnlForm.add(txtSoTinChi, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        pnlForm.add(new JLabel("Giảng viên:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        pnlForm.add(txtGiangVien, gbc);

        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        btnThem = new JButton("Thêm");
        btnSua = new JButton("Sửa");
        btnXoa = new JButton("Xóa");
        btnLamMoi = new JButton("Làm mới");
        txtTimKiem = new JTextField(16);
        btnTimKiem = new JButton("Tìm kiếm");

        pnlActions.add(btnThem);
        pnlActions.add(btnSua);
        pnlActions.add(btnXoa);
        pnlActions.add(btnLamMoi);
        pnlActions.add(new JLabel("| Tìm (Mã/Tên):"));
        pnlActions.add(txtTimKiem);
        pnlActions.add(btnTimKiem);

        JPanel pnlTopGroup = new JPanel(new BorderLayout(6, 6));
        pnlTopGroup.add(pnlForm, BorderLayout.CENTER);
        pnlTopGroup.add(pnlActions, BorderLayout.SOUTH);

        pnlCenter.add(pnlTopGroup, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"Mã MH", "Tên môn học", "Số tín chỉ", "Giảng viên"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        pnlCenter.add(new JScrollPane(table), BorderLayout.CENTER);

        add(pnlCenter, BorderLayout.CENTER);

        btnThem.addActionListener(e -> themMonHoc());
        btnSua.addActionListener(e -> suaMonHoc());
        btnXoa.addActionListener(e -> xoaMonHoc());
        btnLamMoi.addActionListener(e -> {
            clearForm();
            loadData("");
        });
        btnTimKiem.addActionListener(e -> loadData(txtTimKiem.getText().trim()));

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtMaMH.setText(String.valueOf(tableModel.getValueAt(row, 0)));
                    txtTenMH.setText(String.valueOf(tableModel.getValueAt(row, 1)));
                    txtSoTinChi.setText(String.valueOf(tableModel.getValueAt(row, 2)));
                    txtGiangVien.setText(String.valueOf(tableModel.getValueAt(row, 3)));
                    txtMaMH.setEditable(false);
                }
            }
        });
    }

    private boolean validateInput(boolean checkTinChi) {
        String ma = txtMaMH.getText().trim();
        String ten = txtTenMH.getText().trim();
        String tcStr = txtSoTinChi.getText().trim();

        if (ma.isEmpty() || ten.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ Mã môn học và Tên môn học!");
            return false;
        }
        if (checkTinChi) {
            try {
                int tc = Integer.parseInt(tcStr);
                if (tc <= 0 || tc > 15) {
                    JOptionPane.showMessageDialog(this, "Số tín chỉ phải là số nguyên từ 1 đến 15!");
                    return false;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Số tín chỉ phải là số nguyên hợp lệ!");
                return false;
            }
        }
        return true;
    }

    private void themMonHoc() {
        if (!validateInput(true)) {
            return;
        }
        String ma = txtMaMH.getText().trim();
        List<MonHoc> list = readAll();
        for (MonHoc mh : list) {
            if (mh.maMH.equalsIgnoreCase(ma)) {
                JOptionPane.showMessageDialog(this, "Mã môn học đã tồn tại!");
                return;
            }
        }
        list.add(new MonHoc(
                ma,
                txtTenMH.getText().trim(),
                txtSoTinChi.getText().trim(),
                txtGiangVien.getText().trim()
        ));
        writeAll(list);
        loadData("");
        clearForm();
        JOptionPane.showMessageDialog(this, "Thêm môn học thành công!");
    }

    private void suaMonHoc() {
        if (!validateInput(true)) {
            return;
        }
        String ma = txtMaMH.getText().trim();
        List<MonHoc> list = readAll();
        boolean updated = false;
        for (MonHoc mh : list) {
            if (mh.maMH.equalsIgnoreCase(ma)) {
                mh.tenMH = txtTenMH.getText().trim();
                mh.soTinChi = txtSoTinChi.getText().trim();
                mh.giangVien = txtGiangVien.getText().trim();
                updated = true;
                break;
            }
        }
        if (!updated) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy môn học cần sửa!");
            return;
        }
        writeAll(list);
        loadData("");
        clearForm();
        JOptionPane.showMessageDialog(this, "Cập nhật môn học thành công!");
    }

    private void xoaMonHoc() {
        String ma = txtMaMH.getText().trim();
        if (ma.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn môn học cần xóa!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn xóa môn học [" + ma + "]?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        List<MonHoc> list = readAll();
        boolean removed = list.removeIf(mh -> mh.maMH.equalsIgnoreCase(ma));
        if (!removed) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy môn học để xóa!");
            return;
        }
        writeAll(list);
        loadData("");
        clearForm();
        JOptionPane.showMessageDialog(this, "Xóa môn học thành công!");
    }

    private void loadData(String keyword) {
        tableModel.setRowCount(0);
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();
        for (MonHoc mh : readAll()) {
            if (kw.isEmpty()
                    || mh.maMH.toLowerCase().contains(kw)
                    || mh.tenMH.toLowerCase().contains(kw)
                    || mh.giangVien.toLowerCase().contains(kw)) {
                tableModel.addRow(new Object[]{mh.maMH, mh.tenMH, mh.soTinChi, mh.giangVien});
            }
        }
    }

    private void clearForm() {
        txtMaMH.setText("");
        txtTenMH.setText("");
        txtSoTinChi.setText("");
        txtGiangVien.setText("");
        txtTimKiem.setText("");
        txtMaMH.setEditable(true);
        table.clearSelection();
        txtMaMH.requestFocus();
    }

    private List<MonHoc> readAll() {
        List<MonHoc> list = new ArrayList<>();
        File f = new File(FILE_NAME);
        if (!f.exists()) {
            return list;
        }
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length >= 4) {
                    list.add(new MonHoc(parts[0], parts[1], parts[2], parts[3]));
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi đọc dữ liệu môn học: " + ex.getMessage());
        }
        return list;
    }

    private void writeAll(List<MonHoc> list) {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(new File(FILE_NAME), false), StandardCharsets.UTF_8))) {
            for (MonHoc mh : list) {
                bw.write(sanitize(mh.maMH) + "|"
                        + sanitize(mh.tenMH) + "|"
                        + sanitize(mh.soTinChi) + "|"
                        + sanitize(mh.giangVien));
                bw.newLine();
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi ghi dữ liệu môn học: " + ex.getMessage());
        }
    }

    private String sanitize(String s) {
        return s == null ? "" : s.replace("|", "/").replace("\n", " ").replace("\r", "");
    }

    public static void main(String[] rgs) {
        SwingUtilities.invokeLater(() -> new FormMonHoc().setVisible(true));
    }
}