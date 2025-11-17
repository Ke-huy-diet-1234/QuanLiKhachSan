package database;



import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class BookingService {
    private static final String URL = "jdbc:sqlite:hotel_management.db";

    public static boolean bookService(String roomNumber, String serviceName, int quantity) {
        String checkRoomQuery = "SELECT b.id FROM bookings b " +
                "JOIN booking_rooms br ON b.id = br.booking_id " +
                "JOIN rooms r ON br.room_id = r.id " +
                "WHERE r.room_number = ? AND r.status = 'Booked' AND b.status = 'Checked-In'";

        String getServiceQuery = "SELECT id, price FROM services WHERE name = ? AND state = 'active'";
        String insertServiceOrder = "INSERT INTO service_orders (booking_id, room_number, service_id, quantity, total_price, status, order_time) \n" +
                "VALUES (?, ?, ?, ?, ?, 'Pending', ?)";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement checkRoomStmt = conn.prepareStatement(checkRoomQuery);
             PreparedStatement getServiceStmt = conn.prepareStatement(getServiceQuery);
             PreparedStatement insertOrderStmt = conn.prepareStatement(insertServiceOrder)) {

            // Kiểm tra phòng có hợp lệ không
            checkRoomStmt.setString(1, roomNumber);
            ResultSet roomResult = checkRoomStmt.executeQuery();
            if (!roomResult.next()) {
                System.out.println("❌ Phòng không hợp lệ hoặc chưa được đặt.");
                return false;
            }
            int bookingId = roomResult.getInt("id");

            // Kiểm tra dịch vụ có tồn tại không
            getServiceStmt.setString(1, serviceName);
            ResultSet serviceResult = getServiceStmt.executeQuery();
            if (!serviceResult.next()) {
                System.out.println("❌ Dịch vụ không tồn tại hoặc đã ngừng hoạt động.");
                return false;
            }
            int serviceId = serviceResult.getInt("id");
            double servicePrice = serviceResult.getDouble("price");

            // Tính tổng tiền
            double totalPrice = quantity * servicePrice;


            // Lấy thời gian hiện tại dưới dạng chuỗi để lưu vào database
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String formattedOrderTime = now.format(formatter);

            // Chèn vào service_orders
            insertOrderStmt.setInt(1, bookingId);
            insertOrderStmt.setString(2, roomNumber);
            insertOrderStmt.setInt(3, serviceId);
            insertOrderStmt.setInt(4, quantity);
            insertOrderStmt.setDouble(5, totalPrice);
            insertOrderStmt.setString(6, formattedOrderTime);
            int rowsInserted = insertOrderStmt.executeUpdate();

            if (rowsInserted > 0) {
                System.out.println("✅ Đặt dịch vụ thành công!");
                return true;
            } else {
                System.out.println("❌ Lỗi khi đặt dịch vụ.");
                return false;
            }

        } catch (SQLException e) {
            System.out.println("❌ Lỗi SQL: " + e.getMessage());
            return false;
        }
    }

    public static void main(String[] args) {

    }
}

