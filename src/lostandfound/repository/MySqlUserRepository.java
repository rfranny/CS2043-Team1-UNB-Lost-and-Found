package lostandfound.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import lostandfound.model.User;

public class MySqlUserRepository extends UserRepository {

    private static final String URL =
            "jdbc:mysql://localhost:3306/unb_lost_and_found";

    static Connection connect() throws SQLException {
        String password = System.getenv("LOSTFOUND_DB_PASSWORD");

        if (password == null || password.isEmpty()) {
            throw new SQLException("LOSTFOUND_DB_PASSWORD is missing.");
        }

        return DriverManager.getConnection(URL, "lostfound_app", password);
    }

    @Override
    public void save(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        String sql = "INSERT INTO users (name, email, salt, password_hash) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user.getName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getSalt());
            statement.setString(4, user.getPasswordHash());
            statement.executeUpdate();

        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Email already registered", ex);
            }
            throw new IllegalStateException("Could not save the account.", ex);
        }
    }

    @Override
    public User findByEmail(String email) {
        String sql = "SELECT id, name, email, salt, password_hash "
                   + "FROM users WHERE email = ?";

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? readUser(result) : null;
            }

        } catch (SQLException ex) {
            throw new IllegalStateException("Could not look up the account.", ex);
        }
    }

    @Override
    public List<User> findAll() {
        String sql = "SELECT id, name, email, salt, password_hash FROM users ORDER BY id";
        List<User> users = new ArrayList<>();

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                users.add(readUser(result));
            }
            return users;

        } catch (SQLException ex) {
            throw new IllegalStateException("Could not load accounts.", ex);
        }
    }

    @Override
    public int count() {
        String sql = "SELECT COUNT(*) FROM users";

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            result.next();
            return result.getInt(1);

        } catch (SQLException ex) {
            throw new IllegalStateException("Could not count accounts.", ex);
        }
    }

    private User readUser(ResultSet result) throws SQLException {
        return new User(
        		result.getInt("id"),
                result.getString("name"),
                result.getString("email"),
                result.getString("salt"),
                result.getString("password_hash")
        );
    }
}