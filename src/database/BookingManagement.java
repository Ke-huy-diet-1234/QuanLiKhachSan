package database;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BookingManagement {
    private static final String DB_URL = "jdbc:sqlite:hotel_management.db";



    public static List<String> getAvailableRooms() {
        List<String> availableRooms = new ArrayList<>();
        String query = "SELECT room_number FROM rooms " +
                "WHERE state = 'active' AND status IN ('Available', 'Cleaning') " +
                "ORDER BY room_number ASC";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                availableRooms.add(rs.getString("room_number"));
            }

        } catch (SQLException e) {
            System.out.println("❌ SQL Error: " + e.getMessage());
            e.printStackTrace();
        }
        return availableRooms;
    }

    public static int createBooking(int userId, int customerId, String type,
                                    Integer daysBooked, Integer hoursBooked, double cancelFee, String status) {
        String query = "INSERT INTO bookings (user_id, customer_id, type, days_booked, hours_booked, cancel_fee, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, customerId);
            stmt.setString(3, type);
            stmt.setObject(4, daysBooked, Types.INTEGER);
            stmt.setObject(5, hoursBooked, Types.INTEGER);
            stmt.setDouble(6, cancelFee);
            stmt.setString(7, status);

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1); // Trả về ID của booking mới tạo
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("❌ SQL Error: " + e.getMessage());
            e.printStackTrace();
        }
        return -1; // Trả về -1 nếu có lỗi
    }


    public static boolean updateBookingDetails(int bookingId, String checkIn, String checkOut,
                                               String actualCheckOut, double totalPrice, String status) {
        String query = "UPDATE bookings SET check_in = ?, check_out = ?, actual_check_out = ?, total_price = ?, status = ? " +
                "WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, checkIn);
            stmt.setString(2, checkOut);
            stmt.setString(3, actualCheckOut);
            stmt.setDouble(4, totalPrice);
            stmt.setString(5, status); // Đúng vị trí của 'status'
            stmt.setInt(6, bookingId); // Đúng vị trí của 'bookingId'

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0; // Trả về true nếu cập nhật thành công

        } catch (SQLException e) {
            System.out.println("❌ SQL Error: " + e.getMessage());
            e.printStackTrace();
        }
        return false; // Trả về false nếu có lỗi
    }

    public static boolean updateBookingTotalPrice(int bookingId, double totalPrice) {
        String query = "UPDATE bookings SET total_price = ? WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setDouble(1, totalPrice);
            stmt.setInt(2, bookingId);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0; // Trả về true nếu cập nhật thành công

        } catch (SQLException e) {
            System.out.println("❌ SQL Error: " + e.getMessage());
            e.printStackTrace();
        }
        return false; // Trả về false nếu có lỗi
    }

    public static boolean createBookingRooms(int bookingId, List<String> selectedRooms, boolean temp) {
        if (selectedRooms.isEmpty()) {
            System.out.println(" Không có phòng nào được chọn!");
            return false;
        }

        String getRoomQuery = "SELECT id, price,price_per_hour FROM rooms WHERE room_number = ?";
        String insertBookingRoomQuery = "INSERT INTO booking_rooms (booking_id, room_id, price_per_room) VALUES (?, ?, ?)";
        String updateRoomStatusQuery = "UPDATE rooms SET status = 'Booked' WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement getRoomStmt = conn.prepareStatement(getRoomQuery);
             PreparedStatement insertStmt = conn.prepareStatement(insertBookingRoomQuery);
             PreparedStatement updateRoomStmt = conn.prepareStatement(updateRoomStatusQuery)) {

            conn.setAutoCommit(false); // Bắt đầu transaction

            for (String roomNumber : selectedRooms) {
                getRoomStmt.setString(1, roomNumber);
                ResultSet rs = getRoomStmt.executeQuery();

                if (rs.next()) {
                    int roomId = rs.getInt("id");
                    double pricePerDay = rs.getDouble("price");
                    double pricePerHour = rs.getDouble("price_per_hour");
                    double pricePerRoom = (temp == true) ? pricePerDay : pricePerHour;
                    insertStmt.setInt(1, bookingId);
                    insertStmt.setInt(2, roomId);
                    insertStmt.setDouble(3, pricePerRoom);
                    insertStmt.addBatch();

                    updateRoomStmt.setInt(1, roomId);
                    updateRoomStmt.addBatch();
                } else {
                    System.out.println("⚠️ Không tìm thấy phòng: " + roomNumber);
                }
            }

            int[] rowsInserted = insertStmt.executeBatch();
            int[] rowsUpdated = updateRoomStmt.executeBatch();
            conn.commit(); // Xác nhận transaction

            return rowsInserted.length > 0 && rowsUpdated.length > 0;

        } catch (SQLException e) {
            System.out.println("❌ Lỗi SQL khi tạo booking_rooms: " + e.getMessage());
            return false;
        }
    }
    public static Map<String, Object> getRoomBookingInfo(String roomNumber) {
        Map<String, Object> roomInfo = new HashMap<>();
        String query = "SELECT b.id AS booking_id, c.name AS customer_name, " +
                "b.check_in, b.check_out, b.status, " +
                "b.days_booked, b.hours_booked, " + // Lấy cả số giờ thuê
                "r.room_number, r.type, r.price, r.status AS room_status " +
                "FROM bookings b " +
                "JOIN booking_rooms br ON b.id = br.booking_id " +
                "JOIN rooms r ON br.room_id = r.id " +
                "JOIN customers c ON b.customer_id = c.id " +
                "WHERE r.room_number = ? AND b.status IN ('Pending', 'Checked-In')";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, roomNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    roomInfo.put("booking_id", rs.getInt("booking_id"));
                    roomInfo.put("customer_name", rs.getString("customer_name"));
                    roomInfo.put("check_in", rs.getString("check_in"));
                    roomInfo.put("check_out", rs.getString("check_out"));
                    roomInfo.put("status", rs.getString("status"));
                    roomInfo.put("days_booked", rs.getInt("days_booked")); // Số ngày thuê
                    roomInfo.put("hours_booked", rs.getInt("hours_booked")); // Số giờ thuê
                    roomInfo.put("room_number", rs.getString("room_number"));
                    roomInfo.put("room_type", rs.getString("type"));
                    roomInfo.put("room_price", rs.getDouble("price"));
                    roomInfo.put("room_status", rs.getString("room_status"));
                }
            }
        } catch (SQLException e) {
            System.out.println("❌ Error fetching room booking info: " + e.getMessage());
        }
        return roomInfo;
    }

    public static List<String> getOccupiedRooms() {
        List<String> occupiedRooms = new ArrayList<>();
        String query = "SELECT r.room_number FROM rooms r " +
                "JOIN booking_rooms br ON r.id = br.room_id " +
                "JOIN bookings b ON br.booking_id = b.id " +
                "WHERE b.status IN ('Checked-In', 'Booked')";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                occupiedRooms.add(rs.getString("room_number"));
            }

        } catch (SQLException e) {
            System.out.println("❌ Lỗi khi lấy danh sách phòng đang thuê: " + e.getMessage());
        }
        return occupiedRooms;
    }

    public static boolean updateBookingDetails(int bookingId, String checkIn, String checkOut,
                                               String actualCheckOut, String status) {
        String query = "UPDATE bookings SET check_in = ?, check_out = ?, actual_check_out = ?, status = ? " +
                "WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, checkIn);
            stmt.setString(2, checkOut);
            stmt.setString(3, actualCheckOut);

            stmt.setString(4, status); // Đúng vị trí của 'status'
            stmt.setInt(5, bookingId); // Đúng vị trí của 'bookingId'

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0; // Trả về true nếu cập nhật thành công

        } catch (SQLException e) {
            System.out.println("❌ SQL Error: " + e.getMessage());
            e.printStackTrace();
        }
        return false; // Trả về false nếu có lỗi
    }

    public static void main(String[] args) {

    }

}
