import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // Database credentials
    private static final String URL = "jdbc:mysql://localhost:3306/manufacturing_system?useSSL=false";
    private static final String USER = "root";     
    private static final String PASSWORD = "root"; // your password

    public static Connection getConnection() {
        Connection conn = null;
        try {
            // Old driver class for MySQL 5.1
            Class.forName("com.mysql.jdbc.Driver");
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Database connected successfully!");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC Driver not found!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("❌ Database connection failed!");
            e.printStackTrace();
        }
        return conn;
    }

    public static void main(String[] args) {
        Connection testConn = getConnection();
        if (testConn != null) {
            System.out.println(" Connection test successful!");
        } else {
            System.out.println(" Connection test failed!");
        }
    }
}
