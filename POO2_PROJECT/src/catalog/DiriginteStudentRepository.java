package catalog;

import java.sql.SQLException;
import java.util.List;

public final class DiriginteStudentRepository {
    private static final DiriginteStudentRepository INSTANCE = new DiriginteStudentRepository();
    private final GenericWriteService writeService = GenericWriteService.getInstance();
    private final GenericReadService readService = GenericReadService.getInstance();

    private DiriginteStudentRepository() {
    }

    public static DiriginteStudentRepository getInstance() {
        return INSTANCE;
    }

    public void insert(String teacherId, String studentId) throws CatalogException {
        try {
            if (exists(teacherId, studentId)) {
                throw new CatalogException("Student is already assigned to this diriginte!");
            }

            writeService.executeUpdate(
                    "INSERT INTO diriginte_students(teacher_id, student_id) VALUES(?, ?)",
                    statement -> {
                        statement.setString(1, teacherId);
                        statement.setString(2, studentId);
                    }
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to assign student to diriginte", e);
        }
    }

    public void delete(String teacherId, String studentId) throws CatalogException {
        try {
            writeService.executeUpdate(
                    "DELETE FROM diriginte_students WHERE teacher_id = ? AND student_id = ?",
                    statement -> {
                        statement.setString(1, teacherId);
                        statement.setString(2, studentId);
                    }
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to remove student from diriginte", e);
        }
    }

    public List<String> findStudentIdsByTeacherId(String teacherId) throws CatalogException {
        try {
            return readService.queryList(
                    "SELECT student_id FROM diriginte_students WHERE teacher_id = ? ORDER BY student_id",
                    statement -> statement.setString(1, teacherId),
                    resultSet -> resultSet.getString("student_id")
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to load diriginte students", e);
        }
    }

    public boolean exists(String teacherId, String studentId) throws CatalogException {
        try {
            return readService.exists(
                    "SELECT 1 FROM diriginte_students WHERE teacher_id = ? AND student_id = ? LIMIT 1",
                    statement -> {
                        statement.setString(1, teacherId);
                        statement.setString(2, studentId);
                    }
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to check diriginte assignment", e);
        }
    }
}
