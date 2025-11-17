package database;

import java.sql.*;

public class DatabaseManager {
    private static final String URL = "jdbc:sqlite:hotel_management.db";

    public static void createDatabase() {
        try (Connection conn = DriverManager.getConnection(URL)) {
            if (conn != null) {
                System.out.println("Database connected successfully.");
                createTables(conn);
                insertDefaultUsers(conn);
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void createTables(Connection conn) {
        String userTable = "CREATE TABLE IF NOT EXISTS user ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "username TEXT UNIQUE NOT NULL, "
                + "password TEXT NOT NULL, "
                + "role TEXT NOT NULL, "
                + "state TEXT DEFAULT 'active' CHECK(state IN ('active', 'inactive'))"
                + ");";

        String customersTable = "CREATE TABLE IF NOT EXISTS customers ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "phone TEXT NOT NULL, "
                + "email TEXT DEFAULT NULL, "
                + "address TEXT NOT NULL, "
                + "cccd TEXT NOT NULL"
                + ");";

        String servicesTable = "CREATE TABLE IF NOT EXISTS services ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT UNIQUE NOT NULL, "
                + "description TEXT, "
                + "price REAL NOT NULL, "
                + "unit TEXT CHECK(unit IN ('kg', 'item', 'hour')) NOT NULL, "
                + "state TEXT CHECK(state IN ('active', 'inactive')) DEFAULT 'active'"
                + ");";

        String roomsTable = "CREATE TABLE IF NOT EXISTS rooms ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "room_number TEXT UNIQUE NOT NULL, "
                + "type TEXT NOT NULL CHECK(type IN ('STANDARD', 'VIP')), "
                + "price REAL NOT NULL, "
                + "price_per_hour REAL, "
                + "status TEXT NOT NULL CHECK(status IN ('Available', 'Booked', 'Cleaning', 'Maintenance')), "
                + "state TEXT DEFAULT 'active' CHECK(state IN ('active', 'inactive')) "
                + ");";


        String bookingsTable = "CREATE TABLE IF NOT EXISTS bookings ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "user_id INTEGER NOT NULL, "
                + "customer_id INTEGER NOT NULL, "
                + "check_in DATETIME DEFAULT NULL, "
                + "check_out DATETIME DEFAULT NULL, "
                + "actual_check_out DATETIME DEFAULT NULL, "
                + "type TEXT CHECK(type IN ('Daily', 'Hourly')) NOT NULL, "
                + "days_booked INTEGER DEFAULT NULL, "
                + "hours_booked INTEGER DEFAULT NULL, "
                + "cancel_fee REAL DEFAULT 0, "
                + "total_price REAL DEFAULT 0, "
                + "status TEXT CHECK(status IN ('Pending', 'Checked-In', 'Checked-Out', 'Cancelled')) NOT NULL DEFAULT 'Pending', "
                + "FOREIGN KEY (user_id) REFERENCES user(id), "
                + "FOREIGN KEY (customer_id) REFERENCES customers(id)"
                + ");";

        String bookingExceptionsTable = "CREATE TABLE IF NOT EXISTS booking_exceptions ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "booking_id INTEGER NOT NULL, "
                + "x REAL DEFAULT 0, "
                + "y REAL DEFAULT 0, "
                + "FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE"
                + ");";


        String bookingRoomsTable = "CREATE TABLE IF NOT EXISTS booking_rooms ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "booking_id INTEGER NOT NULL, "
                + "room_id INTEGER NOT NULL, "
                + "price_per_room REAL NOT NULL, "
                + "FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE, "
                + "FOREIGN KEY (room_id) REFERENCES rooms(id)"
                + ");";

        String roomInvoicesTable = "CREATE TABLE IF NOT EXISTS room_invoices ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "booking_id INTEGER NOT NULL, "
                + "total_price REAL NOT NULL, "
                + "payment_status TEXT CHECK(payment_status IN ('Paid', 'Unpaid')) NOT NULL  DEFAULT 'Unpaid', "
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE"
                + ");";



        String serviceOrdersTable = "CREATE TABLE IF NOT EXISTS service_orders ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "booking_id INTEGER, "
                + "room_number TEXT NOT NULL, "
                + "service_id INTEGER NOT NULL, "
                + "quantity INTEGER NOT NULL, "
                + "total_price REAL NOT NULL, "
                + "status TEXT CHECK(status IN ('Pending', 'Completed')) DEFAULT 'Pending', "
                + "order_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "FOREIGN KEY (booking_id) REFERENCES bookings(id), "
                + "FOREIGN KEY (service_id) REFERENCES services(id)"
                + ");";

        String serviceInvoicesTable = "CREATE TABLE IF NOT EXISTS service_invoices ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "booking_id INTEGER NOT NULL, "
                + "room_id INTEGER NOT NULL, "
                + "total_price REAL NOT NULL, "
                + "payment_status TEXT CHECK(payment_status IN ('Paid', 'Unpaid')) NOT NULL  DEFAULT 'Unpaid', "
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE, "
                + "FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE"
                + ");";

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(userTable);
            stmt.execute(customersTable);
            stmt.execute(servicesTable);
            stmt.execute(roomsTable);
            stmt.execute(bookingsTable);
            stmt.execute(bookingExceptionsTable);
            stmt.execute(bookingRoomsTable);
            stmt.execute(roomInvoicesTable);
            stmt.execute(serviceOrdersTable);
            stmt.execute(serviceInvoicesTable);
            System.out.println("Tables created successfully.");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void insertDefaultUsers(Connection conn) {
        String checkQuery = "SELECT COUNT(*) FROM user";
        String insertQuery = "INSERT INTO user (name, username, password, role, state) VALUES "
                + "('Admin User', 'admin', 'admin123', 'Admin', 'active'), "
                + "('Staff One', 'staff1', 'staff123', 'Staff', 'active'), "
                + "('Staff Two', 'staff2', 'staff456', 'Staff', 'inactive');";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(checkQuery)) {
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.execute(insertQuery);
                System.out.println("✅ Default users inserted successfully.");
            } else {
                System.out.println("⚠ Users already exist. Skipping insertion.");
            }
        } catch (SQLException e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        createDatabase();
    }
}
