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
import java.util.Locale;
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

public class FormDiem extends JFrame {

    private static final String FILE_NAME = "diem_data.txt";

    private JTextField txtMaSV;
    private JTextField txtMaMH;
    private JTextField txtDiemQT;
    private JTextField txtDiemThi;
    private JTextField txtDiemTongKet;
    private JTextField txtTimKiem;

    private JButton btnThem;
    private JButton btnSua;
    private JButton btnXoa;
    private JButton btnLamMoi;
    private JButton btnTimKiem;

    private JTable table;
    private DefaultTableModel tableModel;

    private static class BanDiem {
        String maSV;
        String maMH;
        String diemQT;
        String diemThi;
        String diemTongKet;

        BanDiem(String maSV, String maMH, String diemQT, String diemThi, String diemTongKet) {
            this.maSV = maSV;
            this.maMH = maMH;
            this.diemQT = diemQT;
            this.diemThi = diemThi;
            this.diemTongKet = diemTongKet;
        }
    }

    public FormDiem() {
        setTitle("FORM 3 - QUẢN LÝ ĐIỂM SINH VIÊN");
        setSize(860, 540);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initComponents();
        loadData("");
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        JLabel lblTitle = new JLabel("QUẢN LÝ ĐIỂM SINH VIÊN", JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(new Color(15, 76, 129));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(12, 10, 4, 10));
        add(lblTitle, BorderLayout.NORTH);

        JPanel pnlCenter = new JPanel(new BorderLayout(8, 8));
        pnlCenter.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));

        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createTitledBorder("Thông tin điểm (Tổng kết = 0.3 * QT + 0.7 * Thi)"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtMaSV = new JTextField(15);
        txtMaMH = new JTextField(15);
        txtDiemQT = new JTextField(15);
        txtDiemThi = new JTextField(15);
        txtDiemTongKet = new JTextField(15);
        txtDiemTongKet.setEditable(false);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        pnlForm.add(new JLabel("Mã sinh viên:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        pnlForm.add(txtMaSV, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        pnlForm.add(new JLabel("Mã môn học:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        pnlForm.add(txtMaMH, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        pnlForm.add(new JLabel("Điểm quá trình:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        pnlForm.add(txtDiemQT, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        pnlForm.add(new JLabel("Điểm thi:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        pnlForm.add(txtDiemThi, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        pnlForm.add(new JLabel("Điểm tổng kết:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        pnlForm.add(txtDiemTongKet, gbc);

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
        pnlActions.add(new JLabel("| Tìm (Mã SV/Mã MH):"));
        pnlActions.add(txtTimKiem);
        pnlActions.add(btnTimKiem);

        JPanel pnlTopGroup = new JPanel(new BorderLayout(6, 6));
        pnlTopGroup.add(pnlForm, BorderLayout.CENTER);
        pnlTopGroup.add(pnlActions, BorderLayout.SOUTH);

        pnlCenter.add(pnlTopGroup, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"Mã SV", "Mã MH", "Điểm QT", "Điểm thi", "Điểm tổng kết"}, 0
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

        btnThem.addActionListener(e -> themDiem());
        btnSua.addActionListener(e -> suaDiem());
        btnXoa.addActionListener(e -> xoaDiem());
        btnLamMoi.addActionListener(e -> {
            clearForm();
            loadData("");
        });
        btnTimKiem.addActionListener(e -> loadData(txtTimKiem.getText().trim()));

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtMaSV.setText(String.valueOf(tableModel.getValueAt(row, 0)));
                    txtMaMH.setText(String.valueOf(tableModel.getValueAt(row, 1)));
                    txtDiemQT.setText(String.valueOf(tableModel.getValueAt(row, 2)));
                    txtDiemThi.setText(String.valueOf(tableModel.getValueAt(row, 3)));
                    txtDiemTongKet.setText(String.valueOf(tableModel.getValueAt(row, 4)));
                    txtMaSV.setEditable(false);
                    txtMaMH.setEditable(false);
                }
            }
        });
    }

    private Double tinhTongKet(String qtStr, String thiStr) {
        try {
            double qt = Double.parseDouble(qtStr.trim());
            double thi = Double.parseDouble(thiStr.trim());
            if (qt < 0 || qt > 10 || thi < 0 || thi > 10) {
                JOptionPane.showMessageDialog(this, "Điểm quá trình và điểm thi phải nằm trong khoảng 0 đến 10!");
                return null;
            }
            return Math.round((0.3 * qt + 0.7 * thi) * 100.0) / 100.0;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Điểm quá trình và điểm thi phải là số hợp lệ!");
            return null;
        }
    }

    private void themDiem() {
        String maSV = txtMaSV.getText().trim();
        String maMH = txtMaMH.getText().trim();
        if (maSV.isEmpty() || maMH.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ Mã sinh viên và Mã môn học!");
            return;
        }
        Double tk = tinhTongKet(txtDiemQT.getText(), txtDiemThi.getText());
        if (tk == null) {
            return;
        }

        List<BanDiem> list = readAll();
        for (BanDiem bd : list) {
            if (bd.maSV.equalsIgnoreCase(maSV) && bd.maMH.equalsIgnoreCase(maMH)) {
                JOptionPane.showMessageDialog(this, "Sinh viên này đã có điểm cho môn học này!");
                return;
            }
        }

        String tkStr = String.format(Locale.US, "%.2f", tk);
        txtDiemTongKet.setText(tkStr);
        list.add(new BanDiem(
                maSV,
                maMH,
                txtDiemQT.getText().trim(),
                txtDiemThi.getText().trim(),
                tkStr
        ));
        writeAll(list);
        loadData("");
        clearForm();
        JOptionPane.showMessageDialog(this, "Thêm điểm thành công!");
    }

    private void suaDiem() {
        String maSV = txtMaSV.getText().trim();
        String maMH = txtMaMH.getText().trim();
        if (maSV.isEmpty() || maMH.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn bản ghi điểm cần sửa!");
            return;
        }
        Double tk = tinhTongKet(txtDiemQT.getText(), txtDiemThi.getText());
        if (tk == null) {
            return;
        }

        String tkStr = String.format(Locale.US, "%.2f", tk);
        List<BanDiem> list = readAll();
        boolean updated = false;
        for (BanDiem bd : list) {
            if (bd.maSV.equalsIgnoreCase(maSV) && bd.maMH.equalsIgnoreCase(maMH)) {
                bd.diemQT = txtDiemQT.getText().trim();
                bd.diemThi = txtDiemThi.getText().trim();
                bd.diemTongKet = tkStr;
                updated = true;
                break;
            }
        }
        if (!updated) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy bản ghi điểm để sửa!");
            return;
        }
        writeAll(list);
        loadData("");
        clearForm();
        JOptionPane.showMessageDialog(this, "Cập nhật điểm thành công!");
    }

    private void xoaDiem() {
        String maSV = txtMaSV.getText().trim();
        String maMH = txtMaMH.getText().trim();
        if (maSV.isEmpty() || maMH.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn bản ghi điểm cần xóa!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Xóa điểm của SV [" + maSV + "] môn [" + maMH + "]?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        List<BanDiem> list = readAll();
        boolean removed = list.removeIf(bd -> bd.maSV.equalsIgnoreCase(maSV) && bd.maMH.equalsIgnoreCase(maMH));
        if (!removed) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy bản ghi điểm để xóa!");
            return;
        }
        writeAll(list);
        loadData("");
        clearForm();
        JOptionPane.showMessageDialog(this, "Xóa điểm thành công!");
    }

    private void loadData(String keyword) {
        tableModel.setRowCount(0);
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();
        for (BanDiem bd : readAll()) {
            if (kw.isEmpty()
                    || bd.maSV.toLowerCase().contains(kw)
                    || bd.maMH.toLowerCase().contains(kw)) {
                tableModel.addRow(new Object[]{bd.maSV, bd.maMH, bd.diemQT, bd.diemThi, bd.diemTongKet});
            }
        }
    }

    private void clearForm() {
        txtMaSV.setText("");
        txtMaMH.setText("");
        txtDiemQT.setText("");
        txtDiemThi.setText("");
        txtDiemTongKet.setText("");
        txtTimKiem.setText("");
        txtMaSV.setEditable(true);
        txtMaMH.setEditable(true);
        table.clearSelection();
        txtMaSV.requestFocus();
    }

    private List<BanDiem> readAll() {
        List<BanDiem> list = new ArrayList<>();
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
                if (parts.length >= 5) {
                    list.add(new BanDiem(parts[0], parts[1], parts[2], parts[3], parts[4]));
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi đọc dữ liệu điểm: " + ex.getMessage());
        }
        return list;
    }

    private void writeAll(List<BanDiem> list) {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(new File(FILE_NAME), false), StandardCharsets.UTF_8))) {
            for (BanDiem bd : list) {
                bw.write(sanitize(bd.maSV) + "|"
                        + sanitize(bd.maMH) + "|"
                        + sanitize(bd.diemQT) + "|"
                        + sanitize(bd.diemThi) + "|"
                        + sanitize(bd.diemTongKet));
                bw.newLine();
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi ghi dữ liệu điểm: " + ex.getMessage());
        }
    }

    private String sanitize(String s) {
        return s == null ? "" : s.replace("|", "/").replace("\n", " ").replace("\r", "");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormDiem().setVisible(true));
    }
}