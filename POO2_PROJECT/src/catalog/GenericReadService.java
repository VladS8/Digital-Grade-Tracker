package catalog;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class GenericReadService {
    private static final GenericReadService INSTANCE = new GenericReadService();

    private GenericReadService() {
    }

    public static GenericReadService getInstance() {
        return INSTANCE;
    }

    public <T> List<T> queryList(String sql, SqlConsumer<PreparedStatement> binder, SqlFunction<ResultSet, T> mapper) throws SQLException {
        try (Connection connection = DatabaseConnectionManager.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (binder != null) {
                binder.accept(statement);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                List<T> results = new ArrayList<>();
                while (resultSet.next()) {
                    results.add(mapper.apply(resultSet));
                }
                return results;
            }
        }
    }

    public <T> T querySingle(String sql, SqlConsumer<PreparedStatement> binder, SqlFunction<ResultSet, T> mapper) throws SQLException {
        try (Connection connection = DatabaseConnectionManager.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (binder != null) {
                binder.accept(statement);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapper.apply(resultSet);
                }
                return null;
            }
        }
    }

    public boolean exists(String sql, SqlConsumer<PreparedStatement> binder) throws SQLException {
        try (Connection connection = DatabaseConnectionManager.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (binder != null) {
                binder.accept(statement);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public int queryInt(String sql, SqlConsumer<PreparedStatement> binder) throws SQLException {
        Integer value = querySingle(sql, binder, resultSet -> resultSet.getInt(1));
        return value == null ? 0 : value;
    }
}
