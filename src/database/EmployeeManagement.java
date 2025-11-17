package database;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class EmployeeManagement {
    private static final String DB_URL = "jdbc:sqlite:hotel_management.db";

    public static List<String[]> getAllUsers() {
        List<String[]> users = new ArrayList<>();
        String query = "SELECT * FROM user  where state = 'active' ORDER BY id ASC";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                String[] user = {
                        String.valueOf(rs.getInt("id")),
                        rs.getString("name"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("role"),
                        rs.getString("state")
                };
                users.add(user);
            }
        } catch (SQLException e) {
            System.out.println("❌ SQL Error: " + e.getMessage());
            e.printStackTrace();
        }
        return users;
    }


    public static void addUser(String name, String username, String password, String role) {
        String sql = "INSERT INTO user (name, username, password, role, state) VALUES (?, ?, ?, ?, 'active')";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, username);
            pstmt.setString(3, password);
            pstmt.setString(4, role);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static boolean updateUser(String id, String name, String username, String password, String role) {
        if (!isUsernameExists(username)) {
            return false; // Username đã tồn tại, không cập nhật
        }

        String sql = "UPDATE user SET name = ?, username = ?, password = ? , role  = ? WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, username);
            pstmt.setString(3, password);
            pstmt.setString(4, role);
            pstmt.setString(5, id);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean isUsernameExists(String Username) {
        String sql = "SELECT COUNT(*) FROM user WHERE username = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, Username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void deleteUser(String id) {
        String sql = "UPDATE user SET state = 'inactive' WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public static String[] getUserByUserName(String username) {
        String query = "SELECT * FROM user WHERE username = ?"; // Kiểm tra xem bảng đúng chưa

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                // Lấy dữ liệu từ ResultSet và gán vào biến trước khi trả về
                String name = rs.getString("name");
                String user = rs.getString("username");
                String password = rs.getString("password");
                String role = rs.getString("role");
                String state = rs.getString("state");

                return new String[]{name, user, password, role, state};
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null; // Trả về null nếu không tìm thấy user
    }

    public static void restoreUser(String username) {
        String sql = "UPDATE user SET state = 'active' WHERE username = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public static void editUser(String name, String username, String password) {
        String sql = "UPDATE user SET name = ?  , password = ?  WHERE username = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1,name);
            pstmt.setString(2, password);
            pstmt.setString(3,username);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }



}
