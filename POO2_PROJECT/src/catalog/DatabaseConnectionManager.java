package catalog;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseConnectionManager {
    private static final DatabaseConnectionManager INSTANCE = new DatabaseConnectionManager();

    private DatabaseConnectionManager() {
        try {
            DatabaseConfig.ensureStorageDirectories();
            Class.forName("org.sqlite.JDBC");
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("SQLite JDBC driver could not be initialized.", e);
        }
    }

    public static DatabaseConnectionManager getInstance() {
        return INSTANCE;
    }

    public Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(DatabaseConfig.getJdbcUrl());
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            try {
                connection.close();
            } catch (SQLException ignored) {
                // Ignore close failure and rethrow original error.
            }
            throw e;
        }
        return connection;
    }
}
