package database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceManagement{
    private static final String DB_URL = "jdbc:sqlite:hotel_management.db";

    public static List<String[]> getAllServices() {
        List<String[]> services = new ArrayList<>();
        String query = "SELECT * FROM services WHERE state = 'active' ORDER BY id ASC";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                String price = rs.getDouble("price") % 1 == 0 ? String.valueOf(rs.getInt("price")) : String.valueOf(rs.getDouble("price"));

                String[] service = {
                        rs.getString("name"),
                        rs.getString("description"),
                        price,
                        rs.getString("unit")
                };
                services.add(service);
            }



        } catch (SQLException e) {
            System.out.println("❌ SQL Error: " + e.getMessage());
            e.printStackTrace();
        }
        return services;
    }

    public static void addService(String name, String description, String price, String unit) {
        String sql = "INSERT INTO services (name, description, price, unit) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, description);
            pstmt.setString(3, price);
            pstmt.setString(4,unit);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void editService(String name, String description, String price, String unit, String name1 ) {
        String sql = "UPDATE services SET name = ?, description = ?  ,price =? , unit = ? WHERE name = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1,name);
            pstmt.setString(2, description);
            pstmt.setString(3,price);
            pstmt.setString(4, unit);
            pstmt.setString(5, name1 );
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void deleteService(String name) {
        String sql = "UPDATE services SET state = 'inactive' WHERE name = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public static void restoreService(String name) {
        String sql = "UPDATE services SET state = 'active' WHERE name = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public static void editService(String name, String description, String price, String unit) {
        String sql = "UPDATE services SET  description = ?  ,price =? , unit = ? WHERE name = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, description);
            pstmt.setString(2, price);
            pstmt.setString(3, unit);
            pstmt.setString(4,name);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public static boolean isNameServiceExists(String nameService) {
        String query = "SELECT COUNT(*) FROM services WHERE name = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, nameService);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    public static String[] getServiceByName(String name) {
        String query = "SELECT name, description, price,unit , state FROM  services WHERE name  = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, name);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String name1 = rs.getString("name");
                String description = rs.getString("description");
                String price = String.valueOf(rs.getInt("price"));
                String unit = rs.getString("unit");
                String state = rs.getString("state");
                return new String[]{name1, description, price, unit ,state };
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null; // Trả về null nếu không tìm thấy phòng
    }


    public static void main(String[] args) {

    }
}
