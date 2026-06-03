package catalog;

import java.sql.SQLException;

public final class EnrollmentRepository {
    private static final EnrollmentRepository INSTANCE = new EnrollmentRepository();
    private final GenericWriteService writeService = GenericWriteService.getInstance();
    private final GenericReadService readService = GenericReadService.getInstance();

    private EnrollmentRepository() {
    }

    public static EnrollmentRepository getInstance() {
        return INSTANCE;
    }

    public void insert(String studentId, String subjectCode) throws CatalogException {
        try {
            if (exists(studentId, subjectCode)) {
                throw new CatalogException("Student is already enrolled in this subject!");
            }

            writeService.executeUpdate(
                    "INSERT INTO enrollments(student_id, subject_code) VALUES(?, ?)",
                    statement -> {
                        statement.setString(1, studentId);
                        statement.setString(2, subjectCode);
                    }
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to add enrollment", e);
        }
    }

    public void delete(String studentId, String subjectCode) throws CatalogException {
        try {
            writeService.executeUpdate(
                    "DELETE FROM enrollments WHERE student_id = ? AND subject_code = ?",
                    statement -> {
                        statement.setString(1, studentId);
                        statement.setString(2, subjectCode);
                    }
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to delete enrollment", e);
        }
    }

    public boolean exists(String studentId, String subjectCode) throws CatalogException {
        try {
            return readService.exists(
                    "SELECT 1 FROM enrollments WHERE student_id = ? AND subject_code = ? LIMIT 1",
                    statement -> {
                        statement.setString(1, studentId);
                        statement.setString(2, subjectCode);
                    }
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to check enrollment", e);
        }
    }
}
