package quanlybenhvien.frame;

import javax.swing.*;
import java.awt.*;
import quanlybenhvien.client.HospitalClient;

public class MainFrame extends JFrame {
    private String role;
    private HospitalClient client;

    public MainFrame(String role, HospitalClient client) {
        this.role = role;
        this.client = client;

        setTitle("QUẢN LÝ BỆNH VIỆN - [" + role.toUpperCase() + "]");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initMenuBar();

        setLayout(new BorderLayout());

        // Header Bar
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        headerPanel.setBackground(new Color(230, 240, 250));
        headerPanel.add(new JLabel("Đang đăng nhập: " + role + " | "));
        
        JButton btnLogout = new JButton("Đăng xuất");
        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });
        headerPanel.add(btnLogout);
        add(headerPanel, BorderLayout.NORTH);

        // Tab điều hướng chức năng theo Frame đã có sẵn trong project
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 12));

        switch (role) {
            case "Quản trị viên":
                tabbedPane.addTab("Quản trị hệ thống", createFrameWrapper(new QuanTriFrame()));
                tabbedPane.addTab("Lễ tân", createFrameWrapper(new LeTanFrame()));
                tabbedPane.addTab("Bác sĩ", createFrameWrapper(new BacSiFrame()));
                tabbedPane.addTab("Nhà thuốc", createFrameWrapper(new NhaThuocFrame()));
                tabbedPane.addTab("Xét nghiệm", createFrameWrapper(new XetNghiemFrame()));
                break;
            case "Bác sĩ":
                tabbedPane.addTab("Phòng khám Bác sĩ", createFrameWrapper(new BacSiFrame()));
                break;
            case "Lễ tân":
                tabbedPane.addTab("Nghiệp vụ Lễ tân", createFrameWrapper(new LeTanFrame()));
                break;
            case "Nhà thuốc":
                tabbedPane.addTab("Quản lý Nhà thuốc", createFrameWrapper(new NhaThuocFrame()));
                break;
            case "Xét nghiệm":
                tabbedPane.addTab("Phòng Xét nghiệm", createFrameWrapper(new XetNghiemFrame()));
                break;
        }

        add(tabbedPane, BorderLayout.CENTER);
    }

    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu menuHethong = new JMenu("Hệ thống");
        JMenuItem miDangXuat = new JMenuItem("Đăng xuất");
        JMenuItem miThoat = new JMenuItem("Thoát");

        miDangXuat.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });
        miThoat.addActionListener(e -> System.exit(0));

        menuHethong.add(miDangXuat);
        menuHethong.addSeparator();
        menuHethong.add(miThoat);
        menuBar.add(menuHethong);

        setJMenuBar(menuBar);
    }

    // Hàm chuyển nội dung từ JFrame con vào JPanel tab của MainFrame
    private JPanel createFrameWrapper(JFrame frame) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(frame.getContentPane(), BorderLayout.CENTER);
        return panel;
    }
}