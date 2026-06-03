package catalog;

public class PersistenceException extends CatalogException {
    public PersistenceException(String message) {
        super(message);
    }

    public PersistenceException(String message, Throwable cause) {
        super(message + (cause == null ? "" : ": " + cause.getMessage()));
        initCause(cause);
    }
}
