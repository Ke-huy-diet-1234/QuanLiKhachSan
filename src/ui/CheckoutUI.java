package ui;

import database.BookingManagement;
import database.Invoices;
import database.Invoicesp2;
import logic.ServiceOrder;
import database.Except;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static database.Invoicesp2.*;

public class CheckoutUI extends JPanel {
    private JButton payButton, checkOutButton, viewInvoice;
    private JTable unpaidInvoicesTable, servicesTable, roomsTable;
    private DefaultTableModel unpaidModel, servicesModel, roomsModel;

    public CheckoutUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel tìm kiếm theo tên
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Tìm kiếm hóa đơn theo tên khách hàng"));

// Ô nhập tên
        filterPanel.add(new JLabel("Tên khách hàng:"));
        JTextField nameField = new JTextField(20);  // rộng hơn để dễ gõ
        filterPanel.add(nameField);

// Nút tìm kiếm
        JButton searchButton = new JButton("Tìm kiếm");
        filterPanel.add(searchButton);
        searchButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                loadBookingData(null,null,null
                        );
                return;
            }

            // Gọi hàm tìm kiếm
            loadBookingDataByName(name);
        });
        add(filterPanel, BorderLayout.NORTH);

        // Bảng danh sách hóa đơn chưa thanh toán
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Danh sách khách hàng chưa thanh toán"));

        String[] columns = {"Booking ID", "Khách hàng","Loại","Số ngày/giờ", "Check-in", "Check-out", "Tổng tiền dự kiến", "Trạng thái"};
        unpaidModel = new DefaultTableModel(columns, 0);
        unpaidModel = new DefaultTableModel(columns,  0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Không cho phép chỉnh sửa ô trong bảng
            }
        };
        unpaidInvoicesTable = new JTable(unpaidModel);
        unpaidInvoicesTable.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(unpaidInvoicesTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);


        add(tablePanel, BorderLayout.CENTER);

        // Bảng dịch vụ
        JPanel servicePanel = new JPanel(new BorderLayout());
        servicePanel.setBorder(BorderFactory.createTitledBorder("Dịch vụ sử dụng"));
        servicesModel = new DefaultTableModel(new String[]{"Tên dịch vụ", "Số lượng", "Tổng tiền", "Trạng thái", "Thời gian đặt"}, 0);
        servicesTable = new JTable(servicesModel);
        servicePanel.add(new JScrollPane(servicesTable), BorderLayout.CENTER);

        // Bảng phòng
        JPanel roomPanel = new JPanel(new BorderLayout());
        roomPanel.setBorder(BorderFactory.createTitledBorder("Danh sách phòng"));
        roomsModel = new DefaultTableModel(new String[]{"Số phòng", "Loại phòng", "Giá"}, 0);
        roomsTable = new JTable(roomsModel);
        roomPanel.add(new JScrollPane(roomsTable), BorderLayout.CENTER);

        JPanel detailPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        detailPanel.add(servicePanel);
        detailPanel.add(roomPanel);
        add(detailPanel, BorderLayout.SOUTH);

        // Nút thanh toán và Check-out
        viewInvoice = new JButton("Xem hóa đơn dự kiến");
        payButton = new JButton("Xác nhận thanh toán");
        checkOutButton = new JButton("Check-out");
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(viewInvoice);
        buttonPanel.add(payButton);
        buttonPanel.add(checkOutButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // Load dữ liệu khi khởi tạo
        loadBookingData(null, null, null);


        // Sự kiện chọn hàng trong bảng hóa đơn
        unpaidInvoicesTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && unpaidInvoicesTable.getSelectedRow() != -1) {
                int selectedRow = unpaidInvoicesTable.getSelectedRow();
                int bookingId = (int) unpaidModel.getValueAt(selectedRow, 0);
                loadServiceAndRoomData(bookingId);
            }
        });
        // Xử lí sữ kiện thanh toán
        payButton.addActionListener(e -> {
            int selectedRow = unpaidInvoicesTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một hóa đơn để thanh toán.", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int bookingId = (int) unpaidModel.getValueAt(selectedRow, 0);
            String checkOutTime = Invoices.getCheckOutTime(bookingId);
            String paymentStatus =  getRoomPaymentStatus(bookingId);
            System.out.println("abc" + paymentStatus);
            if (paymentStatus.equals( "Paid") ) {
                JOptionPane.showMessageDialog(this, "Hóa đơn đã được thanh toán, không thể thanh toán lại.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            // Kiểm tra nếu chưa check-out thì không cho thanh toán
            if (checkOutTime == null || checkOutTime.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng Check-out trước khi thanh toán!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }


            List<Map<String, Object>> rooms = Invoices.getRoomsByBookingId(bookingId);
            List<ServiceOrder> services = Invoices.getServicesByBookingId(bookingId);
            List<Map<String, Object>> bookings = Invoices.getAllBookings();

            Map<String, Object> selectedBooking = bookings.stream()
                    .filter(b -> (int) b.get("id") == bookingId)
                    .findFirst()
                    .orElse(null);

            if (selectedBooking == null) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy thông tin đặt phòng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String stayDuration = selectedBooking.get("days_booked") != null && (int) selectedBooking.get("days_booked") > 0
                    ? (int) selectedBooking.get("days_booked") + " ngày"
                    : (int) selectedBooking.get("hours_booked") + " giờ";

            // Tính thời gian thực tế ở giữa check_in và actual_check_out
            String checkIn = (String) selectedBooking.get("check_in");
            String actualCheckOut = (String) selectedBooking.get("actual_check_out");

            double actualStayHours = 0;
            String actualStayDuration = "Chưa xác định";
            Date checkInDate = null;
            Date actualCheckOutDate = null;
            long diffDays  = 0;
            if (checkIn != null && actualCheckOut != null) {
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                     checkInDate = sdf.parse(checkIn);
                     actualCheckOutDate = sdf.parse(actualCheckOut);

                    long diffInMillis = actualCheckOutDate.getTime() - checkInDate.getTime();

                    // Tính số giờ thực tế
                    actualStayHours = (double) diffInMillis / (1000 * 60 * 60);
                    System.out.println("Số giờ thực tế là: " + actualStayHours);
                    // Tính số ngày thực tế
                     diffDays = TimeUnit.MILLISECONDS.toDays(diffInMillis);
                    long remainingHours = (diffInMillis - TimeUnit.DAYS.toMillis(diffDays)) / (1000 * 60 * 60);
                    System.out.println("Số ngày thuẹc tế là: "+ diffDays);
                    actualStayDuration = diffDays > 0 ? diffDays + " ngày " + remainingHours + " giờ" : (int) actualStayHours + " giờ";
                } catch (ParseException ex) {
                    System.out.println("Lỗi khi xử lý thời gian thực tế: " + ex.getMessage());
                }
            }

            JTextField refundField = new JTextField();
            JTextField refundField1 = new JTextField();

            JPanel panel = new JPanel();
            panel.setLayout(new GridBagLayout());

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = GridBagConstraints.RELATIVE;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.anchor = GridBagConstraints.WEST;
            gbc.insets = new Insets(4, 5, 4, 5); // Khoảng cách giữa các thành phần

// Thời gian
            panel.add(new JLabel("📌 Thời gian ở dự kiến: " + stayDuration), gbc);
            panel.add(new JLabel("⏳ Thời gian thực tế: " + actualStayDuration), gbc);

// Gạch ngăn cách
            JSeparator separator1 = new JSeparator(SwingConstants.HORIZONTAL);
            separator1.setPreferredSize(new Dimension(1, 1));
            separator1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
            panel.add(separator1, gbc);
            NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
// Cọc + hoàn trả

            String x = currencyFormat.format(Invoicesp2.getCancelFee(bookingId));
            panel.add(new JLabel("Số tiền cọc đã thanh toán: " + x + " VND"), gbc);

            panel.add(new JLabel("Nhập số tiền hoàn cọc (VND):"), gbc);
            panel.add(refundField, gbc);

            panel.add(new JLabel("Nhập số tiền phạt (VND):"), gbc);
            panel.add(refundField1, gbc);

            JSeparator separatorx = new JSeparator(SwingConstants.HORIZONTAL);
            separatorx.setPreferredSize(new Dimension(1, 1));
            separatorx.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
            panel.add(separatorx, gbc);

// Danh sách phòng
            panel.add(new JLabel("📌 Danh sách phòng:"), gbc);

            double totalRoomCost = 0;


            for (Map<String, Object> room : rooms) {
                double price = (double) room.get("price_per_room");
                double roomCost = 0;

                if (selectedBooking.get("type").equals("Daily")) {
                    roomCost = price * (diffDays < 1 ? 1 : diffDays);
                } else if (selectedBooking.get("type").equals("Hourly")) {
                    roomCost = price * (actualStayHours < 1 ? 1 : actualStayHours);
                }

                String formattedTotal = currencyFormat.format(roomCost);
                panel.add(new JLabel(String.format("- Số phòng: %s | Loại: %s | Giá: %s VND | Tổng: %s VND",
                        room.get("room_number"),
                        room.get("room_type"),
                        currencyFormat.format(price),
                        formattedTotal)), gbc);

                totalRoomCost += roomCost;
            }

            String formattedRoomTotal = currencyFormat.format(totalRoomCost);
            panel.add(new JLabel("💰 Tổng tiền phòng: " + formattedRoomTotal + " VND"), gbc);

// Gạch ngăn cách sau danh sách phòng
            JSeparator separator2 = new JSeparator(SwingConstants.HORIZONTAL);
            separator2.setPreferredSize(new Dimension(1, 1));
            separator2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
            panel.add(separator2, gbc);

// Dịch vụ đã sử dụng
            panel.add(new JLabel("📌 Dịch vụ đã sử dụng:"), gbc);

            double totalServiceCost = 0;
            for (ServiceOrder serviceOrder : services) {
                panel.add(new JLabel("- " + serviceOrder.toString()), gbc);
                totalServiceCost += serviceOrder.getTotalPrice();
            }
            panel.add(new JLabel("💰 Tổng tiền dịch vụ: " + currencyFormat.format(totalServiceCost) + " VND"), gbc);

// Gạch ngăn cách sau dịch vụ
            JSeparator separator3 = new JSeparator(SwingConstants.HORIZONTAL);
            separator3.setPreferredSize(new Dimension(1, 1));
            separator3.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
            panel.add(separator3, gbc);

// Tổng thanh toán
            double finalTotal = totalRoomCost + totalServiceCost ;
            panel.add(new JLabel("💰 Tổng tiền thanh toán (chưa trừ hoàn cọc): " + currencyFormat.format(finalTotal) + " VND"), gbc);

// Hiển thị hộp thoại
            int confirm = JOptionPane.showConfirmDialog(this, panel, "Xác nhận thanh toán", JOptionPane.OK_CANCEL_OPTION);
            if (confirm != JOptionPane.OK_OPTION) {
                return;
            }

            // **Lấy số tiền hoàn cọc**
            double refundAmount = 0;
            try {
                String refundText = refundField.getText().trim();
                if (!refundText.isEmpty()) {
                    refundAmount = Double.parseDouble(refundText);
                    if (refundAmount < 0) {
                        JOptionPane.showMessageDialog(this, "Số tiền hoàn cọc không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập một số hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // **Lấy số tiền phạt**
            double penaltyAmount = 0;
            try {
                String penaltyText = refundField1.getText().trim();
                if (!penaltyText.isEmpty()) {
                    penaltyAmount = Double.parseDouble(penaltyText);
                    if (penaltyAmount < 0) {
                        JOptionPane.showMessageDialog(this, "Số tiền hoàn phạt không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập một số hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;}

            // **TÍNH TỔNG TIỀN SAU KHI TRỪ HOÀN CỌC**
            finalTotal -= refundAmount;
            finalTotal += penaltyAmount;
            // Hiển thị thông báo với tổng tiền thanh toán cuối cùng và nút đồng ý
            JPanel panel1 = new JPanel();
            panel1.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

            // Thêm thông tin tổng tiền thanh toán cuối cùng vào panel
            panel.add(new JLabel("💰 Tổng tiền thanh toán cuối cùng: " + currencyFormat.format( finalTotal)), gbc);

        // Các nút lựa chọn: Đồng ý, Hủy bỏ
            Object[] options = { "Đồng ý", "Hủy bỏ" };

            // ✅ Panel xác nhận cuối cùng
            JPanel finalPanel = new JPanel();
            finalPanel.setLayout(new BoxLayout(finalPanel, BoxLayout.Y_AXIS));
            finalPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20)); // padding

// Các dòng thông tin
            finalPanel.add(new JLabel("-Tổng tiền trước khi điều chỉnh: " + currencyFormat.format(totalRoomCost + totalServiceCost) + " VND"));
            finalPanel.add(Box.createVerticalStrut(5));

            finalPanel.add(new JLabel("-Số tiền hoàn cọc: - " + currencyFormat.format(refundAmount) + " VND"));
            finalPanel.add(Box.createVerticalStrut(5));

            finalPanel.add(new JLabel("-Số tiền phạt thêm: + " + currencyFormat.format(penaltyAmount) + " VND"));
            finalPanel.add(Box.createVerticalStrut(5));

// Tổng cuối cùng - in đậm, màu đỏ
            JLabel finalAmountLabel = new JLabel("-Tổng tiền cần thanh toán: " + currencyFormat.format(finalTotal) + " VND");
            finalAmountLabel.setFont(finalAmountLabel.getFont().deriveFont(Font.BOLD, 14f));
            finalAmountLabel.setForeground(Color.RED);
            finalPanel.add(finalAmountLabel);
            finalPanel.add(Box.createVerticalStrut(10));

            int confirm1 = JOptionPane.showOptionDialog(
                    this,
                    finalPanel, // ✔ Dùng panel mới, rõ ràng hơn
                    "Xác nhận thanh toán",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    options,
                    options[0]
            );
            // Xử lý kết quả từ người dùng
            if (confirm1 == 0) { // Nếu người dùng chọn "Đồng ý"
                // Tiến hành thanh toán thành công
                if (Invoices.confirmPayment(bookingId) && Invoices.updateRoomStatusToCleaning(bookingId)) {
                    Except.insertExcept(bookingId,refundAmount,penaltyAmount);
                    BookingManagement.updateBookingTotalPrice (bookingId,finalTotal);
                    Invoicesp2.updateRoomInvoiceStatus(bookingId);
                    JOptionPane.showMessageDialog(this, "Thanh toán thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                    loadBookingData(null, null, null);  // Tải lại dữ liệu đặt phòng (hoặc làm việc tiếp theo)
                } else {
                    JOptionPane.showMessageDialog(this, "Thanh toán thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                // Nếu người dùng chọn "Hủy bỏ"
                JOptionPane.showMessageDialog(this, "Thanh toán bị hủy bỏ.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            }

        });


        // Sự kiện Check-out
        checkOutButton.addActionListener(e -> {
            int selectedRow = unpaidInvoicesTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một hóa đơn để Check-out.", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int bookingId = (int) unpaidModel.getValueAt(selectedRow, 0);
            String checkOutTime = Invoices.getCheckOutTime(bookingId);

            if (checkOutTime != null && !checkOutTime.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Hóa đơn này đã được check-out trước đó vào: " + checkOutTime, "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn Check-out?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (Invoices.updateCheckOutStatus(bookingId)) {
                    JOptionPane.showMessageDialog(this, "Check-out thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                    loadBookingData(null, null, null);
                } else {
                    JOptionPane.showMessageDialog(this, "Check-out thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        viewInvoice.addActionListener(e ->
        {
            int selectedRow = unpaidInvoicesTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một hóa đơn để xem trước.", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int bookingId = (int) unpaidModel.getValueAt(selectedRow, 0);
            String checkOutTime = Invoices.getCheckOutTime(bookingId);
            if (checkOutTime != null ) {
                JOptionPane.showMessageDialog(this, "Vui lòng xem hóa đơn tại xác nhận thanh toán", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }


            List<Map<String, Object>> rooms = Invoices.getRoomsByBookingId(bookingId);
            List<ServiceOrder> services = Invoices.getServicesByBookingId(bookingId);
            List<Map<String, Object>> bookings = Invoices.getAllBookings();

            Map<String, Object> selectedBooking = bookings.stream()
                    .filter(b -> (int) b.get("id") == bookingId)
                    .findFirst()
                    .orElse(null);


            String stayDuration = selectedBooking.get("days_booked") != null && (int) selectedBooking.get("days_booked") > 0
                    ? (int) selectedBooking.get("days_booked") + " ngày"
                    : (int) selectedBooking.get("hours_booked") + " giờ";


            JPanel panel = new JPanel();
            panel.setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = GridBagConstraints.RELATIVE;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.anchor = GridBagConstraints.WEST;
            gbc.insets = new Insets(4, 5, 4, 5); // Khoảng cách giữa các thành phần
            // Thời gian
            panel.add(new JLabel("📌 Thời gian ở dự kiến: " + stayDuration), gbc);
            // Gạch ngăn cách
            JSeparator separator1 = new JSeparator(SwingConstants.HORIZONTAL);
            separator1.setPreferredSize(new Dimension(1, 1));
            separator1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
            panel.add(separator1, gbc);
            NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
            // Cọc + hoàn trả
            Map<String, Double> exceptData = Except.getExceptByBookingId(bookingId);
            String x = currencyFormat.format(Invoicesp2.getCancelFee(bookingId));
            panel.add(new JLabel("Số tiền cọc đã thanh toán: " + x + " VND"), gbc);

            JSeparator separatorx = new JSeparator(SwingConstants.HORIZONTAL);
            separatorx.setPreferredSize(new Dimension(1, 1));
            separatorx.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
            panel.add(separatorx, gbc);
            // Danh sách phòng
            panel.add(new JLabel("📌 Danh sách phòng:"), gbc);
            double totalRoomCost = 0;
            int stayDuration1 = selectedBooking.get("days_booked") != null && (int) selectedBooking.get("days_booked") > 0
                    ? (int) selectedBooking.get("days_booked")
                    : (int) Math.round((double) selectedBooking.get("hours_booked")) ;
            for (Map<String, Object> room : rooms) {
                double price = (double) room.get("price_per_room");
                double roomCost = 0;
                System.out.println("Thời gian" + stayDuration1);
                System.out.println("Giá tiền" + price);
                roomCost = stayDuration1 *price;
                String formattedTotal = currencyFormat.format(roomCost);

                panel.add(new JLabel(String.format("- Số phòng: %s | Loại: %s | Giá: %s VND | Tổng: %s VND",
                        room.get("room_number"),
                        room.get("room_type"),
                        currencyFormat.format(price),
                        formattedTotal)), gbc);


                         totalRoomCost += roomCost;

            }

            String formattedRoomTotal = currencyFormat.format(totalRoomCost);
            panel.add(new JLabel("💰 Tổng tiền phòng: " + formattedRoomTotal + " VND"), gbc);

            // Gạch ngăn cách sau danh sách phòng
            JSeparator separator2 = new JSeparator(SwingConstants.HORIZONTAL);
            separator2.setPreferredSize(new Dimension(1, 1));
            separator2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
            panel.add(separator2, gbc);

            // Dịch vụ đã sử dụng
            panel.add(new JLabel("📌 Dịch vụ đã sử dụng:"), gbc);

            double totalServiceCost = 0;
            for (ServiceOrder serviceOrder : services) {
                panel.add(new JLabel("- " + serviceOrder.toString()), gbc);
                totalServiceCost += serviceOrder.getTotalPrice();
            }
            panel.add(new JLabel("💰 Tổng tiền dịch vụ: " + currencyFormat.format(totalServiceCost) + " VND"), gbc);

            // Gạch ngăn cách sau dịch vụ
            JSeparator separator3 = new JSeparator(SwingConstants.HORIZONTAL);
            separator3.setPreferredSize(new Dimension(1, 1));
            separator3.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
            panel.add(separator3, gbc);

            // Tổng thanh toán
            double finalTotal = totalServiceCost+ totalRoomCost;
            panel.add(new JLabel("💰 Tổng tiền thanh toán : " + currencyFormat.format(finalTotal) + " VND"), gbc);
            JOptionPane.showMessageDialog(this, panel, "Chi tiết hóa đơn", JOptionPane.INFORMATION_MESSAGE);
        });



    }

    private void loadBookingDataByName(String name) {
        unpaidModel.setRowCount(0);
        List<Map<String, Object>> bookings = Invoices.getAllBookingDetails();

        for (Map<String, Object> booking : bookings) {
            int bookingId = (int) booking.get("booking_id");
            String name1 = (String) booking.get("customer_name");
            if (getRoomPaymentStatus(bookingId).equals("Unpaid") &&name1.toLowerCase().contains(name.toLowerCase())) {
                String checkOutTime = Invoices.getCheckOutTime(bookingId);
                NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
                String formattedTotal = currencyFormat.format(Except.getTotalPriceByBookingId(bookingId));

                String roomStatus = getRoomPaymentStatus(bookingId);
                String serviceStatus = getServicePaymentStatus(bookingId);
                String duration = "N/A";

                if ("Daily".equals(booking.get("booking_type"))) {
                    duration = booking.get("days_booked") + " ngày";
                } else if ("Hourly".equals(booking.get("booking_type"))) {
                    duration = booking.get("hours_booked") + " giờ";
                }

                unpaidModel.addRow(new Object[]{
                        booking.get("booking_id"),
                        booking.get("customer_name"),
                        booking.get("booking_type"),
                        duration,
                        booking.get("check_in"),
                        checkOutTime != null && !checkOutTime.isEmpty() ? checkOutTime : "Chưa Check-out",
                        formattedTotal + " VND",
                        roomStatus
                });
            }
        }

    }

    private void loadBookingData(String day, String month, String year) {
        unpaidModel.setRowCount(0);
        List<Map<String, Object>> bookings = Invoices.getAllBookingDetails();

        for (Map<String, Object> booking : bookings) {
            int bookingId = (int) booking.get("booking_id");

            if (getRoomPaymentStatus(bookingId).equals("Unpaid")) {  // Đảm bảo đóng mở đúng
                String checkOutTime = Invoices.getCheckOutTime(bookingId);
                NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
                String formattedTotal = currencyFormat.format(Except.getTotalPriceByBookingId(bookingId));

                String roomStatus = getRoomPaymentStatus(bookingId);
                String serviceStatus = getServicePaymentStatus(bookingId);
                String duration = "N/A";

                if ("Daily".equals(booking.get("booking_type"))) {
                    duration = booking.get("days_booked") + " ngày";
                } else if ("Hourly".equals(booking.get("booking_type"))) {
                    duration = booking.get("hours_booked") + " giờ";
                }

                unpaidModel.addRow(new Object[]{
                        booking.get("booking_id"),
                        booking.get("customer_name"),
                        booking.get("booking_type"),
                        duration,
                        booking.get("check_in"),
                        checkOutTime != null && !checkOutTime.isEmpty() ? checkOutTime : "Chưa Check-out",
                        formattedTotal + " VND",
                        roomStatus
                });
            }
        }
    }




    private void loadServiceAndRoomData(int bookingId) {
        servicesModel.setRowCount(0);
        roomsModel.setRowCount(0);
        List<Map<String, Object>> rooms = Invoices.getRoomsByBookingId(bookingId);
        for (Map<String, Object> room : rooms) {
            NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
            String formattedTotal = currencyFormat.format(room.get("price_per_room"));
            roomsModel.addRow(new Object[]{
                    room.get("room_number"),
                    room.get("room_type"),
                    formattedTotal

            });
        }
    }
}
