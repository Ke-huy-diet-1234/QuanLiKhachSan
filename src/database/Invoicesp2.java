package database;
import java.sql.*;

public class Invoicesp2 {
    private static final String URL = "jdbc:sqlite:hotel_management.db";

    // Lấy trạng thái thanh toán của phòng
    public static String getRoomPaymentStatus(int bookingId) {
        String status = "";

        String query = "SELECT payment_status FROM room_invoices WHERE booking_id = ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, bookingId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    status = rs.getString("payment_status");
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi khi lấy trạng thái thanh toán phòng: " + e.getMessage());
        }

        return status;
    }

    // Lấy trạng thái thanh toán của dịch vụ
    public static String getServicePaymentStatus(int bookingId) {
        String status = "";

        String query = "SELECT payment_status FROM service_invoices WHERE booking_id = ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, bookingId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    status = rs.getString("payment_status");
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi khi lấy trạng thái thanh toán dịch vụ: " + e.getMessage());
        }

        return status;
    }
    public static boolean updateRoomInvoiceStatus(int bookingId) {
        String query = "UPDATE room_invoices SET payment_status = 'Paid' WHERE booking_id = ? AND payment_status = 'Unpaid'";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, bookingId);
            int rowsUpdated = pstmt.executeUpdate();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public static boolean updateServiceInvoiceStatus(int bookingId) {
        String query = "UPDATE service_invoices SET payment_status = 'Paid' WHERE booking_id = ? AND payment_status = 'Unpaid'";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, bookingId);
            int rowsUpdated = pstmt.executeUpdate();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void insertIntoRoomInvoices(int bookingId, double totalPrice, String paymentStatus) {
        String sql = "INSERT INTO room_invoices (booking_id, total_price, payment_status) "
                + "VALUES (?, ?, ?);";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookingId);
            pstmt.setDouble(2, totalPrice);
            pstmt.setString(3, paymentStatus);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Dữ liệu đã được chèn vào bảng 'room_invoices' thành công.");
            } else {
                System.out.println(" Không có dữ liệu nào được chèn vào bảng 'room_invoices'.");
            }
        } catch (SQLException e) {
            System.out.println(" Lỗi khi chèn dữ liệu vào bảng 'room_invoices': " + e.getMessage());
        }
    }
    public static void insertIntoServiceInvoices(int bookingId, int roomId, double totalPrice, String paymentStatus) {
        String sql = "INSERT INTO service_invoices (booking_id, room_id, total_price, payment_status) "
                + "VALUES (?, ?, ?, ?);";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookingId);
            pstmt.setInt(2, roomId);
            pstmt.setDouble(3, totalPrice);
            pstmt.setString(4, paymentStatus);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println(" Dữ liệu đã được chèn vào bảng 'service_invoices' thành công.");
            } else {
                System.out.println(" Không có dữ liệu nào được chèn vào bảng 'service_invoices'.");
            }
        } catch (SQLException e) {
            System.out.println(" Lỗi khi chèn dữ liệu vào bảng 'service_invoices': " + e.getMessage());
        }
    }

    public static double getCancelFee(int bookingId) {
        double cancelFee = 0;
        String query = "SELECT cancel_fee FROM bookings WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, bookingId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                cancelFee = rs.getDouble("cancel_fee");
            }

        } catch (SQLException e) {
            System.out.println("Lỗi khi lấy cancel_fee: " + e.getMessage());
        }

        return cancelFee;
    }



        public static void updateTotalPrice(int bookingId, double totalPrice) {
            String updateQuery = "UPDATE bookings SET total_price = ? WHERE id = ?";

            try (Connection conn = DriverManager.getConnection(URL);
                 PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {

                updateStmt.setDouble(1, totalPrice);
                updateStmt.setInt(2, bookingId);
                updateStmt.executeUpdate();
                System.out.println("Cập nhật tổng tiền thành công cho booking ID: " + bookingId);

            } catch (SQLException e) {
                e.printStackTrace();
            }
        }



}
