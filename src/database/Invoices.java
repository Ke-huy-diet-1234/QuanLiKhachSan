package database;


import logic.ServiceOrder;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Invoices {
    private static final String URL = "jdbc:sqlite:hotel_management.db";
    // Lấy thông tin khách hàng thuê phòng
    public static List<Map<String, Object>> getAllBookingDetails() {
        String sql = "SELECT " +
                "b.id AS booking_id, " +
                "c.name AS customer_name, c.phone AS customer_phone, c.email AS customer_email, c.cccd AS customer_cccd, " +
                "b.check_in, b.check_out, b.type AS booking_type, b.days_booked, b.hours_booked, b.total_price, b.status AS booking_status, " +
                "r.room_number, r.type AS room_type, br.price_per_room " +
                "FROM bookings b " +
                "JOIN customers c ON b.customer_id = c.id " +
                "JOIN booking_rooms br ON b.id = br.booking_id " +
                "JOIN rooms r ON br.room_id = r.id " +
                "WHERE b.status IN ('Checked-In', 'Checked-Out')";

        List<Map<String, Object>> bookingList = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> booking = new HashMap<>();
                booking.put("booking_id", rs.getInt("booking_id"));
                booking.put("customer_name", rs.getString("customer_name"));
                booking.put("customer_phone", rs.getString("customer_phone"));
                booking.put("customer_email", rs.getString("customer_email"));
                booking.put("customer_cccd", rs.getString("customer_cccd"));
                booking.put("check_in", rs.getString("check_in"));
                booking.put("check_out", rs.getString("check_out"));
                booking.put("booking_type", rs.getString("booking_type"));
                booking.put("days_booked", rs.getInt("days_booked"));
                booking.put("hours_booked", rs.getInt("hours_booked"));
                booking.put("total_price", rs.getDouble("total_price"));
                booking.put("booking_status", rs.getString("booking_status"));
                booking.put("room_number", rs.getString("room_number"));
                booking.put("room_type", rs.getString("room_type"));
                booking.put("price_per_room", rs.getDouble("price_per_room"));

                bookingList.add(booking);
            }

        } catch (SQLException e) {
            System.out.println("❌ Lỗi SQL: " + e.getMessage());
        }

        return bookingList;
    }


    // Lấy số phòng đã thuê của khách
    public static List<Map<String, Object>> getRoomsByBookingId(int bookingId) {
        String sql = "SELECT r.room_number, r.type AS room_type, br.price_per_room " +
                "FROM booking_rooms br " +
                "JOIN rooms r ON br.room_id = r.id " +
                "WHERE br.booking_id = ?";

        List<Map<String, Object>> roomList = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookingId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> room = new HashMap<>();
                room.put("room_number", rs.getString("room_number"));
                room.put("room_type", rs.getString("room_type"));
                room.put("price_per_room", rs.getDouble("price_per_room"));
                roomList.add(room);
            }

        } catch (SQLException e) {
            System.out.println("❌ Lỗi SQL: " + e.getMessage());
        }

        return roomList;
    }
    public static List<ServiceOrder> getServicesByBookingId(int bookingId) {
        List<ServiceOrder> services = new ArrayList<>();
        String query = "SELECT s.name, s.price, so.quantity, so.total_price, so.status, so.order_time, so.room_number " +
                "FROM service_orders so " +
                "JOIN services s ON so.service_id = s.id " +
                "WHERE so.booking_id = ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, bookingId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                ServiceOrder serviceOrder = new ServiceOrder(
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("quantity"),
                        rs.getDouble("total_price"),
                        rs.getString("status"),
                        rs.getString("order_time"),
                        rs.getString("room_number")
                );
                services.add(serviceOrder);
            }
        } catch (SQLException e) {
            System.out.println("❌ Lỗi SQL: " + e.getMessage());
        }
        return services;
    }





    public static boolean confirmPayment(int bookingId) {
        String sql = "UPDATE bookings SET status = 'Checked-Out' WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookingId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.out.println("❌ Lỗi khi cập nhật thanh toán: " + e.getMessage());
            return false;
        }
    }
    public static boolean updateCheckOutStatus(int bookingId) {
        String query = "UPDATE bookings SET status = 'Checked-Out', actual_check_out = ? WHERE id = ?";
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedOrderTime = now.format(formatter);
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1,formattedOrderTime);
            pstmt.setInt(2, bookingId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public static String getCheckOutTime(int bookingId) {
        String sql = "SELECT actual_check_out FROM bookings WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookingId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("actual_check_out");
            }
        } catch (SQLException e) {
            System.out.println("❌ Lỗi khi lấy thời gian check-out: " + e.getMessage());
        }
        return "Chưa check-out";
    }

    public static List<Map<String, Object>> getAllBookings() {
        String sql = "SELECT * FROM bookings";  // Lấy toàn bộ dữ liệu từ bảng bookings
        List<Map<String, Object>> bookingList = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> booking = new HashMap<>();
                booking.put("id", rs.getInt("id"));
                booking.put("user_id", rs.getInt("user_id"));
                booking.put("customer_id", rs.getInt("customer_id"));
                booking.put("check_in", rs.getString("check_in"));
                booking.put("check_out", rs.getString("check_out"));
                booking.put("actual_check_out", rs.getString("actual_check_out"));
                booking.put("type", rs.getString("type"));
                booking.put("days_booked", rs.getInt("days_booked"));
                booking.put("hours_booked", rs.getInt("hours_booked"));
                booking.put("cancel_fee", rs.getDouble("cancel_fee"));
                booking.put("total_price", rs.getDouble("total_price"));
                booking.put("status", rs.getString("status"));

                bookingList.add(booking);
            }

        } catch (SQLException e) {
            System.out.println("❌ Lỗi khi lấy dữ liệu bookings: " + e.getMessage());
        }

        return bookingList;
    }


    public static void createRoomInvoice(int bookingId, double totalPrice, String paymentStatus) {
        String sql = "INSERT INTO room_invoices (booking_id, total_price, payment_status) VALUES (?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, bookingId);
            pstmt.setDouble(2, totalPrice);
            pstmt.setString(3, paymentStatus);
            pstmt.executeUpdate();
            System.out.println("✅ Room invoice created successfully.");
        } catch (SQLException e) {
            System.out.println("❌ Error creating room invoice: " + e.getMessage());
        }
    }

    public static void createServiceInvoice(int bookingId, int roomId, double totalPrice, String paymentStatus) {
        String sql = "INSERT INTO service_invoices (booking_id, room_id, total_price, payment_status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, bookingId);
            pstmt.setInt(2, roomId);
            pstmt.setDouble(3, totalPrice);
            pstmt.setString(4, paymentStatus);
            pstmt.executeUpdate();
            System.out.println("✅ Service invoice created successfully.");
        } catch (SQLException e) {
            System.out.println("❌ Error creating service invoice: " + e.getMessage());
        }
    }
    public static boolean updateRoomStatusToCleaning(int bookingId) {
        String query = "UPDATE rooms SET status = 'Cleaning' WHERE id IN " +
                "(SELECT room_id FROM booking_rooms WHERE booking_id = ?)";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, bookingId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.out.println("Error updating room status: " + e.getMessage());
            return false;
        }
    }
    public static boolean isRoomInvoicePaid(int bookingId) {
        String query = "SELECT COUNT(*) FROM room_invoices WHERE booking_id = ? AND payment_status = 'Unpaid'";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, bookingId);
            ResultSet rs = pstmt.executeQuery();
            return !rs.next() || rs.getInt(1) == 0; // Nếu không có bản ghi Unpaid -> Đã thanh toán hết
        } catch (SQLException e) {
            e.printStackTrace();
            return false; // Mặc định là chưa thanh toán nếu có lỗi
        }
    }

    public static boolean isServiceInvoicePaid(int bookingId) {
        String query = "SELECT COUNT(*) FROM service_invoices WHERE booking_id = ? AND payment_status = 'Unpaid'";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, bookingId);
            ResultSet rs = pstmt.executeQuery();
            return !rs.next() || rs.getInt(1) == 0; // Nếu không có bản ghi Unpaid -> Đã thanh toán hết
        } catch (SQLException e) {
            e.printStackTrace();
            return false; // Mặc định là chưa thanh toán nếu có lỗi
        }
    }

    public static void main(String[] args) {
        List<Map<String, Object>> bookings = getAllBookingDetails();
        for (Map<String, Object> booking : bookings) {
            System.out.println(booking);
        }
        int bookingId = 1;  // Thay bằng booking_id thực tế
        List<Map<String, Object>> rooms = getRoomsByBookingId(bookingId);
        for (Map<String, Object> room : rooms) {
            System.out.println(room);
        }
    }
}
