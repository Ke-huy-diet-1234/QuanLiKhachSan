package ui;

import database.BookingManagement;
import database.BookingService;
import database.ServiceManagement;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class BookServiceDialog extends JDialog {
    private JComboBox<String> roomNumberComboBox;
    private JComboBox<String> serviceComboBox;
    private JTextField quantityField; // Đổi từ JSpinner sang JTextField để nhập số lượng linh hoạt hơn
    private JButton confirmButton, cancelButton;
    private List<String[]> services;

    public BookServiceDialog(JFrame parent, List<String[]> services) {
        super(parent, "Đặt Dịch Vụ", true);
        this.services = services;

        setSize(450, 250);
        setLayout(new GridBagLayout());
        setLocationRelativeTo(parent);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Số phòng
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(new JLabel("Số phòng:"), gbc);

        gbc.gridx = 1;
        roomNumberComboBox = new JComboBox<>();
        loadOccupiedRooms(); // Đổ dữ liệu phòng từ DB
        add(roomNumberComboBox, gbc);

        // Dịch vụ
        gbc.gridx = 0;
        gbc.gridy = 1;
        add(new JLabel("Chọn dịch vụ:"), gbc);

        gbc.gridx = 1;
        serviceComboBox = new JComboBox<>();
        loadServices(); // Đổ dữ liệu dịch vụ từ DB
        add(serviceComboBox, gbc);

        // Số lượng
        gbc.gridx = 0;
        gbc.gridy = 2;
        add(new JLabel("Số lượng:"), gbc);

        gbc.gridx = 1;
        quantityField = new JTextField(5);
        add(quantityField, gbc);

        // Nút xác nhận & hủy
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;

        JPanel buttonPanel = new JPanel();
        confirmButton = new JButton("Xác nhận");
        cancelButton = new JButton("Hủy");
        confirmButton.setPreferredSize(new Dimension(120, 35));
        cancelButton.setPreferredSize(new Dimension(120, 35));
        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, gbc);

        confirmButton.addActionListener(e -> bookService());
        cancelButton.addActionListener(e -> dispose());
    }

    private void loadOccupiedRooms() {
        roomNumberComboBox.removeAllItems();
        List<String> occupiedRooms = BookingManagement.getOccupiedRooms(); // Lấy danh sách phòng đang thuê
        for (String room : occupiedRooms) {
            System.out.println("Hahahah");
            roomNumberComboBox.addItem(room);
        }
    }

    private void loadServices() {
        serviceComboBox.removeAllItems();
        for (String[] service : services) {
            serviceComboBox.addItem(service[0]); // Thêm tên dịch vụ
        }
    }

    private void bookService() {
        String roomNumber = (String) roomNumberComboBox.getSelectedItem();
        String service = (String) serviceComboBox.getSelectedItem();
        String quantityText = quantityField.getText().trim();

        // Kiểm tra số lượng nhập vào có hợp lệ không
        int quantity;
        try {
            quantity = Integer.parseInt(quantityText);
            if (quantity <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số lượng hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Gọi phương thức bookService từ ServiceManagement
        boolean success = BookingService.bookService(roomNumber, service, quantity);
        if (success) {
            JOptionPane.showMessageDialog(this, "Đặt dịch vụ thành công!\nPhòng: " + roomNumber +
                    "\nDịch vụ: " + service + "\nSố lượng: " + quantity);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Không thể đặt dịch vụ! Vui lòng kiểm tra lại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}