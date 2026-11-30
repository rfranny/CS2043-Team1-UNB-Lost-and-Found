package lostandfound;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnectionCheck {
    public static void main(String[] args) throws SQLException {
        String url = "jdbc:mysql://localhost:3306/unb_lost_and_found";
        String password = System.getenv("LOSTFOUND_DB_PASSWORD");

        if (password == null || password.isEmpty()) {
            System.out.println("Set LOSTFOUND_DB_PASSWORD in the Eclipse run configuration.");
            return;
        }

        try (Connection connection = DriverManager.getConnection(url, "lostfound_app", password);
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM users")) {

            result.next();
            System.out.println("Connected to MySQL. Users in table: " + result.getInt(1));
        }
    }
}