package ui;
import database.BookingManagement;
import database.Custommer;
import database.Invoicesp2;
import database.RoomDatabase;
import logic.Authenticator;
import logic.User;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BookingDialog extends JDialog {
    private JTextField nameField, phoneField, emailField, addressField, cccdField, dateTimeField;
    private JRadioButton singleRoomButton, multipleRoomsButton;
    private JRadioButton rbChonNgay, rbChonGio;
    private JButton confirmButton, cancelButton;
    private JPanel roomSelectionPanel;
    private List<String> availableRooms;
    private ButtonGroup roomGroup, timeGroup;
    private JTextField depositField;
    private JLabel infoLabel;
private  BookingUI bookingUI;
    public BookingDialog(JFrame parent,BookingUI bookingUI, List<String> rooms) {
        super(parent, "Đặt phòng", true);
        this.availableRooms = rooms;
        this.bookingUI = bookingUI;
        setLayout(new BorderLayout(10, 10));

        // Form nhập thông tin khách hàng
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Nhập thông tin khách hàng"));

        formPanel.add(new JLabel("Họ và tên:"));
        nameField = new JTextField();
        formPanel.add(nameField);

        formPanel.add(new JLabel("Số điện thoại:"));
        phoneField = new JTextField();
        formPanel.add(phoneField);

        formPanel.add(new JLabel("Email:"));
        emailField = new JTextField();
        formPanel.add(emailField);

        formPanel.add(new JLabel("Địa chỉ:"));
        addressField = new JTextField();
        formPanel.add(addressField);

        formPanel.add(new JLabel("CCCD:"));
        cccdField = new JTextField();
        formPanel.add(cccdField);

        // Thêm panel chứa thông tin hiển thị (chỉ đọc)
        JPanel infoPanel = new JPanel();
        infoPanel.setBorder(BorderFactory.createTitledBorder("Thông tin bổ sung"));
        infoLabel = new JLabel("Giá trị mặc định");
        infoPanel.add(infoLabel);
        User currentUser = Authenticator.getCurrentUser();
        if (currentUser != null) {
            String infoText = "Tên nhân viên đặt phòng: " + currentUser.getName() + " (" + currentUser.getRole() + ")";
            setInfoText(infoText);
        }

// Gom formPanel và infoPanel vào một panel chung
        JPanel customerInfoPanel = new JPanel(new BorderLayout());
        customerInfoPanel.add(formPanel, BorderLayout.CENTER);
        customerInfoPanel.add(infoPanel, BorderLayout.SOUTH);

        add(customerInfoPanel, BorderLayout.CENTER);

        // Chọn loại phòng
        JPanel roomPanel = new JPanel();
        roomPanel.setBorder(BorderFactory.createTitledBorder("Chọn loại phòng"));
        singleRoomButton = new JRadioButton("Phòng đơn", true);
        multipleRoomsButton = new JRadioButton("Nhiều phòng");
        roomGroup = new ButtonGroup();
        roomGroup.add(singleRoomButton);
        roomGroup.add(multipleRoomsButton);
        roomPanel.add(singleRoomButton);
        roomPanel.add(multipleRoomsButton);

        // Chọn ngày/giờ
        JPanel timePanel = new JPanel();
        timePanel.setBorder(BorderFactory.createTitledBorder("Chọn thời gian"));
        rbChonNgay = new JRadioButton("Chọn ngày", true);
        rbChonGio = new JRadioButton("Chọn giờ");
        timeGroup = new ButtonGroup();
        timeGroup.add(rbChonNgay);
        timeGroup.add(rbChonGio);
        timePanel.add(rbChonNgay);
        timePanel.add(rbChonGio);

// Hộp nhập thời gian
        dateTimeField = new JTextField(10);
        timePanel.add(new JLabel("Nhập ngày/giờ:"));
        timePanel.add(dateTimeField);

// Tạo panel mới chứa số tiền cọc
        JPanel depositPanel = new JPanel();
        depositPanel.setBorder(BorderFactory.createTitledBorder("Nhập số tiền cọc"));
        depositField = new JTextField(10);
        depositPanel.add(new JLabel("Số tiền cọc:"));
        depositPanel.add(depositField);

// Gom roomPanel, timePanel và depositPanel vào 1 panel chung
        JPanel roomTimeContainer = new JPanel(new GridLayout(3, 1));
        roomTimeContainer.add(roomPanel);
        roomTimeContainer.add(timePanel);
        roomTimeContainer.add(depositPanel); // Đặt hộp nhập số tiền cọc ở dưới cùng

        add(roomTimeContainer, BorderLayout.NORTH);

        // Tạo panel chứa danh sách phòng và căn lên đầu
        JPanel roomContainer = new JPanel(new BorderLayout());
        roomContainer.setBorder(BorderFactory.createTitledBorder("Chọn phòng trống"));

        roomSelectionPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        updateRoomSelection();

        roomContainer.add(roomSelectionPanel, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(roomContainer);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setPreferredSize(new Dimension(150, 250));
        add(scrollPane, BorderLayout.EAST);

        // Nút xác nhận và hủy bỏ
        JPanel buttonPanel = new JPanel();
        confirmButton = new JButton("Xác nhận");
        cancelButton = new JButton("Hủy bỏ");

        confirmButton.addActionListener(e -> handleBooking());
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, BorderLayout.SOUTH);

        singleRoomButton.addActionListener(e -> updateRoomSelection());
        multipleRoomsButton.addActionListener(e -> updateRoomSelection());

        setSize(600, 450);
        setLocationRelativeTo(parent);
    }

    private void updateRoomSelection() {
        roomSelectionPanel.removeAll();
        roomSelectionPanel.setLayout(new GridLayout(0, 2, 5, 5));

        boolean isSingleRoom = singleRoomButton.isSelected();
        ButtonGroup singleRoomGroup = new ButtonGroup();

        for (String room : availableRooms) {
            String[] roomData = RoomDatabase.getRoomByNumber(room);
            JCheckBox roomCheckBox = new JCheckBox(room);
            if (roomData != null  && "VIP".equalsIgnoreCase(roomData[1])) {
                roomCheckBox.setForeground(Color.RED); // Đặt màu chữ thành đỏ nếu phòng là VIP
            }else {
               System.out.println("haha bookingDialog");
            }
            if (isSingleRoom) {
                singleRoomGroup.add(roomCheckBox);
            }
            roomSelectionPanel.add(roomCheckBox);
        }

        roomSelectionPanel.revalidate();
        roomSelectionPanel.repaint();
    }

    public  void setInfoText(String text) {
        infoLabel.setText(text);
    }


    private void handleBooking() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String address = addressField.getText().trim();
        String cccd = cccdField.getText().trim();
        String dateTime = dateTimeField.getText().trim();

        if (!name.matches("^[\\p{L}\\s]+$")) {
            JOptionPane.showMessageDialog(null, "Tên chỉ được chứa chữ cái và khoảng trắng, không được chứa số hoặc ký tự đặc biệt");
            return;
        }


        if (!phone.matches("^0\\d{9,10}$")) {
            JOptionPane.showMessageDialog(null, "Số điện thoại phải có 10 hoặc 11 số và bắt đầu bằng số 0");
            return;
        }

        if (!email.matches("^[a-zA-Z0-9._%+-]+@gmail\\.com$")) {
            JOptionPane.showMessageDialog(null, "Email phải có đuôi @gmail.com");
            return;
        }

// Validate CCCD (12 số, bắt đầu bằng 0)
        if (!cccd.matches("^0\\d{11}$")) {
            JOptionPane.showMessageDialog(null, "CCCD phải đủ 12 số và bắt đầu bằng số 0");
            return;
        }

        if (name.isEmpty() || phone.isEmpty() || address.isEmpty() || cccd.isEmpty() || dateTime.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        List<String> customerData = Custommer.createCustomer(name, phone, email, address, cccd);
        if (customerData.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không thể tạo khách hàng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int customerId = Integer.parseInt(customerData.get(0).split(": ")[1]); // Lấy ID khách hàng từ danh sách trả về


        // Lấy thông tin user đang đăng nhập
        User currentUser = Authenticator.getCurrentUser();
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "Lỗi: Không tìm thấy thông tin người dùng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int userId = currentUser.getId();

        List<String> selectedRooms = new ArrayList<>();
        for (Component comp : roomSelectionPanel.getComponents()) {
            if (comp instanceof JCheckBox checkBox && checkBox.isSelected()) {
                selectedRooms.add(checkBox.getText());
            }
        }
        if (selectedRooms.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn ít nhất một phòng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String depositText = depositField.getText().trim();
        double depositAmount = 0;

        try {
            depositAmount = Double.parseDouble(depositText);
            if (depositAmount < 0) {
                JOptionPane.showMessageDialog(this, "Số tiền cọc không được âm!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số tiền cọc hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Xác định loại đặt phòng (Ngày/Giờ)
        String type = rbChonNgay.isSelected() ? "Daily" : "Hourly";
        Integer daysBooked = rbChonNgay.isSelected() ? Integer.parseInt(dateTime) : null;
        Integer hoursBooked = rbChonGio.isSelected() ? Integer.parseInt(dateTime) : null;
        boolean isDailyBooking = rbChonNgay.isSelected();

        // Gọi hàm đặt phòng
        int bookingId  = BookingManagement.createBooking(userId, customerId, type, daysBooked, hoursBooked, depositAmount, "Pending");

        if (bookingId != 0) {
            // Gọi hàm tạo booking_rooms
            boolean success = BookingManagement.createBookingRooms(bookingId, selectedRooms,isDailyBooking);
            if (success) {
                JOptionPane.showMessageDialog(this, "Đặt phòng thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Lỗi khi thêm phòng vào đặt phòng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Đặt phòng thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
        if (selectedRooms.isEmpty()) {
            System.out.println("Không có phòng nào được chọn!");
            return;
        }

        double totalPrice = 0;
        for (String room : selectedRooms) {
            String[] roomData = RoomDatabase.getRoomByNumber(room);
            if (roomData != null) {
                double price = Double.parseDouble(roomData[2]);
                double pricePerHour = Double.parseDouble(roomData[3]);
                int bookedDays = (daysBooked != null) ? daysBooked : 1;
                int bookedHours = (hoursBooked != null) ? hoursBooked : 1;

                if (rbChonNgay.isSelected()) {
                    totalPrice += price * bookedDays; // Giá theo ngày


                } else {
                    totalPrice += pricePerHour * bookedHours; // Giá theo giờ

            }
        }
            System.out.println("tổng tiền phòng là: "+ totalPrice);
            // Tiền thuê dự kiến + tiền cọc


            Invoicesp2.insertIntoRoomInvoices(bookingId,totalPrice,"Unpaid");
            Invoicesp2.updateTotalPrice(bookingId,totalPrice);
        System.out.println("Khách hàng: " + name);
        System.out.println("SĐT: " + phone);
        System.out.println("Email: " + email);
        System.out.println("Địa chỉ: " + address);
        System.out.println("CCCD: " + cccd);
        System.out.println("Phòng đã chọn: " + selectedRooms);
        System.out.println(type + " đặt phòng: " + dateTime);


        JOptionPane.showMessageDialog(this, "Đặt phòng thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            bookingUI.loadRooms();
        dispose();
    }
}}
