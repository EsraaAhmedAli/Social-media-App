package database;

import java.sql.*;

public class DatabaseConnection {
    
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/socialmedia_db?useSSL=false&serverTimezone=UTC";
    private static final String USERNAME = "root";  
    private static final String PASSWORD = "123456";  
    
    private static Connection connection = null;
    
    public static Connection getConnection() {
        if (connection == null) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                System.out.println("🔄 Connecting to database...");
                
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                System.out.println("✅ Connected to database successfully!");
                
            } catch (ClassNotFoundException e) {
                System.out.println("❌ MySQL Driver not found!");
                e.printStackTrace();
            } catch (SQLException e) {
                System.out.println("❌ Connection failed!");
                System.out.println("Error: " + e.getMessage());
                e.printStackTrace();
            }
        }
        return connection;
    }
    
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
                System.out.println("✅ Connection closed!");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    public static void main(String[] args) {
        Connection conn = getConnection();
        if (conn != null) {
            try {
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT '✅ Connection successful' as message");
                if (rs.next()) {
                    System.out.println(rs.getString("message"));
                }
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                closeConnection();
            }
        }
    }
}