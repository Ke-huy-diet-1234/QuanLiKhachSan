package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import logic.Authenticator;
import logic.User;

public class LoginUI extends JFrame {
    public LoginUI() {
        test.icon(this);
        setTitle("Trang chủ");
        setSize(600, 300);
        setResizable(false); // Không cho thu phóng
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Panel chứa ảnh
        JLabel imageLabel = new JLabel();
        ImageIcon icon = new ImageIcon(getClass().getResource("/assets/hotelicon2.jpg"));
        Image img = icon.getImage().getScaledInstance(250, 300, Image.SCALE_SMOOTH);
        imageLabel.setIcon(new ImageIcon(img));
        add(imageLabel, BorderLayout.WEST);

        // Panel chứa form đăng nhập
        JPanel loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        Font customFont = new Font("Arial", Font.PLAIN, 14); // Font chữ

        // Label và TextField tài khoản
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel userLabel = new JLabel("Tài khoản:");
        userLabel.setFont(customFont);
        loginPanel.add(userLabel, gbc);

        gbc.gridx = 1;
        JTextField usernameField = new JTextField(15);
        usernameField.setFont(customFont);
        usernameField.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY)); // Dòng kẻ mỏng ngang
        loginPanel.add(usernameField, gbc);

        // Label và PasswordField mật khẩu
        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel passLabel = new JLabel("Mật khẩu:");
        passLabel.setFont(customFont);
        loginPanel.add(passLabel, gbc);

        gbc.gridx = 1;
        JPasswordField passwordField = new JPasswordField(15);
        passwordField.setFont(customFont);
        passwordField.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY)); // Dòng kẻ mỏng ngang
        loginPanel.add(passwordField, gbc);

        // Button đăng nhập (bo tròn, thu nhỏ)
        gbc.gridx = 1;
        gbc.gridy = 2;
        JButton loginButton = new JButton("Đăng nhập") {
            @Override
            protected void paintComponent(Graphics g) {
                if (!isOpaque()) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(getBackground());
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
                }
                super.paintComponent(g);
            }
        };

        loginButton.setFont(new Font("Arial", Font.BOLD, 12)); // Thu nhỏ chữ
        loginButton.setPreferredSize(new Dimension(100, 30)); // Thu nhỏ nút
        loginButton.setBackground(new Color(0, 123, 255));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10)); // Giữ padding nhỏ hơn

        loginPanel.add(loginButton, gbc);

        add(loginPanel, BorderLayout.CENTER);

        // Sự kiện khi bấm nút đăng nhập
        ActionListener loginAction = e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());

            User role = Authenticator.authenticate(username, password);
            if (role == null) {
                JOptionPane.showMessageDialog(this, "Sai tài khoản hoặc mật khẩu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            } else if (role.getState().equals("inactive")) {
                JOptionPane.showMessageDialog(this, "Tài khoản của bạn đã bị khóa!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Đăng nhập thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                setVisible(false);
                new Dashboard(role.getRole());
                dispose();
            }
        };

        loginButton.addActionListener(loginAction);

        // Nhấn Enter để đăng nhập
        KeyAdapter enterKeyListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    loginAction.actionPerformed(null);
                }
            }
        };

        usernameField.addKeyListener(enterKeyListener);
        passwordField.addKeyListener(enterKeyListener);
        loginButton.addKeyListener(enterKeyListener);

        setVisible(true);
    }
}
