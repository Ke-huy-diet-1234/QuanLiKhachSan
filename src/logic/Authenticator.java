package logic;

import java.sql.*;

public class Authenticator {
    private static final String DB_URL = "jdbc:sqlite:hotel_management.db";
    private static User currentUser; // Lưu user đã đăng nhập

    public static User authenticate(String username, String password) {
        String query = "SELECT id, name, username, role, state FROM user WHERE username = ? AND password = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, username);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                currentUser = new User(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getString("state")
                );
                return currentUser;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null; // Sai tài khoản hoặc mật khẩu
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static String getCurrentUserRole() {
        return (currentUser != null) ? currentUser.getRole() : null;
    }
}
