package server.dao;

import javax.sql.DataSource;
import java.sql.*;
import java.util.Optional;

/**
 * DAO for user authentication and registration.
 */
public class UserDao {
    private final DataSource dataSource;

    public UserDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Registers a new user with the given login and password hash.
     *
     * @param login    the desired unique login
     * @param passHash the SHA-224 hash of the password
     * @return true if registration succeeded, false if login already exists
     * @throws SQLException on database errors
     */
    public boolean registerUser(String login, String passHash) throws SQLException {
        String sql = "INSERT INTO users (login, pass_hash) VALUES (?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, passHash);
            ps.executeUpdate();
            return true;
        } catch (SQLException ex) {
            // 23505 = unique_violation in PostgreSQL
            if ("23505".equals(ex.getSQLState())) {
                return false;
            }
            throw ex;
        }
    }

    /**
     * Retrieves the stored password hash for a given login.
     *
     * @param login the user login
     * @return Optional containing the hash if found, or empty if no such user
     * @throws SQLException on database errors
     */
    public Optional<String> getPasswordHashByLogin(String login) throws SQLException {
        String sql = "SELECT pass_hash FROM users WHERE login = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(rs.getString("pass_hash"));
                } else {
                    return Optional.empty();
                }
            }
        }
    }

    /**
     * Retrieves the user_id for a given login.
     *
     * @param login the user login
     * @return Optional containing the user_id if found, or empty if no such user
     * @throws SQLException on database errors
     */
    public Optional<Integer> getUserIdByLogin(String login) throws SQLException {
        String sql = "SELECT user_id FROM users WHERE login = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(rs.getInt("user_id"));
                } else {
                    return Optional.empty();
                }
            }
        }
    }
}