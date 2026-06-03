package catalog;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class AuditService {
    private static final AuditService INSTANCE = new AuditService();
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private AuditService() {
    }

    public static AuditService getInstance() {
        return INSTANCE;
    }

    public synchronized void logAction(String actionName) throws PersistenceException {
        String normalizedAction = actionName == null ? "" : actionName.trim();
        if (normalizedAction.isEmpty()) {
            throw new PersistenceException("Audit action name cannot be empty.");
        }

        String line = normalizedAction + "," + LocalDateTime.now().format(TIMESTAMP_FORMAT) + System.lineSeparator();
        try {
            DatabaseConfig.ensureStorageDirectories();
            Files.writeString(DatabaseConfig.getAuditPath(), line, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new PersistenceException("Failed to write audit log", e);
        }
    }
}
