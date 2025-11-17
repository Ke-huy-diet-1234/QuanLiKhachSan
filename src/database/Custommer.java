package database;


import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Custommer {
    private static final String DB_URL = "jdbc:sqlite:hotel_management.db";

    public static List<String> createCustomer(String name, String phone, String email, String address, String cccd) {
        String insertQuery = "INSERT INTO customers (name, phone, email, address, cccd) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, name);
            stmt.setString(2, phone);
            stmt.setString(3, email);
            stmt.setString(4, address);
            stmt.setString(5, cccd);

            int rowsInserted = stmt.executeUpdate();
            if (rowsInserted > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int customerId = generatedKeys.getInt(1);
                        return getCustomerById(customerId); // Trả về danh sách thông tin khách hàng
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("❌ Lỗi SQL khi tạo khách hàng: " + e.getMessage());
        }
        return new ArrayList<>(); // Trả về danh sách rỗng nếu có lỗi
    }


    public static List<String> getCustomerById(int customerId) {
        String query = "SELECT * FROM customers WHERE id = ?";
        List<String> customerData = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    customerData.add("ID: " + rs.getInt("id"));
                    customerData.add("Name: " + rs.getString("name"));
                    customerData.add("Phone: " + rs.getString("phone"));
                    customerData.add("Email: " + rs.getString("email"));
                    customerData.add("Address: " + rs.getString("address"));
                    customerData.add("CCCD: " + rs.getString("cccd"));
                }
            }

        } catch (SQLException e) {
            System.out.println("❌ Lỗi SQL khi lấy thông tin khách hàng: " + e.getMessage());
        }
        return customerData;
    }

    public static void main(String[] args) {
        List<String> newCustomer = createCustomer("Nguyễn Văn A", "0987654321", "nguyenvana@gmail.com", "Hà Nội", "123456789");

        if (!newCustomer.isEmpty()) {
            System.out.println("✅ Khách hàng được tạo thành công:");
            newCustomer.forEach(System.out::println);
        } else {
            System.out.println("❌ Tạo khách hàng thất bại.");
        }
    }
}
