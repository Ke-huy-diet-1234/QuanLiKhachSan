
package  ui;
import javax.swing.*;
        import java.awt.*;

public class StatisticalUI extends JPanel {
    public StatisticalUI() {
        setLayout(new BorderLayout());
        JLabel title = new JLabel("Quản lý Check out", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));

        add(title, BorderLayout.NORTH);
        add(new JLabel("Nội dung trang Check out ở đây...", SwingConstants.CENTER), BorderLayout.CENTER);
    }
}
