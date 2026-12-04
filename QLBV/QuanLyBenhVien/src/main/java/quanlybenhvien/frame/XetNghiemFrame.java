package quanlybenhvien.frame;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import quanlybenhvien.client.HospitalClient;
import quanlybenhvien.model.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class XetNghiemFrame extends JFrame {
    private HospitalClient client;
    private JTable tblHoSo;
    private DefaultTableModel modelHoSo;
    private JTextArea txtKetQua;
    private JComboBox<String> cbLoaiAnh;
    private JTextField txtDuongDanAnh;
    private JLabel lblPreviewAnh;
    private List<HoSoKhamBenh> listHoSoHienTai = new ArrayList<>();

    public XetNghiemFrame() {
        client = new HospitalClient("localhost", 8888);
        setTitle("PHÂN HỆ XÉT NGHIỆM & CHẨN ĐOÁN HÌNH ẢNH");
        setSize(1050, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (client != null) client.closeConnection();
            }
        });

        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        // --- BẢNG BỆNH NHÂN CHỜ XÉT NGHIỆM ---
        modelHoSo = new DefaultTableModel(new String[]{"Mã HS", "Tên BN", "Triệu Chứng", "Chẩn Đoán", "KQ Xét Nghiệm"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblHoSo = new JTable(modelHoSo);
        tblHoSo.setRowHeight(24);
        JScrollPane scrollTbl = new JScrollPane(tblHoSo);
        
        JPanel pnlLeft = new JPanel(new BorderLayout(5, 5));
        pnlLeft.setBorder(BorderFactory.createTitledBorder("Danh sách bệnh nhân / Hồ sơ khám"));
        pnlLeft.add(scrollTbl, BorderLayout.CENTER);

        JButton btnReload = new JButton("🔄 Tải lại danh sách");
        btnReload.addActionListener(e -> loadData());
        pnlLeft.add(btnReload, BorderLayout.SOUTH);

        // --- FORM NHẬP KẾT QUẢ & ĐÍNH KÈM HÌNH ẢNH Y KHOA ---
        JPanel pnlRight = new JPanel(new BorderLayout(8, 8));
        pnlRight.setBorder(BorderFactory.createTitledBorder("Cập nhật kết quả Xét nghiệm & Hình ảnh y khoa"));
        pnlRight.setPreferredSize(new Dimension(420, 0));

        // 1. Nhập text kết quả
        JPanel pnlText = new JPanel(new BorderLayout(4, 4));
        pnlText.add(new JLabel("1. Kết quả xét nghiệm máu / nước tiểu / sinh hóa:"), BorderLayout.NORTH);
        txtKetQua = new JTextArea(4, 20);
        txtKetQua.setLineWrap(true);
        pnlText.add(new JScrollPane(txtKetQua), BorderLayout.CENTER);

        // 2. Chọn file hình ảnh y khoa (X-quang, CT, MRI)
        JPanel pnlAnh = new JPanel(new BorderLayout(4, 4));
        pnlAnh.setBorder(BorderFactory.createTitledBorder("2. Đính kèm hình ảnh y khoa (X-quang, CT, MRI)"));

        JPanel pnlChon = new JPanel(new GridLayout(2, 1, 4, 4));
        cbLoaiAnh = new JComboBox<>(new String[]{"Ảnh chụp X-Quang", "Ảnh chụp cắt lớp vi tính (CT)", "Ảnh chụp cộng hưởng từ (MRI)", "Ảnh siêu âm"});
        
        JPanel rowFile = new JPanel(new BorderLayout(4, 0));
        txtDuongDanAnh = new JTextField();
        txtDuongDanAnh.setEditable(false);
        JButton btnChonFile = new JButton("📁 Chọn file ảnh...");
        rowFile.add(txtDuongDanAnh, BorderLayout.CENTER);
        rowFile.add(btnChonFile, BorderLayout.EAST);

        pnlChon.add(cbLoaiAnh);
        pnlChon.add(rowFile);

        lblPreviewAnh = new JLabel("Chưa có ảnh đính kèm", SwingConstants.CENTER);
        lblPreviewAnh.setBorder(BorderFactory.createEtchedBorder());
        lblPreviewAnh.setPreferredSize(new Dimension(140, 140));

        pnlAnh.add(pnlChon, BorderLayout.NORTH);
        pnlAnh.add(lblPreviewAnh, BorderLayout.CENTER);

        // 3. Nút lưu
        JButton btnLuuKQ = new JButton("✔ CẬP NHẬT KẾT QUẢ & LƯU HỒ SƠ");
        btnLuuKQ.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLuuKQ.setBackground(new Color(23, 162, 184));
        btnLuuKQ.setForeground(Color.WHITE);
        btnLuuKQ.setOpaque(true);
        btnLuuKQ.setContentAreaFilled(true);
        btnLuuKQ.setBorderPainted(false);
        btnLuuKQ.setPreferredSize(new Dimension(0, 40));

        pnlRight.add(pnlText, BorderLayout.NORTH);
        pnlRight.add(pnlAnh, BorderLayout.CENTER);
        pnlRight.add(btnLuuKQ, BorderLayout.SOUTH);

        add(pnlLeft, BorderLayout.CENTER);
        add(pnlRight, BorderLayout.EAST);

        // --- SỰ KIỆN ---
        tblHoSo.getSelectionModel().addListSelectionListener(e -> {
            int row = tblHoSo.getSelectedRow();
            if (row != -1 && row < listHoSoHienTai.size()) {
                HoSoKhamBenh hs = listHoSoHienTai.get(row);
                txtKetQua.setText(hs.getKetQuaXetNghiem() != null ? hs.getKetQuaXetNghiem() : "");
                if (hs.getHinhAnhYKhoa() != null) {
                    txtDuongDanAnh.setText(hs.getHinhAnhYKhoa().getDuongDanFile());
                    hienThiAnhPreview(hs.getHinhAnhYKhoa().getDuongDanFile());
                } else {
                    txtDuongDanAnh.setText("");
                    lblPreviewAnh.setIcon(null);
                    lblPreviewAnh.setText("Chưa có ảnh");
                }
            }
        });

        btnChonFile.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            int res = chooser.showOpenDialog(this);
            if (res == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                txtDuongDanAnh.setText(file.getAbsolutePath());
                hienThiAnhPreview(file.getAbsolutePath());
            }
        });

        btnLuuKQ.addActionListener(e -> xuLyLuuKetQua());
    }

    private void hienThiAnhPreview(String path) {
        try {
            ImageIcon icon = new ImageIcon(path);
            Image img = icon.getImage().getScaledInstance(130, 130, Image.SCALE_SMOOTH);
            lblPreviewAnh.setIcon(new ImageIcon(img));
            lblPreviewAnh.setText("");
        } catch (Exception ignored) {
            lblPreviewAnh.setText("Đã chọn file ảnh");
        }
    }

    private void loadData() {
        modelHoSo.setRowCount(0);
        listHoSoHienTai.clear();
        
        List<HoSoKhamBenh> list = client.getAllHoSoKham();
        if (list != null) {
            listHoSoHienTai = list;
            for (HoSoKhamBenh hs : listHoSoHienTai) {
                String tenBN = (hs.getBenhNhan() != null) ? hs.getBenhNhan().getHoTen() : "N/A";
                String kq = hs.getKetQuaXetNghiem();
                modelHoSo.addRow(new Object[]{
                    hs.getMaHS(), 
                    tenBN, 
                    hs.getTrieuChung(), 
                    hs.getChanDoan(),
                    (kq != null && !kq.trim().isEmpty() && !kq.equals("Chưa có")) ? "Đã có KQ" : "Chưa có"
                });
            }
        }
    }

    private void xuLyLuuKetQua() {
        int selectedRow = tblHoSo.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 hồ sơ bệnh nhân từ danh sách!");
            return;
        }

        String ketQuaText = txtKetQua.getText().trim();
        if (ketQuaText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập nội dung kết quả xét nghiệm!");
            return;
        }

        HoSoKhamBenh hsChon = listHoSoHienTai.get(selectedRow);
        hsChon.setKetQuaXetNghiem(ketQuaText);

        // Đính kèm hình ảnh y khoa nếu có
        String duongDan = txtDuongDanAnh.getText().trim();
        if (!duongDan.isEmpty()) {
            HinhAnhYKhoa ha = new HinhAnhYKhoa(
                "HA_" + System.currentTimeMillis() % 10000,
                (String) cbLoaiAnh.getSelectedItem(),
                new SimpleDateFormat("dd/MM/yyyy").format(new Date()),
                duongDan
            );
            hsChon.setHinhAnhYKhoa(ha);
        }

        boolean ok = client.saveHoSoKham(hsChon);

        if (ok) {
            JOptionPane.showMessageDialog(this, "Đã lưu kết quả xét nghiệm & hình ảnh y khoa thành công!");
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Lỗi khi lưu kết quả xét nghiệm lên hệ thống!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}