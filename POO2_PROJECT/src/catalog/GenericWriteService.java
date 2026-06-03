package catalog;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class GenericWriteService {
    private static final GenericWriteService INSTANCE = new GenericWriteService();

    private GenericWriteService() {
    }

    public static GenericWriteService getInstance() {
        return INSTANCE;
    }

    public int executeUpdate(String sql, SqlConsumer<PreparedStatement> binder) throws SQLException {
        try (Connection connection = DatabaseConnectionManager.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (binder != null) {
                binder.accept(statement);
            }
            return statement.executeUpdate();
        }
    }

    public long executeInsert(String sql, SqlConsumer<PreparedStatement> binder) throws SQLException {
        try (Connection connection = DatabaseConnectionManager.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (binder != null) {
                binder.accept(statement);
            }
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            return -1L;
        }
    }

    public void executeTransaction(SqlConsumer<Connection> action) throws SQLException {
        try (Connection connection = DatabaseConnectionManager.getInstance().getConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                if (action != null) {
                    action.accept(connection);
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } catch (RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        }
    }
}
