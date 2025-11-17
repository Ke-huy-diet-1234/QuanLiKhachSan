package ui;

import database.Except;
import database.Invoices;
import database.Invoicesp2;
import logic.ServiceOrder;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static database.Invoicesp2.getRoomPaymentStatus;
import static database.Invoicesp2.getServicePaymentStatus;

public class CustomerListUI extends JPanel {
        private JTextField dayField, yearField;
        private JComboBox<String> monthBox;
        private JButton filterButton, payButton;
        private JTable unpaidInvoicesTable, servicesTable, roomsTable;
        private DefaultTableModel unpaidModel, servicesModel, roomsModel;

        public CustomerListUI() {
            setLayout(new BorderLayout(10, 10));
            setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            // Panel lọc hóa đơn
            JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
            filterPanel.setBorder(BorderFactory.createTitledBorder("Lọc hóa đơn"));

            filterPanel.add(new JLabel("Ngày:"));
            dayField = new JTextField(2);
            filterPanel.add(dayField);

            filterPanel.add(new JLabel("Tháng:"));
            String[] months = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12"};
            monthBox = new JComboBox<>(months);
            filterPanel.add(monthBox);

            filterPanel.add(new JLabel("Năm:"));
            yearField = new JTextField(4);
            filterPanel.add(yearField);

            filterButton = new JButton("Lọc hóa đơn");
            filterPanel.add(filterButton);

            add(filterPanel, BorderLayout.NORTH);

            // Bảng danh sách hóa đơn chưa thanh toán
            JPanel tablePanel = new JPanel(new BorderLayout());
            tablePanel.setBorder(BorderFactory.createTitledBorder("Danh sách khách hàng đã thanh toán"));

            String[] columns = {"Booking ID", "Khách hàng","Loại","Số ngày/giờ", "Check-in", "Check-out", "Tổng tiền", "Trạng thái"};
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

            payButton = new JButton("Xem hóa đơn chi tiết");

            JPanel buttonPanel = new JPanel();
            buttonPanel.add(payButton);
            add(buttonPanel, BorderLayout.SOUTH);

            // Load dữ liệu khi khởi tạo
            loadBookingData(null, null, null);

            // Sự kiện lọc hóa đơn
            filterButton.addActionListener(e -> {
                String day = dayField.getText().trim();
                String month = monthBox.getSelectedItem().toString();
                String year = yearField.getText().trim();
                loadBookingData2(day, month, year);
            });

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
                Map<String, Double> exceptData = Except.getExceptByBookingId(bookingId);
                String x = currencyFormat.format(Invoicesp2.getCancelFee(bookingId));
                panel.add(new JLabel("Số tiền cọc đã thanh toán: " + x + " VND"), gbc);
                String y = currencyFormat.format(exceptData.get("x"));
                panel.add(new JLabel("Số tiền hoàn cọc (VND): " + y), gbc);
                String z = currencyFormat.format(exceptData.get("y"));

                panel.add(new JLabel("Số tiền phạt (VND): "+ z), gbc);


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
                double finalTotal = Except.getTotalPriceByBookingId(bookingId);
                panel.add(new JLabel("💰 Tổng tiền thanh toán : " + currencyFormat.format(finalTotal) + " VND"), gbc);
                JOptionPane.showMessageDialog(this, panel, "Chi tiết hóa đơn", JOptionPane.INFORMATION_MESSAGE);
            });


        }

    private void loadBookingData(String day, String month, String year) {
        unpaidModel.setRowCount(0);
        List<Map<String, Object>> bookings = Invoices.getAllBookingDetails();

        for (Map<String, Object> booking : bookings) {
            int bookingId = (int) booking.get("booking_id");

            if (getRoomPaymentStatus(bookingId).equals("Paid")) {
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

    private void loadBookingData2(String day, String month, String year) {
        unpaidModel.setRowCount(0);
        List<Map<String, Object>> bookings = Invoices.getAllBookingDetails();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        // Lấy năm hiện tại
        Calendar now = Calendar.getInstance();
        int currentYear = now.get(Calendar.YEAR);

        for (Map<String, Object> booking : bookings) {
            int bookingId = (int) booking.get("booking_id");

            if (getRoomPaymentStatus(bookingId).equals("Paid")) {
                String checkOutTime = Invoices.getCheckOutTime(bookingId);

                // Kiểm tra nếu có ngày check-out
                if (checkOutTime != null && !checkOutTime.isEmpty()) {
                    try {
                        Date checkOutDate = sdf.parse(checkOutTime);

                        Calendar cal = Calendar.getInstance();
                        cal.setTime(checkOutDate);

                        int checkOutDay = cal.get(Calendar.DAY_OF_MONTH);
                        int checkOutMonth = cal.get(Calendar.MONTH) + 1; // Tháng trong Java bắt đầu từ 0
                        int checkOutYear = cal.get(Calendar.YEAR);

                        // Chuyển đổi giá trị nhập vào thành số
                        int inputDay = (day != null && !day.isEmpty()) ? Integer.parseInt(day) : -1;
                        int inputMonth = (month != null && !month.isEmpty()) ? Integer.parseInt(month) : -1;
                        int inputYear = (year != null && !year.isEmpty()) ? Integer.parseInt(year) : -1;

                        // Kiểm tra điều kiện lọc
                        boolean isMatch = true;

                        // Nếu nhập ngày, tháng, năm → phải khớp tất cả
                        if (inputDay != -1 && inputMonth != -1 && inputYear != -1) {
                            isMatch = (inputDay == checkOutDay && inputMonth == checkOutMonth && inputYear == checkOutYear);
                        }
                        // Nếu chỉ nhập tháng + năm → lọc theo tháng & năm
                        else if (inputMonth != -1 && inputYear != -1) {
                            isMatch = (inputMonth == checkOutMonth && inputYear == checkOutYear);
                        }
                        // Nếu chỉ nhập tháng → lọc theo tháng & năm hiện tại
                        else if (inputMonth != -1) {
                            isMatch = (inputMonth == checkOutMonth && checkOutYear == currentYear);
                        }
                        // Nếu chỉ nhập năm → lọc theo năm
                        else if (inputYear != -1) {
                            isMatch = (inputYear == checkOutYear);
                        }
                        // Nếu không nhập gì → hiển thị tất cả
                        if (!isMatch) continue; // Nếu không khớp, bỏ qua hóa đơn
                    } catch (ParseException e) {
                        System.out.println("Lỗi parse ngày check-out: " + e.getMessage());
                        continue;
                    }
                }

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
                        checkOutTime,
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


