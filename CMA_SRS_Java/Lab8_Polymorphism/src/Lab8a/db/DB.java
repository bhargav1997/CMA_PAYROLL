package Lab8a.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DB {
    
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); // ensure driver is registered
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL driver not found in classpath", e);
        }
    }
    
    //Put the MySql Credentials and check database connecting or not
    private static final String URL = "jdbc:mysql://localhost:3306/contact_mgmt?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "admin@123";
    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
// Optional: Test the connection
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("Connected to MySQL successfully!");
        } catch (SQLException e) {
            System.out.println("Connection failed: " + e.getMessage());
        }
    }
}
