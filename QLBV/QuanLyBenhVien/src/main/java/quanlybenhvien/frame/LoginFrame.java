package quanlybenhvien.frame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;
import quanlybenhvien.client.HospitalClient;
import quanlybenhvien.model.*;

public class LoginFrame extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JComboBox<String> cbRole;
    private JButton btnLogin;
    private HospitalClient client;

    public LoginFrame() {
        client = new HospitalClient("localhost", 8888);
        
        setTitle("HỆ THỐNG QUẢN LÝ BỆNH VIỆN - ĐĂNG NHẬP");
        setSize(420, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Tiêu đề
        JLabel lblTitle = new JLabel("ĐĂNG NHẬP HỆ THỐNG", JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 19));
        lblTitle.setForeground(new Color(0, 102, 204));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(lblTitle, gbc);

        // Tài khoản
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Tài khoản / Mã:"), gbc);
        
        txtUsername = new JTextField(15);
        gbc.gridx = 1; gbc.gridy = 1;
        panel.add(txtUsername, gbc);

        // Mật khẩu
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Mật khẩu:"), gbc);
        
        txtPassword = new JPasswordField(15);
        gbc.gridx = 1; gbc.gridy = 2;
        panel.add(txtPassword, gbc);

        // Vai trò
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Vai trò:"), gbc);
        
        cbRole = new JComboBox<>(new String[]{"Quản trị viên", "Bác sĩ", "Lễ tân"});
        gbc.gridx = 1; gbc.gridy = 3;
        panel.add(cbRole, gbc);

        // Nút Đăng nhập nổi bật
        btnLogin = new JButton("Đăng nhập");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogin.setBackground(new Color(0, 102, 204));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setOpaque(true);
        btnLogin.setContentAreaFilled(true);
        btnLogin.setBorderPainted(false);
        btnLogin.setPreferredSize(new Dimension(0, 36));

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(btnLogin, gbc);

        add(panel);

        btnLogin.addActionListener((ActionEvent e) -> handleLogin());
    }

    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String role = (String) cbRole.getSelectedItem();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ tài khoản và mật khẩu!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 1. Quản trị viên
        if ("Quản trị viên".equals(role)) {
            if (username.equals("admin") && password.equals("admin")) {
                JOptionPane.showMessageDialog(this, "Đăng nhập thành công vai trò Quản trị viên!");
                // Mở giao diện Quản trị
                new MainFrame(role, client).setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Tài khoản hoặc mật khẩu Quản trị viên không đúng!\n(Mặc định: admin / admin)", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
            return;
        }

        // 2. Bác sĩ (Xác thực với CSDL qua Server)
        if ("Bác sĩ".equals(role)) {
            List<BacSi> dsBacSi = client.getAllBacSi();
            BacSi bacSiDangNhap = null;

            if (dsBacSi != null) {
                for (BacSi bs : dsBacSi) {
                    // Cho phép đăng nhập bằng Tên tài khoản HOẶC Mã bác sĩ (BS01, BS02...)
                    boolean matchUser = (bs.getTenTaiKhoan() != null && bs.getTenTaiKhoan().equalsIgnoreCase(username))
                                     || (bs.getMaNguoi() != null && bs.getMaNguoi().equalsIgnoreCase(username));

                    boolean matchPass = (bs.getMatKhau() != null && bs.getMatKhau().equals(password));

                    if (matchUser && matchPass) {
                        bacSiDangNhap = bs;
                        break;
                    }
                }
            }

            if (bacSiDangNhap != null) {
                JOptionPane.showMessageDialog(this, "Xin chào BS: " + bacSiDangNhap.getHoTen() + " (" + bacSiDangNhap.getChuyenKhoa() + ")");
                
                // Mở đúng giao diện Bác Sĩ được truyền thông tin định danh
                BacSiFrame bsFrame = new BacSiFrame(bacSiDangNhap);
                bsFrame.setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Sai tài khoản hoặc mật khẩu Bác sĩ!\n(Nếu chưa có tài khoản, vui lòng liên hệ Admin để tạo)", 
                    "Lỗi đăng nhập", JOptionPane.ERROR_MESSAGE);
            }
            return;
        }

        // 3. Vai trò khác (Lễ tân)
        new MainFrame(role, client).setVisible(true);
        this.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}