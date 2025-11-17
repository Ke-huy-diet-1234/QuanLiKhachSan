package ui;

import javax.swing.*;
import java.awt.*;

public class ServiceListUI extends  JPanel {
    public ServiceListUI() {
        setLayout(new BorderLayout());
        JLabel title = new JLabel("Danh sách dịch vụ", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));

        add(title, BorderLayout.NORTH);
        add(new JLabel("Nội dung trang Danh sách khách hàng...", SwingConstants.CENTER), BorderLayout.CENTER);
    }
}
