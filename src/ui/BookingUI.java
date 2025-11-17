package ui;

import database.BookingManagement;
import database.RoomDatabase;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import static database.ServiceManagement.getAllServices;


public class BookingUI extends JPanel {
    private int currentFloor = 1;
    private JLabel floorLabel;
    private JButton prevButton, nextButton;
    private JPanel roomPanel;
    private JButton  addButton, editButton, deleteButton;
    private JComboBox<String> statusFilter;
    private String selectedStatus = "All";
    private JButton checkInButton;

    public BookingUI() {
        setLayout(new BorderLayout());

// Panel chứa tiêu đề tầng và combobox lọc trạng thái
        JPanel topPanel = new JPanel(new BorderLayout());

// Panel bên trái chứa combobox lọc trạng thái
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        String[] statusOptions = {"All", "Available", "Booked", "Cleaning", "Maintenance"};
        statusFilter = new JComboBox<>(statusOptions);
        leftPanel.add(statusFilter);

// Panel giữa chứa tiêu đề tầng
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        floorLabel = new JLabel("Tầng " + currentFloor, SwingConstants.CENTER);
        floorLabel.setFont(new Font("Arial", Font.BOLD, 20));
        centerPanel.add(floorLabel);

// Thêm các panel vào `topPanel`
        topPanel.add(leftPanel, BorderLayout.WEST);    // Lọc trạng thái bên trái
        topPanel.add(centerPanel, BorderLayout.CENTER); // Tiêu đề tầng ở giữa

        // Thêm sự kiện thay đổi trạng thái lọc
        statusFilter.addActionListener(e -> {
            selectedStatus = (String) statusFilter.getSelectedItem();
            loadRooms();
        });

        add(topPanel, BorderLayout.NORTH);
        // Bảng hiển thị phòng 5x5
        roomPanel = new JPanel(new GridLayout(4, 4, 20, 20));

        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        roomPanel.setPreferredSize(new Dimension(600, 600)); // Điều chỉnh kích thước

        add(roomPanel, BorderLayout.CENTER);

        // Panel chứa nút chuyển tầng
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        // Nút chuyển tầng trái
        prevButton = createButton("/assets/back.png");
        prevButton.addActionListener(e -> changeFloor(-1));

        // Nút chuyển tầng phải
        nextButton = createButton("/assets/right.png");
        nextButton.addActionListener(e -> changeFloor(1));

        buttonPanel.add(prevButton);
        buttonPanel.add(nextButton);
        add(buttonPanel, BorderLayout.SOUTH);
        JPanel actionPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        addButton = new JButton("Đặt phòng");
        editButton = new JButton("Đặt dịch vụ");
        actionPanel.add(addButton);
        actionPanel.add(editButton);

        add(actionPanel, BorderLayout.EAST);
        // Tải dữ liệu lần đầu
        loadRooms();

        addButton.addActionListener(e -> showBookingDialog());

        editButton.addActionListener(e -> showBookServiceDialog());

    }



    private void showBookServiceDialog() {
        List<String[]> services = getAllServices();
        BookServiceDialog dialog = new BookServiceDialog((JFrame) SwingUtilities.getWindowAncestor(this), services);        dialog.setVisible(true);
    }

    private void showBookingDialog() {
        List<String> availableRooms = BookingManagement.getAvailableRooms();
        BookingDialog dialog = new BookingDialog((JFrame) SwingUtilities.getWindowAncestor(this),this,availableRooms);
        dialog.setVisible(true);
    }


    // Tạo JButton với ảnh
    private JButton createButton(String imagePath) {
        ImageIcon icon = loadImage(imagePath, 50, 50);
        JButton button = new JButton(icon);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        return button;
    }

    // Hàm tải ảnh
    private ImageIcon loadImage(String path, int width, int height) {
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource(path));
            Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        } catch (Exception e) {
            System.err.println("⚠️ Không tìm thấy ảnh: " + path);
            return new ImageIcon();
        }
    }

    // Tải danh sách phòng
    public void loadRooms() {
        List<String[]> allRooms = RoomDatabase.getAllRooms(); // Lấy dữ liệu mới nhất
        roomPanel.removeAll(); // Xóa dữ liệu cũ

        for (String[] room : allRooms) {
            System.out.println("Room: " + String.join(", ", room));
        }

        int roomCount = 0;
        for (String[] room : allRooms) {
            String roomNumber = room[0];  // Số phòng
            String type = room[1];        // Loại phòng
            String price = room[2];       // Giá phòng theo ngày
            String  pricePerHour = room[3];
            String status = room[4];      // Trạng thái (VIP, trống,...)

            int floor = Integer.parseInt(roomNumber.substring(0, 1)); // Lấy số tầng từ số phòng

            if (floor == currentFloor && (selectedStatus.equals("All") || status.equals(selectedStatus))) {
                JPanel roomCard = createRoomCard(roomNumber, type, price, pricePerHour, status);
                roomPanel.add(roomCard);
                roomCount++;
            }
        }

        // Nếu ít hơn 25 phòng, thêm các ô trống
        for (int i = roomCount; i < 16; i++) {
            roomPanel.add(new JPanel());
        }

        roomPanel.revalidate();
        roomPanel.repaint();
    }

    // Tạo ô hiển thị phòng
    private JPanel createRoomCard(String roomNumber, String type, String price,String pricePerHour ,String status) {
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // 🌈 Chọn màu theo trạng thái
                Color backgroundColor;
                switch (status) {
                    case "Available":
                        backgroundColor = new Color(144, 238, 144);
                        break;
                    case "Booked":
                        backgroundColor = new Color(255, 99, 71); // Đỏ
                        break;
                    case "Cleaning":
                        backgroundColor = new Color(255, 255, 102); // Vàng
                        break;
                    case "Maintenance":
                        backgroundColor = new Color(135, 206, 250); // Xanh nước biển
                        break;
                    default:
                        backgroundColor = Color.WHITE;
                }

                g2.setColor(backgroundColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20); // 🎯 Bo góc 20px
            }
        };

        // 🎯 Bắt sự kiện click chuột
        panel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                showRoomInfo(roomNumber, type, price,pricePerHour, status);
            }
        });






        // Nhãn hiển thị số phòng
        JLabel roomLabel = new JLabel(roomNumber, SwingConstants.CENTER);
        roomLabel.setFont(new Font("Arial", Font.BOLD, 14));

        // Nhãn hiển thị giá phòng
        String priceText = "";
        if (!price.isEmpty() && !price.equals("0")) {
            priceText += price + " VND / ngày";
        }
        if (!pricePerHour.isEmpty() && !pricePerHour.equals("0")) {
            if (!priceText.isEmpty()) {
                priceText += " | ";
            }
            priceText += pricePerHour + " VND / giờ";
        }
        // Nhãn hiển thị giá phòng
        JLabel priceLabel = new JLabel(priceText, SwingConstants.CENTER);
        priceLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        // Nếu là phòng VIP, thêm ảnh vương miện
        JLabel crownLabel = null;
        if (type.equalsIgnoreCase("VIP")) {
            crownLabel = new JLabel(loadImage("/assets/princess.png", 30, 30));
        } else {
            crownLabel = new JLabel(" "); // Giữ chỗ để tránh bố cục bị lệch
        }

        // Dùng GridBagConstraints để sắp xếp các thành phần
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.anchor = GridBagConstraints.NORTH;
        if (crownLabel != null) panel.add(crownLabel, gbc);

        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(roomLabel, gbc);

        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.SOUTH;
        panel.add(priceLabel, gbc);

        // Thêm sự kiện thay đổi kích thước để cập nhật font chữ
        panel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int panelSize = Math.min(panel.getWidth(), panel.getHeight());
                int fontSize = Math.max(12, panelSize / 6);

                roomLabel.setFont(new Font("Arial", Font.BOLD, fontSize));
                priceLabel.setFont(new Font("Arial", Font.PLAIN, fontSize - 2));
            }
        });

        return panel;
    }

    private void showRoomInfo(String roomNumber, String type, String price, String pricePerHour, String status) {
        // Lấy thông tin đặt phòng
        Map<String, Object> bookingInfo = BookingManagement.getRoomBookingInfo(roomNumber);

        String customerInfo = "Chưa có khách thuê.";
        boolean isCheckedIn = false;
        int bookingId = -1; // ID đặt phòng

        if (!bookingInfo.isEmpty()) {
            bookingId = (int) bookingInfo.get("booking_id");  // Lấy booking_id
            String customerName = (String) bookingInfo.get("customer_name"); // Tên khách hàng
            String checkIn = (String) bookingInfo.get("check_in");  // Thời gian check-in
            String checkOut = (String) bookingInfo.get("check_out"); // Thời gian check-out
            int daysBooked = (int) bookingInfo.getOrDefault("days_booked", 0); // Số ngày thuê dự kiến
            int hoursBooked = (int) bookingInfo.getOrDefault("hours_booked", 0); // Số giờ thuê dự kiến
            String statusBooking = (String) bookingInfo.get("status"); // Trạng thái booking

            // Xác định khoảng thời gian thuê (ưu tiên ngày, nếu không có thì dùng giờ)
            String bookingDuration = "Thời gian thuê: ";
            if (daysBooked > 0) {
                bookingDuration += daysBooked + " ngày";
            } else if (hoursBooked > 0) {
                bookingDuration += hoursBooked + " giờ";
            } else {
                bookingDuration = "Không có thông tin thời gian thuê";
            }

            customerInfo = "Khách thuê: " + customerName +
                    "\nCheck-in: " + (checkIn != null ? checkIn : "Chưa check-in") +
                    "\nCheck-out: " + (checkOut != null ? checkOut : "Chưa có") +
                    "\n" + bookingDuration +
                    "\nTrạng thái: " + statusBooking;

            isCheckedIn = "Checked-In".equals(statusBooking);
        }

        // Tạo panel để hiển thị thông tin phòng + khách thuê
        JPanel panel = new JPanel(new BorderLayout());
        JTextArea infoArea = new JTextArea("Số phòng: " + roomNumber +
                "\nLoại: " + type +
                "\nGiá: " + price + " VND/ngày" +
                "\nGiá: " + pricePerHour + " VND/giờ" +
                "\nTrạng thái: " + status +
                "\n\n" + customerInfo);
        infoArea.setEditable(false);

        panel.add(infoArea, BorderLayout.CENTER);

        // Nút "Check-in"
        checkInButton = new JButton("Check-in");

        if (isCheckedIn) {
            checkInButton.setText("Đã Check-in");

            checkInButton.setEnabled(false);
        } else if (bookingId != -1) {
            int finalBookingId = bookingId;
            checkInButton.addActionListener(e -> handleCheckIn(finalBookingId));
        }


        panel.add(checkInButton, BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(null, panel, "Thông tin phòng", JOptionPane.INFORMATION_MESSAGE);
    }



    private void handleCheckIn(int bookingId) {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedOrderTime = now.format(formatter);

        boolean success = BookingManagement.updateBookingDetails(bookingId, formattedOrderTime, null, null, "Checked-In");

        if (success) {
            JOptionPane.showMessageDialog(null, "Check-in thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);

            if (checkInButton != null) {
                checkInButton.setText("Đã Check-in"); // Đổi tên nút
                checkInButton.setEnabled(false); // Vô hiệu hóa nút
            }

            loadRooms(); // Refresh lại danh sách phòng
        } else {
            JOptionPane.showMessageDialog(null, "Lỗi khi check-in!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }




    // Thay đổi tầng
    private void changeFloor(int direction) {
        int newFloor = currentFloor + direction;
        if (newFloor >= 1 && newFloor <= 10) { // Giới hạn từ tầng 1 đến tầng 10
            currentFloor = newFloor;
            floorLabel.setText("Tầng " + currentFloor);
            loadRooms();
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Quản lý đặt phòng");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(500, 500);
        frame.add(new BookingUI());
        frame.setVisible(true);
    }
}
