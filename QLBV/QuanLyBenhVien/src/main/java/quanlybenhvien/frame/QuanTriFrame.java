package quanlybenhvien.frame;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import quanlybenhvien.client.HospitalClient;
import quanlybenhvien.model.*;

public class QuanTriFrame extends JFrame {
    private HospitalClient client;

    // --- TAB 1: BỆNH NHÂN ---
    private JTable tableBenhNhan;
    private DefaultTableModel tableModelBN;
    private JTextField txtMaBN, txtHoTenBN, txtNgaySinhBN, txtGioiTinhBN, txtSDTBN, txtDiaChiBN;

    // --- TAB 2: BÁC SĨ (CẤP TÀI KHOẢN) ---
    private JTable tableBacSi;
    private DefaultTableModel tableModelBS;
    private JTextField txtMaBS, txtHoTenBS, txtChuyenKhoa, txtSDTBS, txtTrinhDoBS, txtTenTaiKhoan;
    private JPasswordField txtMatKhauBS;

    // --- TAB 3: LỊCH HẸN ---
    private JTable tableLichHen;
    private DefaultTableModel tableModelLH;

    public QuanTriFrame() {
        client = new HospitalClient("localhost", 8888);

        setTitle("HỆ THỐNG QUẢN LÝ BỆNH VIỆN - PHÂN HỆ QUẢN TRỊ VIÊN");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (client != null) client.closeConnection();
            }
        });

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.addTab("Quản Lý Bệnh Nhân", createBenhNhanPanel());
        tabbedPane.addTab("Quản Lý Bác Sĩ & Cấp Tài Khoản", createBacSiPanel());
        tabbedPane.addTab("Quản Lý Lịch Hẹn", createLichHenPanel());

        add(tabbedPane);

        taiDanhSachBenhNhan();
        taiDanhSachBacSi();
        taiDanhSachLichHen();
    }

    private JPanel createBenhNhanPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createTitledBorder("Thông Tin Bệnh Nhân"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtMaBN = new JTextField(14);
        txtHoTenBN = new JTextField(14);
        txtNgaySinhBN = new JTextField(14);
        txtGioiTinhBN = new JTextField(14);
        txtSDTBN = new JTextField(14);
        txtDiaChiBN = new JTextField(14);

        JLabel[] labels = { new JLabel("Mã Bệnh Nhân:"), new JLabel("Họ và Tên:"), new JLabel("Ngày Sinh:"), new JLabel("Giới Tính:"), new JLabel("Số Điện Thoại:"), new JLabel("Địa Chỉ:") };
        JTextField[] fields = { txtMaBN, txtHoTenBN, txtNgaySinhBN, txtGioiTinhBN, txtSDTBN, txtDiaChiBN };

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0;
            panelForm.add(labels[i], gbc);
            gbc.gridx = 1; gbc.weightx = 1.0;
            panelForm.add(fields[i], gbc);
        }

        JButton btnThem = new JButton("Thêm");
        JButton btnSua = new JButton("Sửa");
        JButton btnXoa = new JButton("Xóa");
        JButton btnReset = new JButton("Làm mới");

        JPanel panelBtns = new JPanel(new GridLayout(2, 2, 5, 5));
        panelBtns.add(btnThem); panelBtns.add(btnSua); panelBtns.add(btnXoa); panelBtns.add(btnReset);

        gbc.gridx = 0; gbc.gridy = labels.length; gbc.gridwidth = 2;
        panelForm.add(panelBtns, gbc);

        JPanel panelWestWrapper = new JPanel(new BorderLayout());
        panelWestWrapper.add(panelForm, BorderLayout.NORTH);
        mainPanel.add(panelWestWrapper, BorderLayout.WEST);

        tableModelBN = new DefaultTableModel(new String[]{"Mã BN", "Họ Tên", "Ngày Sinh", "Giới Tính", "SĐT", "Địa Chỉ"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tableBenhNhan = new JTable(tableModelBN);
        tableBenhNhan.setRowHeight(24);
        mainPanel.add(new JScrollPane(tableBenhNhan), BorderLayout.CENTER);

        tableBenhNhan.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tableBenhNhan.getSelectedRow();
                if (row >= 0) {
                    txtMaBN.setText(tableModelBN.getValueAt(row, 0).toString());
                    txtMaBN.setEditable(false);
                    txtHoTenBN.setText(tableModelBN.getValueAt(row, 1).toString());
                    txtNgaySinhBN.setText(tableModelBN.getValueAt(row, 2).toString());
                    txtGioiTinhBN.setText(tableModelBN.getValueAt(row, 3).toString());
                    txtSDTBN.setText(tableModelBN.getValueAt(row, 4).toString());
                    txtDiaChiBN.setText(tableModelBN.getValueAt(row, 5).toString());
                }
            }
        });

        btnThem.addActionListener(e -> {
            BenhNhan bn = new BenhNhan(txtMaBN.getText().trim(), txtHoTenBN.getText().trim(), txtNgaySinhBN.getText().trim(), txtGioiTinhBN.getText().trim(), txtSDTBN.getText().trim(), txtDiaChiBN.getText().trim());
            if (client.addBenhNhan(bn)) { JOptionPane.showMessageDialog(this, "Thêm Bệnh Nhân thành công!"); resetFormBN(); taiDanhSachBenhNhan(); }
        });
        btnSua.addActionListener(e -> {
            BenhNhan bn = new BenhNhan(txtMaBN.getText().trim(), txtHoTenBN.getText().trim(), txtNgaySinhBN.getText().trim(), txtGioiTinhBN.getText().trim(), txtSDTBN.getText().trim(), txtDiaChiBN.getText().trim());
            if (client.updateBenhNhan(bn)) { JOptionPane.showMessageDialog(this, "Cập nhật Bệnh Nhân thành công!"); resetFormBN(); taiDanhSachBenhNhan(); }
        });
        btnXoa.addActionListener(e -> {
            if (client.deleteBenhNhan(txtMaBN.getText().trim())) { JOptionPane.showMessageDialog(this, "Xóa Bệnh Nhân thành công!"); resetFormBN(); taiDanhSachBenhNhan(); }
        });
        btnReset.addActionListener(e -> resetFormBN());

        return mainPanel;
    }

    private JPanel createBacSiPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createTitledBorder("Thông Tin Bác Sĩ & Cấp Tài Khoản"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtMaBS = new JTextField(14);
        txtHoTenBS = new JTextField(14);
        txtChuyenKhoa = new JTextField(14);
        txtTrinhDoBS = new JTextField(14);
        txtSDTBS = new JTextField(14);
        txtTenTaiKhoan = new JTextField(14);
        txtMatKhauBS = new JPasswordField(14);

        JLabel[] labels = { 
            new JLabel("Mã Bác Sĩ:"), 
            new JLabel("Họ và Tên:"), 
            new JLabel("Chuyên Khoa:"), 
            new JLabel("Trình Độ:"), 
            new JLabel("Số Điện Thoại:"),
            new JLabel("Tài Khoản Đăng Nhập:"),
            new JLabel("Mật Khẩu Đăng Nhập:")
        };
        JComponent[] fields = { txtMaBS, txtHoTenBS, txtChuyenKhoa, txtTrinhDoBS, txtSDTBS, txtTenTaiKhoan, txtMatKhauBS };

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0;
            panelForm.add(labels[i], gbc);
            gbc.gridx = 1; gbc.weightx = 1.0;
            panelForm.add(fields[i], gbc);
        }

        JButton btnThemBS = new JButton("Thêm Bác Sĩ");
        JButton btnSuaBS = new JButton("Sửa");
        JButton btnXoaBS = new JButton("Xóa");
        JButton btnResetBS = new JButton("Làm mới");

        JPanel panelBtns = new JPanel(new GridLayout(2, 2, 5, 5));
        panelBtns.add(btnThemBS); panelBtns.add(btnSuaBS); panelBtns.add(btnXoaBS); panelBtns.add(btnResetBS);

        gbc.gridx = 0; gbc.gridy = labels.length; gbc.gridwidth = 2;
        panelForm.add(panelBtns, gbc);

        JPanel panelWestWrapper = new JPanel(new BorderLayout());
        panelWestWrapper.add(panelForm, BorderLayout.NORTH);
        mainPanel.add(panelWestWrapper, BorderLayout.WEST);

        tableModelBS = new DefaultTableModel(new String[]{"Mã BS", "Họ Tên", "Chuyên Khoa", "Trình Độ", "SĐT", "Tài Khoản"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tableBacSi = new JTable(tableModelBS);
        tableBacSi.setRowHeight(24);
        mainPanel.add(new JScrollPane(tableBacSi), BorderLayout.CENTER);

        tableBacSi.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tableBacSi.getSelectedRow();
                if (row >= 0) {
                    txtMaBS.setText(tableModelBS.getValueAt(row, 0).toString());
                    txtMaBS.setEditable(false);
                    txtHoTenBS.setText(tableModelBS.getValueAt(row, 1) != null ? tableModelBS.getValueAt(row, 1).toString() : "");
                    txtChuyenKhoa.setText(tableModelBS.getValueAt(row, 2) != null ? tableModelBS.getValueAt(row, 2).toString() : "");
                    txtTrinhDoBS.setText(tableModelBS.getValueAt(row, 3) != null ? tableModelBS.getValueAt(row, 3).toString() : "");
                    txtSDTBS.setText(tableModelBS.getValueAt(row, 4) != null ? tableModelBS.getValueAt(row, 4).toString() : "");
                    txtTenTaiKhoan.setText(tableModelBS.getValueAt(row, 5) != null ? tableModelBS.getValueAt(row, 5).toString() : "");
                    txtMatKhauBS.setText("");
                }
            }
        });

        btnThemBS.addActionListener(e -> {
            String maBS = txtMaBS.getText().trim();
            String hoTen = txtHoTenBS.getText().trim();
            String user = txtTenTaiKhoan.getText().trim();
            String pass = new String(txtMatKhauBS.getPassword()).trim();

            if (maBS.isEmpty() || hoTen.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ Mã BS, Họ tên, Tài khoản và Mật khẩu!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            BacSi bs = new BacSi(maBS, hoTen, "", "", txtSDTBS.getText().trim(), "", txtChuyenKhoa.getText().trim(), txtTrinhDoBS.getText().trim(), user, pass);
            if (client.addBacSi(bs)) { 
                JOptionPane.showMessageDialog(this, "Đã thêm Bác sĩ & Cấp tài khoản đăng nhập thành công!"); 
                resetFormBS(); 
                taiDanhSachBacSi(); 
            } else {
                JOptionPane.showMessageDialog(this, "Lỗi thêm Bác sĩ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnSuaBS.addActionListener(e -> {
            String maBS = txtMaBS.getText().trim();
            if (maBS.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn Bác sĩ cần sửa!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String passNew = new String(txtMatKhauBS.getPassword()).trim();
            if (passNew.isEmpty()) {
                List<BacSi> ds = client.getAllBacSi();
                if (ds != null) {
                    for (BacSi bs : ds) {
                        if (maBS.equalsIgnoreCase(bs.getMaNguoi())) {
                            passNew = bs.getMatKhau();
                            break;
                        }
                    }
                }
            }

            BacSi bs = new BacSi(
                maBS,
                txtHoTenBS.getText().trim(),
                "", "",
                txtSDTBS.getText().trim(),
                "",
                txtChuyenKhoa.getText().trim(),
                txtTrinhDoBS.getText().trim(),
                txtTenTaiKhoan.getText().trim(),
                passNew
            );

            if (client.updateBacSi(bs)) { 
                JOptionPane.showMessageDialog(this, "Cập nhật thông tin Bác sĩ thành công!"); 
                resetFormBS(); 
                taiDanhSachBacSi(); 
            } else {
                JOptionPane.showMessageDialog(this, "Lỗi cập nhật Bác sĩ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnXoaBS.addActionListener(e -> {
            String maBS = txtMaBS.getText().trim();
            if (maBS.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn Bác sĩ cần xóa!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Xác nhận xóa Bác sĩ " + maBS + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (client.deleteBacSi(maBS)) { 
                    JOptionPane.showMessageDialog(this, "Đã xóa Bác sĩ thành công!"); 
                    resetFormBS(); 
                    taiDanhSachBacSi(); 
                } else {
                    JOptionPane.showMessageDialog(this, "Xóa Bác sĩ thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnResetBS.addActionListener(e -> resetFormBS());

        return mainPanel;
    }

    private JPanel createLichHenPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        tableModelLH = new DefaultTableModel(new String[]{"Mã Lịch Hẹn", "Ngày Hẹn", "Bệnh Nhân", "Bác Sĩ Tiếp Nhận", "Ghi Chú"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tableLichHen = new JTable(tableModelLH);
        tableLichHen.setRowHeight(24);
        mainPanel.add(new JScrollPane(tableLichHen), BorderLayout.CENTER);
        return mainPanel;
    }

    private void taiDanhSachBenhNhan() {
        tableModelBN.setRowCount(0);
        List<BenhNhan> ds = client.getAllBenhNhan();
        if (ds != null) {
            for (BenhNhan bn : ds) {
                tableModelBN.addRow(new Object[]{
                    bn.getMaNguoi(), bn.getHoTen(), bn.getNgaySinh(), bn.getGioiTinh(), bn.getSoDienThoai(), bn.getDiaChi()
                });
            }
        }
    }

    private void taiDanhSachBacSi() {
        tableModelBS.setRowCount(0);
        List<BacSi> ds = client.getAllBacSi();
        if (ds != null) {
            for (BacSi bs : ds) {
                tableModelBS.addRow(new Object[]{
                    bs.getMaNguoi(), 
                    bs.getHoTen(), 
                    bs.getChuyenKhoa(), 
                    bs.getTrinhDo(), 
                    bs.getSoDienThoai(), 
                    (bs.getTenTaiKhoan() != null ? bs.getTenTaiKhoan() : "")
                });
            }
        }
    }

    private void taiDanhSachLichHen() {
        tableModelLH.setRowCount(0);
        List<LichHen> ds = client.getAllLichHen();
        if (ds != null) {
            for (LichHen lh : ds) {
                String tenBN = (lh.getBenhNhan() != null && lh.getBenhNhan().getHoTen() != null) ? lh.getBenhNhan().getHoTen() : "N/A";
                String tenBS = (lh.getBacSi() != null && lh.getBacSi().getHoTen() != null) ? lh.getBacSi().getHoTen() : "N/A";
                tableModelLH.addRow(new Object[]{
                    lh.getMaLichHen(), 
                    lh.getNgayHen(), 
                    tenBN, 
                    tenBS, 
                    lh.getGhiChu()
                });
            }
        }
    }

    private void resetFormBN() {
        txtMaBN.setText(""); txtMaBN.setEditable(true);
        txtHoTenBN.setText(""); txtNgaySinhBN.setText("");
        txtGioiTinhBN.setText(""); txtSDTBN.setText(""); txtDiaChiBN.setText("");
        tableBenhNhan.clearSelection();
    }

    private void resetFormBS() {
        txtMaBS.setText(""); txtMaBS.setEditable(true);
        txtHoTenBS.setText(""); txtChuyenKhoa.setText("");
        txtTrinhDoBS.setText(""); txtSDTBS.setText("");
        txtTenTaiKhoan.setText(""); txtMatKhauBS.setText("");
        tableBacSi.clearSelection();
    }
}