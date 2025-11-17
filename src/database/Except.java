package database;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;


public class Except {
    private static final String DB_URL = "jdbc:sqlite:hotel_management.db";
    public static void insertExcept(int bookingId, double x, double y) {
        String sql = "INSERT INTO  booking_exceptions (booking_id, x, y) VALUES (?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, bookingId);
            pstmt.setDouble(2, x);
            pstmt.setDouble(3, y);
            pstmt.executeUpdate();
            System.out.println("Thêm dữ liệu vào bảng except thành công!");
        } catch (SQLException e) {
            System.err.println("Lỗi khi chèn dữ liệu vào except: " + e.getMessage());
        }
    }

    public static void updateExcept(int bookingId, double x, double y) {
        String sql = "UPDATE  booking_exceptions SET x = ?, y = ? WHERE booking_id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, x);
            pstmt.setDouble(2, y);
            pstmt.setInt(3, bookingId);
            int rowsUpdated = pstmt.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("Cập nhật dữ liệu trong bảng except thành công!");
            } else {
                System.out.println("Không tìm thấy bản ghi để cập nhật.");
            }
        } catch (SQLException e) {
            System.err.println(" Lỗi khi cập nhật except: " + e.getMessage());
        }
    }
    public static Map<String, Double> getExceptByBookingId(int bookingId) {
        String sql = "SELECT x, y FROM  booking_exceptions WHERE booking_id = ?";
        Map<String, Double> result = new HashMap<>();
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, bookingId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    result.put("x", rs.getDouble("x"));
                    result.put("y", rs.getDouble("y"));
                    System.out.println("✅ Lấy dữ liệu except thành công: " + result);
                } else {
                    System.out.println("⚠ Không tìm thấy dữ liệu for booking_id = " + bookingId);
                }
            }
        } catch (SQLException e) {
            System.err.println(" Lỗi khi lấy dữ liệu from except: " + e.getMessage());
        }
        return result;
    }
    public static double getTotalPriceByBookingId(int bookingId) {
        String sql = "SELECT total_price FROM bookings WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, bookingId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total_price");
                } else {
                    System.out.println("⚠ Không tìm thấy tổng tiền cho booking_id = " + bookingId);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi lấy tổng tiền từ bookings: " + e.getMessage());
        }
        return 0; // Mặc định trả về 0 nếu không tìm thấy hoặc lỗi xảy ra
    }

}
