package database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDatabase {
    private static final String DB_URL = "jdbc:sqlite:hotel_management.db";


    public static List<String[]> getAllRooms() {
        List<String[]> rooms = new ArrayList<>();
        String query = "SELECT * FROM rooms WHERE state = 'active' ORDER BY room_number ASC";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                String price = rs.getDouble("price") % 1 == 0 ? String.valueOf(rs.getInt("price")) : String.valueOf(rs.getDouble("price"));
                String pricePerHour = rs.getDouble("price_per_hour") % 1 == 0 ? String.valueOf(rs.getInt("price_per_hour")) : String.valueOf(rs.getDouble("price_per_hour"));

                String[] room = {
                        rs.getString("room_number"),
                        rs.getString("type"),
                        price,
                        pricePerHour,
                        rs.getString("status")
                };
                rooms.add(room);
            }
        } catch (SQLException e) {
            System.out.println("❌ SQL Error: " + e.getMessage());
            e.printStackTrace();
        }
        return rooms;
    }


    public static void addRoom(String roomNumber, String type, String price, String pricePerHour) {
        String sql = "INSERT INTO rooms (room_number, type, price, price_per_hour, status) VALUES (?, ?, ?, ?, 'Available')";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, roomNumber);
            pstmt.setString(2, type);
            pstmt.setString(3, price);
            pstmt.setString(4, pricePerHour);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void editRoom(String roomNumber, String newType, String newPrice, String pricePerHour, String newRoomNumber, String status) {
        String sql = "UPDATE rooms SET type = ?, price = ?, price_per_hour = ?, room_number = ?, status = ? WHERE room_number = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newType);
            pstmt.setString(2, newPrice);
            pstmt.setString(3, pricePerHour);
            pstmt.setString(4, newRoomNumber);
            pstmt.setString(5, status);
            pstmt.setString(6, roomNumber);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void deleteRoom(String roomNumber) {
        String sql = "UPDATE rooms SET state = 'inactive' WHERE room_number = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, roomNumber);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public static void restoreRoom(String roomNumber) {
        String sql = "UPDATE rooms SET state = 'active' WHERE room_number = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, roomNumber);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    // Khôi phục phòng
    public static void editRoom(String roomNumber, String newType, String newPrice, String pricePerHour) {
        String sql = "UPDATE rooms SET type = ?, price = ?, price_per_hour = ? WHERE room_number = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newType);
            pstmt.setString(2, newPrice);
            pstmt.setString(3, pricePerHour);
            pstmt.setString(4, roomNumber);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static boolean isRoomNumberExists(String roomNumber) {
        String query = "SELECT COUNT(*) FROM rooms WHERE room_number = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, roomNumber);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    public static String[] getRoomByNumber(String roomNumber) {
        String query = "SELECT room_number, type, price, price_per_hour, status,state FROM rooms WHERE room_number = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, roomNumber);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String price = String.valueOf(rs.getDouble("price"));
                String pricePerHour = String.valueOf(rs.getDouble("price_per_hour"));
                return new String[]{
                        rs.getString("room_number"),
                        rs.getString("type"),
                        price,
                        pricePerHour,
                        rs.getString("status"),
                        rs.getString("state")
                };
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }



    public static void main(String[] args) {
        getAllRooms();
        
    }
}
