package ui;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class Dashboard extends JFrame {
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private String role;

    public Dashboard(String role) {
        test.icon(this);
        this.role = role;
        setTitle("Hotel Management System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // **Tạo menu**
        JPanel menuPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        menuPanel.setBackground(Color.LIGHT_GRAY);

        // **Danh sách menu**
        String[][] menuItems = {
                {"Đặt phòng", "BookingUI"},
                {"Check out & thanh toán", "CheckoutUI"},
                {"Lịch sử thanh toán", "CustomerListUI"},
               // {"Danh sách dịch vụ", "ServiceListUI"},
                {"Quản lí nhân viên", "EmployeeManagementUI"},
                {"Quản lí các phòng", "RoomManagementUI"},
                {"Quản lí dịch vụ", "ServiceManagementUI"},
                {"Thống kê", "StatisticalUI"}
        };

        // **Thêm nút menu**
        for (String[] item : menuItems) {
            String menuName = item[0];
            String className = item[1];

            if (role.equals("employee")) {
                switch (menuName) {
                    case "Quản lí nhân viên":
                    case "Quản lí dịch vụ":
                    case "Quản lí các phòng":
                    case "Thống kê":
                        continue; // Nhân viên không được truy cập các mục này
                }
            }

            JButton button = createStyledButton(menuName);
            button.addActionListener(e -> reloadUI(menuName, className));
            menuPanel.add(button);
        }

        // **Thêm nút Đăng xuất**
        JButton logoutButton = createStyledButton("Đăng xuất");
        logoutButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    this, "Bạn có chắc chắn muốn đăng xuất?", "Xác nhận đăng xuất", JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new ui.LoginUI(); // Quay về màn hình đăng nhập
            }
        });
        menuPanel.add(logoutButton);

        // **Tạo thanh cuộn nhưng chỉ cuộn ngang**
        JScrollPane scrollPane = new JScrollPane(menuPanel);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        scrollPane.setPreferredSize(new Dimension(900, 90));
        scrollPane.getHorizontalScrollBar().setUI(new RoundedScrollBarUI());

        // **Tạo panel chính để hiển thị UI**
        contentPanel = new JPanel();
        cardLayout = new CardLayout();
        contentPanel.setLayout(cardLayout);

        // **Thêm vào JFrame**
        add(scrollPane, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);

        // **Hiển thị giao diện mặc định**
        reloadUI("Đặt phòng", "BookingUI");

        setVisible(true);
    }

    // **Tải lại UI khi bấm vào menu**
    private void reloadUI(String menuName, String className) {
        contentPanel.removeAll(); // Xóa UI cũ

        try {
            JPanel newPanel = (JPanel) Class.forName("ui." + className).getDeclaredConstructor().newInstance();
            contentPanel.add(newPanel, menuName);
            cardLayout.show(contentPanel, menuName);
        } catch (Exception e) {
            System.err.println("Lỗi khi tải UI: " + className);
            e.printStackTrace();
        }

        contentPanel.revalidate(); // Cập nhật layout
        contentPanel.repaint(); // Làm mới giao diện
    }

    // **Tạo button có thiết kế bo tròn**
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                if (!isOpaque()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    // Vẽ nền bo tròn
                    g2.setColor(getBackground());
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                    g2.dispose();
                }
                super.paintComponent(g);
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Vẽ viền bo tròn
                g2.setColor(getForeground());
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);

                g2.dispose();
            }
        };

        button.setPreferredSize(new Dimension(200, 50));
        button.setBackground(new Color(70, 130, 180));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(100, 160, 220));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(70, 130, 180));
            }
        });

        return button;
    }

    // **Custom thanh trượt bo tròn & giảm kích thước**
    class RoundedScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            this.thumbColor = new Color(100, 160, 220);
            this.trackColor = new Color(220, 220, 220);
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return createRoundButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return createRoundButton();
        }

        private JButton createRoundButton() {
            JButton button = new JButton();
            button.setPreferredSize(new Dimension(10, 8)); // Giảm kích thước chiều dọc
            button.setBorder(BorderFactory.createEmptyBorder());
            button.setBackground(new Color(180, 180, 180));
            return button;
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            return new Dimension(10, 8); // Giảm chiều cao của thanh trượt
        }
    }
}
