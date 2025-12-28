package ru.teamscore.shared;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import io.github.cdimascio.dotenv.Dotenv;

import java.sql.Connection;
import java.sql.SQLException;

public class ConnectionManager {
    private static final Dotenv dotenv = Dotenv.load();
    private static final HikariDataSource ds;

    static {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(dotenv.get("DB_URL"));
        config.setUsername(dotenv.get("DB_USER"));
        config.setPassword(dotenv.get("DB_PASSWORD"));
        ds = new HikariDataSource(config);
    }

    private ConnectionManager() {
    }

    public static Connection getConnection() throws SQLException {
        return ds.getConnection();
    }
}
