package server.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;

/**
 * Utility to build a DataSource for PostgreSQL using HikariCP.
 */
public class DbUtil {
    public static DataSource buildDataSource(String host, int port, String database, String user, String password) {
        HikariConfig config = new HikariConfig();
        String jdbcUrl = String.format("jdbc:postgresql://%s:%d/%s", host, port, database);
        config.setJdbcUrl(jdbcUrl);
        config.setUsername(user);
        config.setPassword(password);
        config.setMaximumPoolSize(10);
        config.setPoolName("Lab7HikariPool");
        return new HikariDataSource(config);
    }
}
