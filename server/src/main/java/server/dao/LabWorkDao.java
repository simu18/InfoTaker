package server.dao;

import common.model.*;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO for CRUD operations on LabWork entries.
 */
public class LabWorkDao {
    private final DataSource dataSource;

    public LabWorkDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Inserts a new LabWork into the database.
     * Returns the generated ID and sets creation_date on the LabWork object.
     */




    public int insertLabWork(LabWork lw, int userId) throws SQLException {
        String sql = "INSERT INTO labwork " +
                "(name, coord_x, coord_y, minimal_point, average_point, difficulty, " +
                "author_name, author_height, author_weight, author_passport, " +
                "location_x, location_y, location_z, location_name, created_by) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id, creation_date";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            ps.setString(idx++, lw.getName());
            ps.setInt(idx++, lw.getCoordinates().getX());
            ps.setInt(idx++, lw.getCoordinates().getY());
            ps.setDouble(idx++, lw.getMinimalPoint());
            ps.setDouble(idx++, lw.getAveragePoint());
            ps.setString(idx++, lw.getDifficulty().name());
            ps.setString(idx++, lw.getAuthor().getName());
            ps.setFloat(idx++, lw.getAuthor().getHeight());
            ps.setInt(idx++, lw.getAuthor().getWeight());
            ps.setString(idx++, lw.getAuthor().getPassportID());
            ps.setDouble(idx++, lw.getAuthor().getLocation().getX());
            ps.setLong(idx++, lw.getAuthor().getLocation().getY());
            ps.setLong(idx++, lw.getAuthor().getLocation().getZ());
            ps.setString(idx++, lw.getAuthor().getLocation().getName());
            ps.setInt(idx, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int generatedId = rs.getInt("id");
                    Timestamp ts = rs.getTimestamp("creation_date");
                    // Optionally set fields on lw via reflection or builder
                    return generatedId;
                } else {
                    throw new SQLException("Failed to insert LabWork, no ID returned");
                }
            }
        }
    }

    /**
     * Updates an existing LabWork if owned by user.
     * Returns true if update succeeded.
     */
    public boolean updateLabWork(LabWork lw, int userId) throws SQLException, SecurityException {
        // Ownership check
        String ownerSql = "SELECT created_by FROM labwork WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(ownerSql)) {
            ps.setInt(1, lw.getId());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false; // no such row
                if (rs.getInt("created_by") != userId) {
                    throw new SecurityException("Not owner");
                }
            }
        }
        // Perform update
        String updSql = "UPDATE labwork SET name=?, coord_x=?, coord_y=?, minimal_point=?, " +
                "average_point=?, difficulty=?, author_name=?, author_height=?, author_weight=?, " +
                "author_passport=?, location_x=?, location_y=?, location_z=?, location_name=? WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(updSql)) {
            int idx = 1;
            ps.setString(idx++, lw.getName());
            ps.setInt(idx++, lw.getCoordinates().getX());
            ps.setInt(idx++, lw.getCoordinates().getY());
            ps.setDouble(idx++, lw.getMinimalPoint());
            ps.setDouble(idx++, lw.getAveragePoint());
            ps.setString(idx++, lw.getDifficulty().name());
            ps.setString(idx++, lw.getAuthor().getName());
            ps.setFloat(idx++, lw.getAuthor().getHeight());
            ps.setInt(idx++, lw.getAuthor().getWeight());
            ps.setString(idx++, lw.getAuthor().getPassportID());
            ps.setDouble(idx++, lw.getAuthor().getLocation().getX());
            ps.setLong(idx++, lw.getAuthor().getLocation().getY());
            ps.setLong(idx++, lw.getAuthor().getLocation().getZ());
            ps.setString(idx++, lw.getAuthor().getLocation().getName());
            ps.setInt(idx, lw.getId());
            return ps.executeUpdate() == 1;
        }
    }

    /**
     * Deletes a LabWork by ID if owned by user.
     */
    public boolean deleteLabWorkById(int id, int userId) throws SQLException {
        String sql = "DELETE FROM labwork WHERE id = ? AND created_by = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, userId);
            return ps.executeUpdate() == 1;
        }
    }

    /**
     * Retrieves all LabWork entries from the database.
     */
    public List<LabWork> selectAllLabWorks() throws SQLException {
        String sql = "SELECT id, name, coord_x, coord_y, creation_date, minimal_point, average_point, difficulty, " +
                "author_name, author_height, author_weight, author_passport, location_x, location_y, location_z, location_name, created_by " +
                "FROM labwork";
        List<LabWork> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                Coordinates coords = new Coordinates(
                        rs.getInt("coord_x"),
                        rs.getInt("coord_y")
                );
                LocalDate creationDate = rs.getTimestamp("creation_date").toLocalDateTime().toLocalDate();
                double minimal = rs.getDouble("minimal_point");
                double average = rs.getDouble("average_point");
                Difficulty diff = Difficulty.valueOf(rs.getString("difficulty"));
                Person author = new Person(
                        rs.getString("author_name"),
                        rs.getFloat("author_height"),
                        rs.getInt("author_weight"),
                        rs.getString("author_passport"),
                        new Location(
                                rs.getDouble("location_x"),
                                rs.getLong("location_y"),
                                rs.getLong("location_z"),
                                rs.getString("location_name")
                        )
                );
                String ownerLogin = getLoginByUserId(rs.getInt("created_by")); // helper to map user_id → login

                LabWork lw = new LabWork(
                        id,
                        name,
                        coords,
                        creationDate,
                        minimal,
                        average,
                        diff,
                        author,
                        ownerLogin
                );
                list.add(lw);
            }
        }
        return list;
    }

    // Helper in UserDao (or LabWorkDao) to get login by user id:
    private String getLoginByUserId(int userId) throws SQLException {
        String sql = "SELECT login FROM users WHERE user_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("login");
                }
            }
        }
        return ""; // or throw
    }
}
