package quanlybenhvien.frame;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import quanlybenhvien.client.HospitalClient;
import quanlybenhvien.model.*;

public class BacSiFrame extends JFrame {
    private HospitalClient client;
    private BacSi bacSiHienTai;

    // --- TAB 1: KHÁM BỆNH & KÊ ĐƠN ---
    private DefaultTableModel modelBN;
    private JTable tblBenhNhan;
    private List<BenhNhan> listBNHienTai;
    private BenhNhan benhNhanDangChon = null;

    private JTextField txtMaHS, txtNgayKham, txtMaBN, txtTenBN, txtChanDoan;
    private JTextArea txtTrieuChung;
    private JComboBox<String> cbPhongKham; // <-- Bổ sung chọn phòng khám theo EER

    private JTextField txtMaDon, txtTenThuoc, txtLieuLuong;
    private JSpinner spSoLan, spSoNgay;
    private DefaultTableModel modelThuoc;
    private JTable tblThuoc;
    private DonThuoc donThuocTam;

    // --- TAB 2: QUẢN LÝ LỊCH HẸN ---
    private DefaultTableModel modelLichHen;
    private JTable tblLichHen;
    private List<LichHen> listLichHenCaNhan = new ArrayList<>();

    public BacSiFrame() {
        this(null);
    }

    public BacSiFrame(BacSi bacSi) {
        this.bacSiHienTai = bacSi;
        client = new HospitalClient("localhost", 8888);

        setTitle("PHÂN HỆ BÁC SĨ" + (bacSiHienTai != null ? " - BS. " + bacSiHienTai.getHoTen() : ""));
        setSize(1150, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (client != null) client.closeConnection();
            }
        });

        initComponents();
        loadDanhSachBenhNhan();
        loadDanhSachLichHen();
        khoiTaoPhienKhamMoi();
    }

    private void initComponents() {
        setLayout(new BorderLayout(5, 5));

        // --- HEADER ---
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(new Color(240, 245, 250));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        JLabel lblTitle = new JLabel("HỆ THỐNG QUẢN LÝ DÀNH CHO BÁC SĨ" + 
                (bacSiHienTai != null ? " - BS. " + bacSiHienTai.getHoTen() + " (" + bacSiHienTai.getChuyenKhoa() + ")" : ""));
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(0, 102, 204));

        JPanel pnlHeaderRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlHeaderRight.setOpaque(false);

        JButton btnMoXetNghiem = new JButton("🔬 Xét Nghiệm");
        btnMoXetNghiem.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnMoXetNghiem.setBackground(new Color(23, 162, 184));
        btnMoXetNghiem.setForeground(Color.WHITE);
        btnMoXetNghiem.setOpaque(true);
        btnMoXetNghiem.setContentAreaFilled(true);
        btnMoXetNghiem.setBorderPainted(false);
        btnMoXetNghiem.addActionListener(e -> new XetNghiemFrame().setVisible(true));

        JButton btnMoNhaThuoc = new JButton("💊 Nhà Thuốc");
        btnMoNhaThuoc.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnMoNhaThuoc.setBackground(new Color(40, 167, 69));
        btnMoNhaThuoc.setForeground(Color.WHITE);
        btnMoNhaThuoc.setOpaque(true);
        btnMoNhaThuoc.setContentAreaFilled(true);
        btnMoNhaThuoc.setBorderPainted(false);
        btnMoNhaThuoc.addActionListener(e -> new NhaThuocFrame().setVisible(true));

        JButton btnLogout = new JButton("Đăng xuất");
        btnLogout.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnLogout.setBackground(new Color(220, 53, 69));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setOpaque(true);
        btnLogout.setContentAreaFilled(true);
        btnLogout.setBorderPainted(false);
        btnLogout.addActionListener(e -> xuLyDangXuat());

        pnlHeaderRight.add(btnMoXetNghiem);
        pnlHeaderRight.add(btnMoNhaThuoc);
        pnlHeaderRight.add(btnLogout);

        pnlHeader.add(lblTitle, BorderLayout.WEST);
        pnlHeader.add(pnlHeaderRight, BorderLayout.EAST);
        add(pnlHeader, BorderLayout.NORTH);

        // --- TABS ---
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.addTab("Khám bệnh & Kê đơn", taoPanelKhamBenh());
        tabbedPane.addTab("Lịch hẹn của tôi", taoPanelLichHen());
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel taoPanelKhamBenh() {
        JPanel pnlMainContent = new JPanel(new BorderLayout(10, 10));
        pnlMainContent.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Panel trái: Bảng bệnh nhân
        JPanel pnlLeft = new JPanel(new BorderLayout(5, 5));
        pnlLeft.setBorder(BorderFactory.createTitledBorder("Danh sách bệnh nhân tiếp nhận"));
        pnlLeft.setPreferredSize(new Dimension(320, 0));

        modelBN = new DefaultTableModel(new String[]{"Mã BN", "Họ Tên", "SĐT"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblBenhNhan = new JTable(modelBN);
        tblBenhNhan.setRowHeight(24);
        pnlLeft.add(new JScrollPane(tblBenhNhan), BorderLayout.CENTER);

        JButton btnReloadBN = new JButton("🔄 Tải lại danh sách");
        btnReloadBN.addActionListener(e -> loadDanhSachBenhNhan());
        pnlLeft.add(btnReloadBN, BorderLayout.SOUTH);

        tblBenhNhan.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = tblBenhNhan.getSelectedRow();
            if (selectedRow != -1 && listBNHienTai != null) {
                benhNhanDangChon = listBNHienTai.get(selectedRow);
                txtMaBN.setText(benhNhanDangChon.getMaNguoi());
                txtTenBN.setText(benhNhanDangChon.getHoTen());

                if (donThuocTam != null) {
                    donThuocTam.setMaBN(benhNhanDangChon.getMaNguoi());
                    donThuocTam.setTenBN(benhNhanDangChon.getHoTen());
                }
            }
        });

        // Panel phải: Thông tin khám
        JPanel pnlRight = new JPanel(new BorderLayout(5, 5));

        JPanel pnlKham = new JPanel(new GridBagLayout());
        pnlKham.setBorder(BorderFactory.createTitledBorder("1. Thông tin hồ sơ khám"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtMaHS = new JTextField(12);
        txtNgayKham = new JTextField(12);
        txtMaBN = new JTextField(10); txtMaBN.setEditable(false);
        txtTenBN = new JTextField(15); txtTenBN.setEditable(false);
        txtChanDoan = new JTextField(20);
        txtTrieuChung = new JTextArea(2, 20);

        cbPhongKham = new JComboBox<>(new String[]{
            "PK101 - Phòng Khám Nội Tổng Quát",
            "PK102 - Phòng Khám Ngoại Khoa",
            "PK201 - Phòng Khám Tai Mũi Họng",
            "PK202 - Phòng Khám Tim Mạch"
        });

        gbc.gridx = 0; gbc.gridy = 0; pnlKham.add(new JLabel("Mã HS:"), gbc);
        gbc.gridx = 1; pnlKham.add(txtMaHS, gbc);
        gbc.gridx = 2; pnlKham.add(new JLabel("Ngày khám:"), gbc);
        gbc.gridx = 3; pnlKham.add(txtNgayKham, gbc);

        gbc.gridx = 0; gbc.gridy = 1; pnlKham.add(new JLabel("Mã BN:"), gbc);
        gbc.gridx = 1; pnlKham.add(txtMaBN, gbc);
        gbc.gridx = 2; pnlKham.add(new JLabel("Tên BN:"), gbc);
        gbc.gridx = 3; pnlKham.add(txtTenBN, gbc);

        gbc.gridx = 0; gbc.gridy = 2; pnlKham.add(new JLabel("Phòng khám:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; pnlKham.add(cbPhongKham, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 1; pnlKham.add(new JLabel("Triệu chứng:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; pnlKham.add(new JScrollPane(txtTrieuChung), gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 1; pnlKham.add(new JLabel("Chẩn đoán:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; pnlKham.add(txtChanDoan, gbc);

        // Kê đơn thuốc (CHIA 2 DÒNG ĐỂ NÚT KHÔNG BỊ MẤT)
        JPanel pnlDon = new JPanel(new BorderLayout(5, 5));
        pnlDon.setBorder(BorderFactory.createTitledBorder("2. Kê đơn thuốc kèm theo"));

        JPanel pnlInputThuoc = new JPanel(new GridLayout(2, 1, 4, 4));

        JPanel r1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        txtMaDon = new JTextField(9);
        txtTenThuoc = new JTextField(12);
        txtLieuLuong = new JTextField(10);
        r1.add(new JLabel("Mã Đơn:")); r1.add(txtMaDon);
        r1.add(new JLabel("Tên thuốc:")); r1.add(txtTenThuoc);
        r1.add(new JLabel("Liều lượng:")); r1.add(txtLieuLuong);

        JPanel r2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        spSoLan = new JSpinner(new SpinnerNumberModel(2, 1, 10, 1));
        spSoNgay = new JSpinner(new SpinnerNumberModel(5, 1, 60, 1));
        JButton btnThemThuoc = new JButton("➕ Thêm thuốc vào đơn");
        btnThemThuoc.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnThemThuoc.setBackground(new Color(0, 123, 255));
        btnThemThuoc.setForeground(Color.WHITE);
        btnThemThuoc.setOpaque(true);
        btnThemThuoc.setContentAreaFilled(true);
        btnThemThuoc.setBorderPainted(false);

        r2.add(new JLabel("Số lần/ngày:")); r2.add(spSoLan);
        r2.add(new JLabel("Số ngày:")); r2.add(spSoNgay);
        r2.add(btnThemThuoc);

        pnlInputThuoc.add(r1);
        pnlInputThuoc.add(r2);

        modelThuoc = new DefaultTableModel(new String[]{"Mã Thuốc", "Tên thuốc", "Liều lượng", "Lần/ngày", "Số ngày"}, 0);
        tblThuoc = new JTable(modelThuoc);
        tblThuoc.setRowHeight(24);

        pnlDon.add(pnlInputThuoc, BorderLayout.NORTH);
        pnlDon.add(new JScrollPane(tblThuoc), BorderLayout.CENTER);

        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnLuuHoSo = new JButton("✔ HOÀN TẤT KHÁM & LƯU HỒ SƠ");
        btnLuuHoSo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLuuHoSo.setBackground(new Color(40, 140, 60));
        btnLuuHoSo.setForeground(Color.WHITE);
        btnLuuHoSo.setOpaque(true);
        btnLuuHoSo.setContentAreaFilled(true);
        btnLuuHoSo.setBorderPainted(false);
        btnLuuHoSo.setPreferredSize(new Dimension(270, 38));
        pnlFooter.add(btnLuuHoSo);

        pnlRight.add(pnlKham, BorderLayout.NORTH);
        pnlRight.add(pnlDon, BorderLayout.CENTER);
        pnlRight.add(pnlFooter, BorderLayout.SOUTH);

        pnlMainContent.add(pnlLeft, BorderLayout.WEST);
        pnlMainContent.add(pnlRight, BorderLayout.CENTER);

        btnThemThuoc.addActionListener(e -> themThuocVaoDon());
        btnLuuHoSo.addActionListener(e -> xuLyLuuHoSo());

        return pnlMainContent;
    }

    private JPanel taoPanelLichHen() {
        JPanel pnlLichHen = new JPanel(new BorderLayout(10, 10));
        pnlLichHen.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modelLichHen = new DefaultTableModel(
            new String[]{"Mã LH", "Ngày Hẹn", "Mã Bệnh Nhân", "Tên Bệnh Nhân", "Số Điện Thoại", "Ghi Chú / Lý Do"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblLichHen = new JTable(modelLichHen);
        tblLichHen.setRowHeight(24);
        pnlLichHen.add(new JScrollPane(tblLichHen), BorderLayout.CENTER);

        JPanel pnlBottomLichHen = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        JButton btnReloadLich = new JButton("🔄 Tải lại danh sách lịch");
        JButton btnHuyLich = new JButton("✖ Hủy lịch hẹn đã chọn");
        btnHuyLich.setBackground(new Color(220, 53, 69));
        btnHuyLich.setForeground(Color.WHITE);
        btnHuyLich.setOpaque(true);
        btnHuyLich.setContentAreaFilled(true);
        btnHuyLich.setBorderPainted(false);

        pnlBottomLichHen.add(btnReloadLich);
        pnlBottomLichHen.add(btnHuyLich);
        pnlLichHen.add(pnlBottomLichHen, BorderLayout.SOUTH);

        btnReloadLich.addActionListener(e -> loadDanhSachLichHen());
        btnHuyLich.addActionListener(e -> xuLyHuyLichHen());

        return pnlLichHen;
    }

    private void loadDanhSachLichHen() {
        modelLichHen.setRowCount(0);
        listLichHenCaNhan.clear();

        List<LichHen> allLichHen = client.getAllLichHen();
        if (allLichHen != null) {
            for (LichHen lh : allLichHen) {
                if (bacSiHienTai == null || (lh.getBacSi() != null && 
                    bacSiHienTai.getMaNguoi().equalsIgnoreCase(lh.getBacSi().getMaNguoi()))) {
                    
                    listLichHenCaNhan.add(lh);
                    BenhNhan bn = lh.getBenhNhan();
                    modelLichHen.addRow(new Object[]{
                        lh.getMaLichHen(),
                        lh.getNgayHen(),
                        bn != null ? bn.getMaNguoi() : "N/A",
                        bn != null ? bn.getHoTen() : "N/A",
                        bn != null ? bn.getSoDienThoai() : "N/A",
                        lh.getGhiChu()
                    });
                }
            }
        }
    }

    private void xuLyHuyLichHen() {
        int selectedRow = tblLichHen.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 cuộc hẹn cần hủy!");
            return;
        }

        LichHen lhHuy = listLichHenCaNhan.get(selectedRow);
        int choice = JOptionPane.showConfirmDialog(this, 
            "Bạn có chắc chắn muốn hủy lịch hẹn mã: " + lhHuy.getMaLichHen() + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            boolean ok = client.deleteLichHen(lhHuy.getMaLichHen());
            if (ok) {
                JOptionPane.showMessageDialog(this, "Đã hủy lịch hẹn thành công!");
                loadDanhSachLichHen();
            } else {
                JOptionPane.showMessageDialog(this, "Hủy lịch hẹn thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadDanhSachBenhNhan() {
        modelBN.setRowCount(0);
        listBNHienTai = client.getAllBenhNhan();
        if (listBNHienTai != null) {
            for (BenhNhan bn : listBNHienTai) {
                modelBN.addRow(new Object[]{bn.getMaNguoi(), bn.getHoTen(), bn.getSoDienThoai()});
            }
        }
    }

    private void xuLyDangXuat() {
        int choice = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn đăng xuất?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            if (client != null) client.closeConnection();
            new LoginFrame().setVisible(true);
            this.dispose();
        }
    }

    private void khoiTaoPhienKhamMoi() {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmm").format(new Date());
        String dateStr = new SimpleDateFormat("dd/MM/yyyy").format(new Date());

        txtMaHS.setText("HS_" + timeStamp);
        txtNgayKham.setText(dateStr);
        txtMaDon.setText("DT_" + timeStamp);
        txtChanDoan.setText("");
        txtTrieuChung.setText("");
        txtMaBN.setText("");
        txtTenBN.setText("");

        donThuocTam = new DonThuoc(
            txtMaDon.getText(),
            benhNhanDangChon != null ? benhNhanDangChon.getMaNguoi() : "",
            benhNhanDangChon != null ? benhNhanDangChon.getHoTen() : "",
            dateStr,
            "Đơn thuốc theo hồ sơ " + txtMaHS.getText(),
            0
        );
        modelThuoc.setRowCount(0);
    }

    private void themThuocVaoDon() {
        String ten = txtTenThuoc.getText().trim();
        String lieu = txtLieuLuong.getText().trim();
        int lan = (int) spSoLan.getValue();
        int ngay = (int) spSoNgay.getValue();

        if (ten.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên thuốc!");
            return;
        }

        String maThuoc = "TH_" + System.currentTimeMillis() % 10000;
        Thuoc t = new Thuoc(maThuoc, ten, lieu, lan, ngay);
        donThuocTam.themThuoc(t);

        modelThuoc.addRow(new Object[]{maThuoc, ten, lieu, lan, ngay});
        txtTenThuoc.setText("");
        txtLieuLuong.setText("");
    }

    private void xuLyLuuHoSo() {
        if (benhNhanDangChon == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 Bệnh nhân trong danh sách trước khi khám!");
            return;
        }

        String chanDoan = txtChanDoan.getText().trim();
        if (chanDoan.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập chẩn đoán của bác sĩ!");
            return;
        }

        donThuocTam.setMaBN(benhNhanDangChon.getMaNguoi());
        donThuocTam.setTenBN(benhNhanDangChon.getHoTen());
        donThuocTam.setNgayKe(txtNgayKham.getText().trim());

        // Lấy phòng khám đã chọn thay vì để null
        String phongChon = (String) cbPhongKham.getSelectedItem();
        String[] tach = phongChon.split(" - ");
        PhongKham pk = new PhongKham(tach[0], tach[1], "Chuyên khoa", "Trang thiết bị chuẩn y tế");

        HoSoKhamBenh hs = new HoSoKhamBenh(
                txtMaHS.getText(),
                txtNgayKham.getText(),
                txtTrieuChung.getText().trim(),
                chanDoan,
                pk
        );
        hs.setBenhNhan(benhNhanDangChon);

        if (!donThuocTam.getDsThuoc().isEmpty()) {
            hs.setDonThuoc(donThuocTam);
        }

        boolean thanhCong = client.saveHoSoKham(hs);

        if (thanhCong) {
            JOptionPane.showMessageDialog(this, "Lưu hồ sơ khám và kê đơn thành công vào CSDL!");
            benhNhanDangChon = null;
            khoiTaoPhienKhamMoi();
        } else {
            JOptionPane.showMessageDialog(this, "Lỗi khi lưu lên Server!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}