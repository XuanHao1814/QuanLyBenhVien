package quanlybenhvien.frame;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import quanlybenhvien.client.HospitalClient;
import quanlybenhvien.model.BacSi;
import quanlybenhvien.model.BenhNhan;
import quanlybenhvien.model.LichHen;

public class LeTanFrame extends JFrame {
    private HospitalClient client;

    // --- TAB 1: QUẢN LÝ BỆNH NHÂN ---
    private JTable tblBenhNhan;
    private DefaultTableModel modelBenhNhan;
    private JTextField txtMaBN, txtHoTen, txtNgaySinh, txtSDT, txtDiaChi;
    private JComboBox<String> cbGioiTinh;
    private JButton btnThemBN, btnSuaBN, btnXoaBN, btnLamMoiBN;

    // --- TAB 2: ĐẶT LỊCH HẸN & LỊCH BÁC SĨ ---
    private JTable tblLichHen, tblBacSi;
    private DefaultTableModel modelLichHen, modelBacSi;
    private JTextField txtMaLH, txtNgayHen, txtGhiChuLH;
    private JComboBox<String> cbBenhNhanLH, cbBacSiLH, cbCaKham;
    private JButton btnTaoLichHen, btnXoaLichHen, btnLamMoiLH;

    public LeTanFrame() {
        client = new HospitalClient("localhost", 8888);

        setTitle("QUẢN LÝ LỄ TÂN - TIẾP ĐÓN & ĐẶT LỊCH HẸN");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 12));

        tabbedPane.addTab("Tiếp đón Bệnh nhân", createBenhNhanPanel());
        tabbedPane.addTab("Đặt lịch hẹn & Lịch Bác sĩ", createLichHenPanel());

        add(tabbedPane);

        loadDataBenhNhan();
        loadDataLichHen();
        loadDataBacSi();
    }

    private JPanel createBenhNhanPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel pnlInput = new JPanel(new GridBagLayout());
        pnlInput.setBorder(BorderFactory.createTitledBorder("Thông tin bệnh nhân"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtMaBN = new JTextField(12);
        txtHoTen = new JTextField(12);
        txtNgaySinh = new JTextField(12);
        txtSDT = new JTextField(12);
        txtDiaChi = new JTextField(12);
        cbGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ"});

        gbc.gridx = 0; gbc.gridy = 0; pnlInput.add(new JLabel("Mã bệnh nhân:"), gbc);
        gbc.gridx = 1; pnlInput.add(txtMaBN, gbc);
        gbc.gridx = 2; pnlInput.add(new JLabel("Họ và tên:"), gbc);
        gbc.gridx = 3; pnlInput.add(txtHoTen, gbc);

        gbc.gridx = 0; gbc.gridy = 1; pnlInput.add(new JLabel("Ngày sinh (dd/MM/yyyy):"), gbc);
        gbc.gridx = 1; pnlInput.add(txtNgaySinh, gbc);
        gbc.gridx = 2; pnlInput.add(new JLabel("Giới tính:"), gbc);
        gbc.gridx = 3; pnlInput.add(cbGioiTinh, gbc);

        gbc.gridx = 0; gbc.gridy = 2; pnlInput.add(new JLabel("Số điện thoại:"), gbc);
        gbc.gridx = 1; pnlInput.add(txtSDT, gbc);
        gbc.gridx = 2; pnlInput.add(new JLabel("Địa chỉ:"), gbc);
        gbc.gridx = 3; pnlInput.add(txtDiaChi, gbc);

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnThemBN = new JButton("Thêm mới");
        btnSuaBN = new JButton("Cập nhật");
        btnXoaBN = new JButton("Xóa");
        btnLamMoiBN = new JButton("Làm mới");

        pnlButtons.add(btnThemBN);
        pnlButtons.add(btnSuaBN);
        pnlButtons.add(btnXoaBN);
        pnlButtons.add(btnLamMoiBN);

        JPanel pnlNorth = new JPanel(new BorderLayout());
        pnlNorth.add(pnlInput, BorderLayout.CENTER);
        pnlNorth.add(pnlButtons, BorderLayout.SOUTH);
        panel.add(pnlNorth, BorderLayout.NORTH);

        modelBenhNhan = new DefaultTableModel(new String[]{"Mã BN", "Họ tên", "Ngày sinh", "Giới tính", "SĐT", "Địa chỉ"}, 0);
        tblBenhNhan = new JTable(modelBenhNhan);
        JScrollPane scrollPane = new JScrollPane(tblBenhNhan);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Danh sách Bệnh nhân"));
        panel.add(scrollPane, BorderLayout.CENTER);

        btnThemBN.addActionListener(e -> themBenhNhan());
        btnSuaBN.addActionListener(e -> suaBenhNhan());
        btnXoaBN.addActionListener(e -> xoaBenhNhan());
        btnLamMoiBN.addActionListener(e -> clearFieldsBenhNhan());
        tblBenhNhan.getSelectionModel().addListSelectionListener(e -> fillFieldsBenhNhan());

        return panel;
    }

    private JPanel createLichHenPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createTitledBorder("Thông tin đặt lịch hẹn"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtMaLH = new JTextField(10);
        txtNgayHen = new JTextField(10);
        txtGhiChuLH = new JTextField(12);
        cbBenhNhanLH = new JComboBox<>();
        cbBacSiLH = new JComboBox<>();
        cbCaKham = new JComboBox<>(new String[]{"Sáng (07:30 - 11:30)", "Chiều (13:30 - 17:00)"});

        gbc.gridx = 0; gbc.gridy = 0; pnlForm.add(new JLabel("Mã lịch hẹn:"), gbc);
        gbc.gridx = 1; pnlForm.add(txtMaLH, gbc);
        gbc.gridx = 2; pnlForm.add(new JLabel("Chọn Bệnh nhân:"), gbc);
        gbc.gridx = 3; pnlForm.add(cbBenhNhanLH, gbc);

        gbc.gridx = 0; gbc.gridy = 1; pnlForm.add(new JLabel("Chọn Bác sĩ:"), gbc);
        gbc.gridx = 1; pnlForm.add(cbBacSiLH, gbc);
        gbc.gridx = 2; pnlForm.add(new JLabel("Ngày hẹn (dd/MM/yyyy):"), gbc);
        gbc.gridx = 3; pnlForm.add(txtNgayHen, gbc);

        gbc.gridx = 0; gbc.gridy = 2; pnlForm.add(new JLabel("Ca khám:"), gbc);
        gbc.gridx = 1; pnlForm.add(cbCaKham, gbc);
        gbc.gridx = 2; pnlForm.add(new JLabel("Ghi chú / Lý do khám:"), gbc);
        gbc.gridx = 3; pnlForm.add(txtGhiChuLH, gbc);

        JPanel pnlBtnLH = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnTaoLichHen = new JButton("Tạo lịch hẹn");
        btnXoaLichHen = new JButton("Hủy lịch hẹn");
        btnLamMoiLH = new JButton("Làm mới");
        pnlBtnLH.add(btnTaoLichHen);
        pnlBtnLH.add(btnXoaLichHen);
        pnlBtnLH.add(btnLamMoiLH);

        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.add(pnlForm, BorderLayout.CENTER);
        pnlTop.add(pnlBtnLH, BorderLayout.SOUTH);
        panel.add(pnlTop, BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.5);

        modelBacSi = new DefaultTableModel(new String[]{"Mã Bác sĩ", "Họ tên", "Chuyên khoa", "Trình độ"}, 0);
        tblBacSi = new JTable(modelBacSi);
        JScrollPane scBacSi = new JScrollPane(tblBacSi);
        scBacSi.setBorder(BorderFactory.createTitledBorder("Danh sách Bác sĩ trực / Chuyên khoa"));

        modelLichHen = new DefaultTableModel(new String[]{"Mã LH", "Bệnh nhân", "Bác sĩ", "Ngày hẹn", "Ghi chú"}, 0);
        tblLichHen = new JTable(modelLichHen);
        JScrollPane scLichHen = new JScrollPane(tblLichHen);
        scLichHen.setBorder(BorderFactory.createTitledBorder("Danh sách Cuộc hẹn khám"));

        splitPane.setTopComponent(scBacSi);
        splitPane.setBottomComponent(scLichHen);
        panel.add(splitPane, BorderLayout.CENTER);

        btnTaoLichHen.addActionListener(e -> taoLichHen());
        btnXoaLichHen.addActionListener(e -> xoaLichHen());
        btnLamMoiLH.addActionListener(e -> {
            loadDataLichHen();
            loadDataBacSi();
            loadDataBenhNhan();
        });

        return panel;
    }

    private void loadDataBenhNhan() {
        modelBenhNhan.setRowCount(0);
        cbBenhNhanLH.removeAllItems();
        List<BenhNhan> list = client.getAllBenhNhan();
        if (list != null) {
            for (BenhNhan bn : list) {
                modelBenhNhan.addRow(new Object[]{
                    bn.getMaNguoi(), bn.getHoTen(), bn.getNgaySinh(),
                    bn.getGioiTinh(), bn.getSoDienThoai(), bn.getDiaChi()
                });
                cbBenhNhanLH.addItem(bn.getMaNguoi() + " - " + bn.getHoTen());
            }
        }
    }

    private void loadDataBacSi() {
        modelBacSi.setRowCount(0);
        cbBacSiLH.removeAllItems();
        List<BacSi> list = client.getAllBacSi();
        if (list != null) {
            for (BacSi bs : list) {
                modelBacSi.addRow(new Object[]{
                    bs.getMaNguoi(), bs.getHoTen(), bs.getChuyenKhoa(), bs.getTrinhDo()
                });
                cbBacSiLH.addItem(bs.getMaNguoi() + " - " + bs.getHoTen() + " (" + bs.getChuyenKhoa() + ")");
            }
        }
    }

    private void loadDataLichHen() {
        modelLichHen.setRowCount(0);
        List<LichHen> list = client.getAllLichHen();
        if (list != null) {
            for (LichHen lh : list) {
                String tenBN = (lh.getBenhNhan() != null && lh.getBenhNhan().getHoTen() != null) ? lh.getBenhNhan().getHoTen() : "N/A";
                String tenBS = (lh.getBacSi() != null && lh.getBacSi().getHoTen() != null) ? lh.getBacSi().getHoTen() : "N/A";
                modelLichHen.addRow(new Object[]{
                    lh.getMaLichHen(), tenBN, tenBS, lh.getNgayHen(), lh.getGhiChu()
                });
            }
        }
    }

    private void taoLichHen() {
        String maLH = txtMaLH.getText().trim();
        String ngayHen = txtNgayHen.getText().trim();
        String caKham = (String) cbCaKham.getSelectedItem();
        String ghiChu = txtGhiChuLH.getText().trim() + " [" + caKham + "]";

        if (maLH.isEmpty() || ngayHen.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng điền đầy đủ Mã lịch hẹn và Ngày hẹn!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (cbBenhNhanLH.getSelectedItem() == null || cbBacSiLH.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn Bệnh nhân và Bác sĩ!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String maBN = cbBenhNhanLH.getSelectedItem().toString().split(" - ")[0];
        String maBS = cbBacSiLH.getSelectedItem().toString().split(" - ")[0];

        BenhNhan selectedBN = null;
        for (BenhNhan bn : client.getAllBenhNhan()) {
            if (bn.getMaNguoi().equalsIgnoreCase(maBN)) {
                selectedBN = bn;
                break;
            }
        }

        BacSi selectedBS = null;
        for (BacSi bs : client.getAllBacSi()) {
            if (bs.getMaNguoi().equalsIgnoreCase(maBS)) {
                selectedBS = bs;
                break;
            }
        }

        LichHen lh = new LichHen(maLH, ngayHen, selectedBN, selectedBS, ghiChu);
        if (client.addLichHen(lh)) {
            JOptionPane.showMessageDialog(this, "Đặt lịch hẹn thành công!");
            loadDataLichHen();
            txtMaLH.setText("");
            txtNgayHen.setText("");
            txtGhiChuLH.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "Đặt lịch hẹn thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xoaLichHen() {
        int row = tblLichHen.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn lịch hẹn từ bảng để xóa!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String maLH = modelLichHen.getValueAt(row, 0).toString();
        int confirm = JOptionPane.showConfirmDialog(this, "Xác nhận xóa lịch hẹn " + maLH + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (client.deleteLichHen(maLH)) {
                JOptionPane.showMessageDialog(this, "Hủy lịch hẹn thành công!");
                loadDataLichHen();
            } else {
                JOptionPane.showMessageDialog(this, "Hủy lịch hẹn thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void themBenhNhan() {
        if (txtMaBN.getText().trim().isEmpty() || txtHoTen.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Mã và Họ tên bệnh nhân!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        BenhNhan bn = new BenhNhan(
            txtMaBN.getText().trim(),
            txtHoTen.getText().trim(),
            txtNgaySinh.getText().trim(),
            (String) cbGioiTinh.getSelectedItem(),
            txtSDT.getText().trim(),
            txtDiaChi.getText().trim()
        );
        if (client.addBenhNhan(bn)) {
            JOptionPane.showMessageDialog(this, "Thêm bệnh nhân thành công!");
            loadDataBenhNhan();
            clearFieldsBenhNhan();
        } else {
            JOptionPane.showMessageDialog(this, "Lỗi thêm bệnh nhân!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void suaBenhNhan() {
        if (txtMaBN.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn Bệnh nhân cần sửa!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        BenhNhan bn = new BenhNhan(
            txtMaBN.getText().trim(),
            txtHoTen.getText().trim(),
            txtNgaySinh.getText().trim(),
            (String) cbGioiTinh.getSelectedItem(),
            txtSDT.getText().trim(),
            txtDiaChi.getText().trim()
        );
        if (client.updateBenhNhan(bn)) {
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            loadDataBenhNhan();
            clearFieldsBenhNhan();
        } else {
            JOptionPane.showMessageDialog(this, "Lỗi cập nhật!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xoaBenhNhan() {
        String maBN = txtMaBN.getText().trim();
        if (maBN.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Mã bệnh nhân để xóa!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Xác nhận xóa bệnh nhân " + maBN + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (client.deleteBenhNhan(maBN)) {
                JOptionPane.showMessageDialog(this, "Xóa thành công!");
                loadDataBenhNhan();
                clearFieldsBenhNhan();
            } else {
                JOptionPane.showMessageDialog(this, "Xóa thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void fillFieldsBenhNhan() {
        int row = tblBenhNhan.getSelectedRow();
        if (row >= 0) {
            txtMaBN.setText(modelBenhNhan.getValueAt(row, 0).toString());
            txtHoTen.setText(modelBenhNhan.getValueAt(row, 1).toString());
            txtNgaySinh.setText(modelBenhNhan.getValueAt(row, 2).toString());
            cbGioiTinh.setSelectedItem(modelBenhNhan.getValueAt(row, 3).toString());
            txtSDT.setText(modelBenhNhan.getValueAt(row, 4).toString());
            txtDiaChi.setText(modelBenhNhan.getValueAt(row, 5).toString());
        }
    }

    private void clearFieldsBenhNhan() {
        txtMaBN.setText("");
        txtHoTen.setText("");
        txtNgaySinh.setText("");
        txtSDT.setText("");
        txtDiaChi.setText("");
        cbGioiTinh.setSelectedIndex(0);
        tblBenhNhan.clearSelection();
    }
}