package quanlybenhvien.frame;

import quanlybenhvien.client.HospitalClient;
import quanlybenhvien.model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class NhaThuocFrame extends JFrame {
    private HospitalClient client;

    // Giá mặc định khi bác sĩ kê đơn mà chưa có đơn giá
    private static final double DON_GIA_MAC_DINH = 15000.0; // 15,000 VNĐ / đơn vị

    // Components Tab 1: Quản lý Đơn Thuốc
    private JTable tblDonThuoc;
    private DefaultTableModel modelDonThuoc;
    private JTable tblChiTietThuoc;
    private DefaultTableModel modelChiTietThuoc;
    private JButton btnPhatThuoc, btnLamMoiDonThuoc, btnThemDonThuCong, btnXoaDonThuoc;
    private List<DonThuoc> danhSachDonChuaThanhToan;

    // Components Tab 2: Thanh toán & Xuất viện
    private JTable tblHoaDon;
    private DefaultTableModel modelHoaDon;
    private JTextField txtMaHD, txtMaBN, txtTenBN, txtMaDon, txtTrangThaiDon, txtTienKham, txtTienThuoc, txtTongTien, txtTienKhachDua, txtTienThoi;
    private JButton btnThanhToanXuatVien, btnLamMoiHoaDon, btnXoaHoaDon, btnXoaHetHoaDon;
    private DonThuoc donThuocDangChon = null;

    public NhaThuocFrame() {
        try {
            client = new HospitalClient("localhost", 8888);

            setTitle("PHÂN HỆ NHÀ THUỐC & THANH TOÁN XUẤT VIỆN");
            setSize(1100, 740);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setLocationRelativeTo(null);

            JTabbedPane tabbedPane = new JTabbedPane();
            tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));

            tabbedPane.addTab("1. Quản Lý Đơn Thuốc & Cấp Phát", createTabDonThuoc());
            tabbedPane.addTab("2. Thanh Toán Viện Phí & Xuất Viện", createTabThanhToan());

            add(tabbedPane);

            taiDanhSachDonThuoc();
            taiDanhSachHoaDon();
            capNhatTongTien();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =========================================================================
    // TAB 1: QUẢN LÝ ĐƠN THUỐC
    // =========================================================================
    private JPanel createTabDonThuoc() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] colDonThuoc = {"Mã Đơn", "Mã BN", "Tên Bệnh Nhân", "Ngày Kê", "Tổng Tiền (VNĐ)", "Trạng Thái", "Ghi Chú"};
        modelDonThuoc = new DefaultTableModel(colDonThuoc, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblDonThuoc = new JTable(modelDonThuoc);
        tblDonThuoc.setRowHeight(25);
        tblDonThuoc.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollDon = new JScrollPane(tblDonThuoc);
        scrollDon.setBorder(BorderFactory.createTitledBorder("Danh Sách Đơn Thuốc Cần Xử Lý (Chưa Thanh Toán)"));
        scrollDon.setPreferredSize(new Dimension(1000, 260));

        String[] colThuoc = {"Mã Thuốc", "Tên Thuốc", "Liều Lượng", "Số Lần/Ngày", "Số Ngày Dùng", "Đơn Giá (VNĐ)", "Thành Tiền (VNĐ)"};
        modelChiTietThuoc = new DefaultTableModel(colThuoc, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblChiTietThuoc = new JTable(modelChiTietThuoc);
        tblChiTietThuoc.setRowHeight(24);
        JScrollPane scrollChiTiet = new JScrollPane(tblChiTietThuoc);
        scrollChiTiet.setBorder(BorderFactory.createTitledBorder("Chi Tiết Các Thuốc Trong Đơn Đang Chọn"));

        JPanel panelBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        btnThemDonThuCong = new JButton("➕ Tự Tạo Đơn Thuốc Mới");
        btnThemDonThuCong.setBackground(new Color(255, 243, 205));
        btnThemDonThuCong.setFont(new Font("Arial", Font.BOLD, 12));

        btnXoaDonThuoc = new JButton("🗑️ Xóa Đơn Thuốc");
        btnXoaDonThuoc.setBackground(new Color(255, 204, 204));
        btnXoaDonThuoc.setFont(new Font("Arial", Font.BOLD, 12));

        btnLamMoiDonThuoc = new JButton("Tải Lại Danh Sách");
        btnPhatThuoc = new JButton("Xác Nhận Đã Phát Thuốc");
        btnPhatThuoc.setFont(new Font("Arial", Font.BOLD, 13));
        btnPhatThuoc.setBackground(new Color(200, 255, 200));

        panelBtn.add(btnThemDonThuCong);
        panelBtn.add(btnXoaDonThuoc);
        panelBtn.add(btnLamMoiDonThuoc);
        panelBtn.add(btnPhatThuoc);

        JPanel panelCenter = new JPanel(new GridLayout(2, 1, 10, 10));
        panelCenter.add(scrollDon);
        panelCenter.add(scrollChiTiet);

        panel.add(panelCenter, BorderLayout.CENTER);
        panel.add(panelBtn, BorderLayout.SOUTH);

        tblDonThuoc.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblDonThuoc.getSelectedRow();
                if (row >= 0 && danhSachDonChuaThanhToan != null && row < danhSachDonChuaThanhToan.size()) {
                    hienThiChiTietThuoc(danhSachDonChuaThanhToan.get(row));
                }
            }
        });

        btnPhatThuoc.addActionListener(e -> xuLyPhatThuoc());
        btnLamMoiDonThuoc.addActionListener(e -> taiDanhSachDonThuoc());
        btnThemDonThuCong.addActionListener(e -> moHopThoaiThemDonThuoc());
        btnXoaDonThuoc.addActionListener(e -> xuLyXoaDonThuoc());

        return panel;
    }

    // =========================================================================
    // TAB 2: THANH TOÁN & XUẤT VIỆN
    // =========================================================================
    private JPanel createTabThanhToan() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createTitledBorder("Thông Tin Thanh Toán & Xuất Viện"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 5, 4, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtMaHD = new JTextField("HD" + (System.currentTimeMillis() % 1000), 13);
        txtMaHD.setEditable(true);

        txtMaDon = new JTextField(13);
        txtMaDon.setEditable(false);
        txtMaBN = new JTextField(13);
        txtMaBN.setEditable(false);
        txtTenBN = new JTextField(13);
        txtTenBN.setEditable(false);

        txtTrangThaiDon = new JTextField(13);
        txtTrangThaiDon.setEditable(false);
        txtTrangThaiDon.setFont(new Font("Arial", Font.BOLD, 12));

        txtTienKham = new JTextField("150000", 13);
        txtTienThuoc = new JTextField("0", 13);
        txtTienThuoc.setEditable(false);
        txtTongTien = new JTextField("150000", 13);
        txtTongTien.setFont(new Font("Arial", Font.BOLD, 13));
        txtTongTien.setEditable(false);

        txtTienKhachDua = new JTextField("200000", 13);
        txtTienThoi = new JTextField("0", 13);
        txtTienThoi.setEditable(false);

        JLabel[] labels = {
            new JLabel("Mã Hóa Đơn (Tự nhập):"), new JLabel("Mã Đơn Thuốc:"),
            new JLabel("Mã Bệnh Nhân:"), new JLabel("Tên Bệnh Nhân:"),
            new JLabel("Trạng Thái Đơn:"),
            new JLabel("Tiền Khám Viện Phí:"), new JLabel("Tiền Thuốc:"),
            new JLabel("TỔNG THANH TOÁN:"), new JLabel("Tiền Khách Đưa:"), new JLabel("Tiền Thối Lại:")
        };
        JTextField[] fields = {
            txtMaHD, txtMaDon, txtMaBN, txtTenBN, txtTrangThaiDon,
            txtTienKham, txtTienThuoc, txtTongTien, txtTienKhachDua, txtTienThoi
        };

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i;
            panelForm.add(labels[i], gbc);
            gbc.gridx = 1;
            panelForm.add(fields[i], gbc);
        }

        btnThanhToanXuatVien = new JButton("Thanh Toán & Xuất Viện");
        btnThanhToanXuatVien.setFont(new Font("Arial", Font.BOLD, 13));
        btnThanhToanXuatVien.setBackground(new Color(255, 230, 180));
        btnLamMoiHoaDon = new JButton("Làm Mới Danh Sách");

        JPanel pnlAction = new JPanel(new GridLayout(2, 1, 5, 5));
        pnlAction.add(btnThanhToanXuatVien);
        pnlAction.add(btnLamMoiHoaDon);

        gbc.gridx = 0; gbc.gridy = labels.length;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 5, 5, 5);
        panelForm.add(pnlAction, gbc);

        String[] colHD = {"Mã HĐ", "Mã Đơn", "Mã BN", "Tên BN", "Tiền Khám", "Tiền Thuốc", "Tổng Tiền", "Ngày TT", "Trạng Thái"};
        modelHoaDon = new DefaultTableModel(colHD, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblHoaDon = new JTable(modelHoaDon);
        tblHoaDon.setRowHeight(24);
        tblHoaDon.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollHD = new JScrollPane(tblHoaDon);
        scrollHD.setBorder(BorderFactory.createTitledBorder("Lịch Sử Thanh Toán & Xuất Viện"));

        JPanel pnlBotHD = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        btnXoaHoaDon = new JButton("🗑️ Xóa Hóa Đơn Đang Chọn");
        btnXoaHoaDon.setBackground(new Color(255, 204, 204));
        btnXoaHetHoaDon = new JButton("🧹 Xóa Toàn Bộ Lịch Sử");
        btnXoaHetHoaDon.setBackground(new Color(255, 179, 179));

        pnlBotHD.add(btnXoaHoaDon);
        pnlBotHD.add(btnXoaHetHoaDon);

        JPanel pnlRight = new JPanel(new BorderLayout());
        pnlRight.add(scrollHD, BorderLayout.CENTER);
        pnlRight.add(pnlBotHD, BorderLayout.SOUTH);

        panel.add(panelForm, BorderLayout.WEST);
        panel.add(pnlRight, BorderLayout.CENTER);

        txtTienKhachDua.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) { tinhTienThoi(); }
        });
        txtTienKham.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) { capNhatTongTien(); }
        });

        btnThanhToanXuatVien.addActionListener(e -> xuLyThanhToanXuatVien());
        btnLamMoiHoaDon.addActionListener(e -> {
            taiDanhSachHoaDon();
            taiDanhSachDonThuoc();
        });
        btnXoaHoaDon.addActionListener(e -> xuLyXoaHoaDon());
        btnXoaHetHoaDon.addActionListener(e -> xuLyXoaHetHoaDon());

        return panel;
    }

    // =========================================================================
    // CÁC HÀM XỬ LÝ NGHIỆP VỤ (ĐÃ BỔ SUNG ÁP GIÁ MẶC ĐỊNH)
    // =========================================================================

    private void taiDanhSachDonThuoc() {
        try {
            modelDonThuoc.setRowCount(0);
            modelChiTietThuoc.setRowCount(0);
            danhSachDonChuaThanhToan = new ArrayList<>();

            List<DonThuoc> allDonThuoc = client.getAllDonThuoc();
            if (allDonThuoc != null) {
                for (DonThuoc dt : allDonThuoc) {
                    if ("Đã thanh toán".equalsIgnoreCase(dt.getTrangThai())) {
                        continue; 
                    }

                    // Tự động kiểm tra và áp đơn giá mặc định cho từng loại thuốc nếu bằng 0
                    double tongTienDon = 0.0;
                    if (dt.getDsThuoc() != null) {
                        for (Thuoc t : dt.getDsThuoc()) {
                            if (t.getDonGia() <= 0) {
                                t.setDonGia(DON_GIA_MAC_DINH); // Áp giá mặc định tại Phân hệ Nhà thuốc
                            }
                            tongTienDon += t.getDonGia() * t.getSoLanDung() * t.getSoNgayDung();
                        }
                    }
                    dt.setTongTien(tongTienDon);

                    danhSachDonChuaThanhToan.add(dt);
                    modelDonThuoc.addRow(new Object[]{
                        dt.getMaDonThuoc(), dt.getMaBN(), dt.getTenBN(),
                        dt.getNgayKe(), String.format("%,.0f", dt.getTongTien()),
                        dt.getTrangThai(), dt.getGhiChu()
                    });
                }
            }

            if (tblDonThuoc.getRowCount() > 0 && !danhSachDonChuaThanhToan.isEmpty()) {
                tblDonThuoc.setRowSelectionInterval(0, 0);
                hienThiChiTietThuoc(danhSachDonChuaThanhToan.get(0));
            } else {
                donThuocDangChon = null;
                txtMaDon.setText("");
                txtMaBN.setText("");
                txtTenBN.setText("");
                txtTrangThaiDon.setText("");
                txtTienThuoc.setText("0");
                capNhatTongTien();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void hienThiChiTietThuoc(DonThuoc dt) {
        if (dt == null) return;
        donThuocDangChon = dt;
        modelChiTietThuoc.setRowCount(0);
        double tinhTongThuoc = 0.0;

        if (dt.getDsThuoc() != null) {
            for (Thuoc t : dt.getDsThuoc()) {
                // Đảm bảo đơn giá luôn > 0
                if (t.getDonGia() <= 0) {
                    t.setDonGia(DON_GIA_MAC_DINH);
                }

                double thanhTien = t.getDonGia() * t.getSoLanDung() * t.getSoNgayDung();
                tinhTongThuoc += thanhTien;
                modelChiTietThuoc.addRow(new Object[]{
                    t.getMaThuoc(), t.getTenThuoc(), t.getLieuLuong(),
                    t.getSoLanDung(), t.getSoNgayDung(),
                    String.format("%,.0f", t.getDonGia()),
                    String.format("%,.0f", thanhTien)
                });
            }
        }

        dt.setTongTien(tinhTongThuoc);

        // Tự động chuyển thông tin sang Tab 2
        txtMaDon.setText(dt.getMaDonThuoc());
        txtMaBN.setText(dt.getMaBN() != null ? dt.getMaBN() : "BN01");
        txtTenBN.setText(dt.getTenBN() != null ? dt.getTenBN() : "Bệnh nhân");
        txtTrangThaiDon.setText(dt.getTrangThai());
        
        if ("Đã phát thuốc".equalsIgnoreCase(dt.getTrangThai())) {
            txtTrangThaiDon.setForeground(new Color(0, 130, 0));
        } else {
            txtTrangThaiDon.setForeground(new Color(200, 0, 0));
        }

        txtTienThuoc.setText(String.valueOf((long) dt.getTongTien()));
        capNhatTongTien();
    }

    private void xuLyXoaDonThuoc() {
        int row = tblDonThuoc.getSelectedRow();
        if (row < 0 || donThuocDangChon == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 đơn thuốc trên bảng để xóa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, 
            "Bạn có chắc muốn xóa đơn thuốc: " + donThuocDangChon.getMaDonThuoc() + " của bệnh nhân " + donThuocDangChon.getTenBN() + "?", 
            "Xác nhận xóa", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (client.deleteDonThuoc(donThuocDangChon.getMaDonThuoc())) {
                JOptionPane.showMessageDialog(this, "Đã xóa triệt để đơn thuốc thành công!");
                taiDanhSachDonThuoc();
            } else {
                JOptionPane.showMessageDialog(this, "Xóa đơn thuốc thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void xuLyPhatThuoc() {
        int row = tblDonThuoc.getSelectedRow();
        if (row < 0 || donThuocDangChon == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 đơn thuốc để phát thuốc!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if ("Đã phát thuốc".equalsIgnoreCase(donThuocDangChon.getTrangThai())) {
            JOptionPane.showMessageDialog(this, "Đơn thuốc này đã được phát thuốc rồi!");
            return;
        }

        donThuocDangChon.setTrangThai("Đã phát thuốc");
        if (client.updateDonThuoc(donThuocDangChon)) {
            JOptionPane.showMessageDialog(this, "Đã cấp phát thuốc thành công cho: " + donThuocDangChon.getTenBN());
            taiDanhSachDonThuoc();
        } else {
            JOptionPane.showMessageDialog(this, "Lỗi cập nhật trên Server!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void capNhatTongTien() {
        try {
            double tienKham = Double.parseDouble(txtTienKham.getText().trim());
            double tienThuoc = Double.parseDouble(txtTienThuoc.getText().trim());
            double tong = tienKham + tienThuoc;
            txtTongTien.setText(String.valueOf((long) tong));
            
            if (Double.parseDouble(txtTienKhachDua.getText().trim()) < tong) {
                txtTienKhachDua.setText(String.valueOf((long) tong));
            }
            tinhTienThoi();
        } catch (Exception ignored) {}
    }

    private void tinhTienThoi() {
        try {
            double tong = Double.parseDouble(txtTongTien.getText().trim());
            double khachDua = Double.parseDouble(txtTienKhachDua.getText().trim());
            txtTienThoi.setText(String.valueOf((long) (khachDua - tong)));
        } catch (Exception ignored) {}
    }

    private void xuLyThanhToanXuatVien() {
        if (txtMaHD.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Mã Hóa Đơn!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (txtMaDon.getText().trim().isEmpty() || donThuocDangChon == null) {
            JOptionPane.showMessageDialog(this, "Không có đơn thuốc nào được chọn để thanh toán!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!"Đã phát thuốc".equalsIgnoreCase(donThuocDangChon.getTrangThai())) {
            JOptionPane.showMessageDialog(this, 
                "CẢNH BÁO QUY TRÌNH:\n" +
                "Đơn thuốc [" + donThuocDangChon.getMaDonThuoc() + "] của bệnh nhân [" + donThuocDangChon.getTenBN() + "] đang ở trạng thái: \"" + donThuocDangChon.getTrangThai() + "\".\n\n" +
                "-> Bệnh nhân CHƯA ĐƯỢC PHÁT THUỐC tại quầy!\n" +
                "Vui lòng quay lại Tab 1 bấm nút \"Xác Nhận Đã Phát Thuốc\" trước khi thanh toán và xuất viện.",
                "Quy Trình Chưa Hoàn Tất", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double tongTien = Double.parseDouble(txtTongTien.getText().trim());
        double khachDua = Double.parseDouble(txtTienKhachDua.getText().trim());
        if (khachDua < tongTien) {
            JOptionPane.showMessageDialog(this, "Tiền khách đưa chưa đủ để thanh toán!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String ngayHienTai = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date());
        HoaDon hd = new HoaDon(
            txtMaHD.getText().trim(),
            txtMaBN.getText().trim(),
            txtTenBN.getText().trim(),
            txtMaDon.getText().trim(),
            Double.parseDouble(txtTienKham.getText().trim()),
            Double.parseDouble(txtTienThuoc.getText().trim()),
            tongTien,
            ngayHienTai
        );

        if (client.addHoaDon(hd)) {
            donThuocDangChon.setTrangThai("Đã thanh toán");
            client.updateDonThuoc(donThuocDangChon);

            JOptionPane.showMessageDialog(this, 
                "=== XÁC NHẬN THANH TOÁN THÀNH CÔNG ===\n" +
                "Mã Hóa Đơn: " + hd.getMaHoaDon() + "\n" +
                "Bệnh Nhân: " + hd.getTenBN() + " (" + hd.getMaBN() + ")\n" +
                "Tổng tiền: " + String.format("%,.0f VNĐ", hd.getTongTien()) + "\n" +
                "Tiền thối lại: " + String.format("%,.0f VNĐ", (khachDua - tongTien)) + "\n" +
                "-> Bệnh nhân đã hoàn tất và ĐƯỢC XUẤT VIỆN.\n" +
                "(Đơn thuốc đã chuyển vào mục Lịch sử).",
                "Biên Lai Viện Phí", JOptionPane.INFORMATION_MESSAGE);

            txtMaHD.setText("HD" + (System.currentTimeMillis() % 1000));
            taiDanhSachHoaDon();
            taiDanhSachDonThuoc();
        } else {
            JOptionPane.showMessageDialog(this, "Thanh toán thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void taiDanhSachHoaDon() {
        try {
            modelHoaDon.setRowCount(0);
            List<HoaDon> dsHD = client.getAllHoaDon();
            if (dsHD != null) {
                for (HoaDon hd : dsHD) {
                    modelHoaDon.addRow(new Object[]{
                        hd.getMaHoaDon(), hd.getMaDonThuoc(), hd.getMaBN(), hd.getTenBN(),
                        String.format("%,.0f", hd.getTienKham()),
                        String.format("%,.0f", hd.getTienThuoc()),
                        String.format("%,.0f", hd.getTongTien()),
                        hd.getNgayThanhToan(), hd.getTrangThai()
                    });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void xuLyXoaHoaDon() {
        int row = tblHoaDon.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 dòng hóa đơn trên bảng để xóa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String maHD = modelHoaDon.getValueAt(row, 0).toString();
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Bạn có chắc muốn xóa hóa đơn " + maHD + " khỏi lịch sử?", "Xác nhận", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (client.deleteHoaDon(maHD)) {
                JOptionPane.showMessageDialog(this, "Đã xóa hóa đơn thành công!");
                taiDanhSachHoaDon();
            } else {
                JOptionPane.showMessageDialog(this, "Xóa hóa đơn thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void xuLyXoaHetHoaDon() {
        if (modelHoaDon.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Lịch sử thanh toán đang trống!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, 
            "CẢNH BÁO: Thao tác này sẽ xóa TẤT CẢ hóa đơn cũ trong CSDL để máy chạy mượt hơn.\nBạn có chắc muốn xóa toàn bộ không?", 
            "Xác nhận xóa hết", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            List<HoaDon> dsHD = client.getAllHoaDon();
            if (dsHD != null) {
                for (HoaDon hd : dsHD) {
                    client.deleteHoaDon(hd.getMaHoaDon());
                }
            }
            JOptionPane.showMessageDialog(this, "Đã dọn dẹp sạch toàn bộ lịch sử thanh toán!");
            taiDanhSachHoaDon();
        }
    }

    // =========================================================================
    // HỘP THOẠI TẠO ĐƠN THUỐC MỚI
    // =========================================================================
    private void moHopThoaiThemDonThuoc() {
        JDialog dialog = new JDialog(this, "Tự Tạo Đơn Thuốc & Thêm Thuốc Tùy Ý", true);
        dialog.setSize(850, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel pnlTop = new JPanel(new GridLayout(2, 4, 10, 5));
        pnlTop.setBorder(BorderFactory.createTitledBorder("1. Thông Tin Đơn Thuốc"));
        
        JTextField tfMaDon = new JTextField("DT" + (System.currentTimeMillis() % 1000));
        JTextField tfMaBN = new JTextField("BN03");
        JTextField tfTenBN = new JTextField("Trần Thị B");
        JTextField tfGhiChu = new JTextField("Uống sau khi ăn no");

        pnlTop.add(new JLabel("Mã Đơn:")); pnlTop.add(tfMaDon);
        pnlTop.add(new JLabel("Mã Bệnh Nhân:")); pnlTop.add(tfMaBN);
        pnlTop.add(new JLabel("Tên Bệnh Nhân:")); pnlTop.add(tfTenBN);
        pnlTop.add(new JLabel("Ghi Chú Kê Đơn:")); pnlTop.add(tfGhiChu);

        JPanel pnlCenter = new JPanel(new BorderLayout(10, 10));
        
        JPanel pnlInputThuoc = new JPanel(new GridLayout(3, 4, 8, 5));
        pnlInputThuoc.setBorder(BorderFactory.createTitledBorder("2. Nhập Thông Tin Từng Thuốc"));

        JTextField tfMaThuoc = new JTextField("T01");
        JTextField tfTenThuoc = new JTextField("Panadol");
        JTextField tfLieuLuong = new JTextField("1 viên");
        JSpinner spSoLan = new JSpinner(new SpinnerNumberModel(2, 1, 10, 1));
        JSpinner spSoNgay = new JSpinner(new SpinnerNumberModel(5, 1, 30, 1));
        JTextField tfDonGia = new JTextField("15000");

        pnlInputThuoc.add(new JLabel("Mã Thuốc:")); pnlInputThuoc.add(tfMaThuoc);
        pnlInputThuoc.add(new JLabel("Tên Thuốc:")); pnlInputThuoc.add(tfTenThuoc);
        pnlInputThuoc.add(new JLabel("Liều Lượng:")); pnlInputThuoc.add(tfLieuLuong);
        pnlInputThuoc.add(new JLabel("Số Lần/Ngày:")); pnlInputThuoc.add(spSoLan);
        pnlInputThuoc.add(new JLabel("Số Ngày Dùng:")); pnlInputThuoc.add(spSoNgay);
        pnlInputThuoc.add(new JLabel("Đơn Giá (VNĐ):")); pnlInputThuoc.add(tfDonGia);

        JButton btnThemThuocVaoDon = new JButton("➕ Thêm Thuốc Này Vào Đơn");
        btnThemThuocVaoDon.setBackground(new Color(220, 245, 220));

        JPanel pnlInputWrapper = new JPanel(new BorderLayout());
        pnlInputWrapper.add(pnlInputThuoc, BorderLayout.CENTER);
        pnlInputWrapper.add(btnThemThuocVaoDon, BorderLayout.SOUTH);

        String[] colTam = {"Mã Thuốc", "Tên Thuốc", "Liều Lượng", "Số Lần", "Số Ngày", "Đơn Giá", "Thành Tiền"};
        DefaultTableModel modelTam = new DefaultTableModel(colTam, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable tblTam = new JTable(modelTam);
        tblTam.setRowHeight(22);
        JScrollPane scrollTam = new JScrollPane(tblTam);
        scrollTam.setBorder(BorderFactory.createTitledBorder("Danh Sách Thuốc Sẽ Kê Trong Đơn Này"));

        pnlCenter.add(pnlInputWrapper, BorderLayout.NORTH);
        pnlCenter.add(scrollTam, BorderLayout.CENTER);

        List<Thuoc> dsThuocTam = new ArrayList<>();

        btnThemThuocVaoDon.addActionListener(e -> {
            try {
                String maT = tfMaThuoc.getText().trim();
                String tenT = tfTenThuoc.getText().trim();
                String lieu = tfLieuLuong.getText().trim();
                int soLan = (int) spSoLan.getValue();
                int soNgay = (int) spSoNgay.getValue();
                double donGia = Double.parseDouble(tfDonGia.getText().trim());
                double thanhTien = donGia * soLan * soNgay;

                if (maT.isEmpty() || tenT.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Vui lòng nhập đầy đủ Mã và Tên thuốc!");
                    return;
                }

                Thuoc t = new Thuoc(maT, tenT, lieu, soLan, soNgay, donGia);
                dsThuocTam.add(t);

                modelTam.addRow(new Object[]{
                    maT, tenT, lieu, soLan, soNgay, 
                    String.format("%,.0f", donGia), String.format("%,.0f", thanhTien)
                });

                tfMaThuoc.setText("T0" + (dsThuocTam.size() + 1));
                tfTenThuoc.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Đơn giá phải là số hợp lệ!");
            }
        });

        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        JButton btnLuuDon = new JButton("Lưu Đơn Thuốc Lên Server");
        btnLuuDon.setFont(new Font("Arial", Font.BOLD, 13));
        btnLuuDon.setBackground(new Color(180, 230, 255));
        JButton btnHuy = new JButton("Đóng");

        pnlBottom.add(btnLuuDon);
        pnlBottom.add(btnHuy);

        btnLuuDon.addActionListener(e -> {
            if (dsThuocTam.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Đơn thuốc phải có ít nhất 1 loại thuốc!");
                return;
            }

            String ngayKe = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
            DonThuoc dtMoi = new DonThuoc(
                tfMaDon.getText().trim(),
                tfMaBN.getText().trim(),
                tfTenBN.getText().trim(),
                ngayKe,
                tfGhiChu.getText().trim(),
                0
            );

            double tongTienCalculated = 0;
            for (Thuoc t : dsThuocTam) {
                dtMoi.themThuoc(t);
                tongTienCalculated += t.getDonGia() * t.getSoLanDung() * t.getSoNgayDung();
            }
            dtMoi.setTongTien(tongTienCalculated);

            if (client.addDonThuoc(dtMoi)) {
                JOptionPane.showMessageDialog(this, "Đã lưu đơn thuốc mới lên Server thành công!");
                dialog.dispose();
                taiDanhSachDonThuoc();
            } else {
                JOptionPane.showMessageDialog(dialog, "Lỗi khi lưu đơn thuốc lên Server!");
            }
        });

        btnHuy.addActionListener(e -> dialog.dispose());

        dialog.add(pnlTop, BorderLayout.NORTH);
        dialog.add(pnlCenter, BorderLayout.CENTER);
        dialog.add(pnlBottom, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}