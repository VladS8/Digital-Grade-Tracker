package catalog;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class DatabaseConfig {
    private static final Path DATA_DIRECTORY = Paths.get(System.getProperty("user.dir"), "data");
    private static final Path DATABASE_FILE = DATA_DIRECTORY.resolve("catalog.db");
    private static final Path AUDIT_FILE = DATA_DIRECTORY.resolve("audit.csv");

    private DatabaseConfig() {
    }

    public static void ensureStorageDirectories() throws IOException {
        Files.createDirectories(DATA_DIRECTORY);
    }

    public static Path getDatabasePath() {
        return DATABASE_FILE;
    }

    public static Path getAuditPath() {
        return AUDIT_FILE;
    }

    public static String getJdbcUrl() {
        return "jdbc:sqlite:" + DATABASE_FILE.toAbsolutePath().toString().replace("\\", "/");
    }
}
