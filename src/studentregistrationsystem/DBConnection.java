package studentregistrationsystem;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 * Database connection helper for Student Registration System.
 * Connects to the local MySQL student_db database.
 */
public class DBConnection {

    private static final String URL      = "jdbc:mysql://localhost:3306/student_db";
    private static final String USER     = "root";
    private static final String PASSWORD = "gallano123";

    public static Connection getConnection() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Connected to student_db");
        } catch (Exception e) {
            System.out.println("Connection Failed: " + e.getMessage());
        }
        return conn;
    }
}
