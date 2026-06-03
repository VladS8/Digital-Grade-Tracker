package catalog;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public final class SubjectRepository {
    private static final SubjectRepository INSTANCE = new SubjectRepository();
    private final GenericWriteService writeService = GenericWriteService.getInstance();
    private final GenericReadService readService = GenericReadService.getInstance();

    private SubjectRepository() {
    }

    public static SubjectRepository getInstance() {
        return INSTANCE;
    }

    public void insert(Subject subject) throws CatalogException {
        try {
            if (exists(subject.getSubjectCode())) {
                throw new CatalogException("Subject with code " + subject.getSubjectCode() + " already exists!");
            }

            writeService.executeUpdate(
                    "INSERT INTO subjects(subject_code, subject_name, credits, assigned_teacher_id) VALUES(?, ?, ?, ?)",
                    statement -> {
                        statement.setString(1, subject.getSubjectCode());
                        statement.setString(2, subject.getSubjectName());
                        statement.setInt(3, subject.getCredits());
                        statement.setString(4, subject.getAssignedTeacher() == null ? null : subject.getAssignedTeacher().getTeacherId());
                    }
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to add subject", e);
        }
    }

    public void update(Subject subject) throws CatalogException {
        try {
            if (!exists(subject.getSubjectCode())) {
                throw new CatalogException("Subject with code " + subject.getSubjectCode() + " does not exist!");
            }

            writeService.executeUpdate(
                    "UPDATE subjects SET subject_name = ?, credits = ?, assigned_teacher_id = ? WHERE subject_code = ?",
                    statement -> {
                        statement.setString(1, subject.getSubjectName());
                        statement.setInt(2, subject.getCredits());
                        statement.setString(3, subject.getAssignedTeacher() == null ? null : subject.getAssignedTeacher().getTeacherId());
                        statement.setString(4, subject.getSubjectCode());
                    }
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to update subject", e);
        }
    }

    public void assignTeacher(String subjectCode, String teacherId) throws CatalogException {
        try {
            if (!exists(subjectCode)) {
                throw new CatalogException("Subject with code " + subjectCode + " does not exist!");
            }

            writeService.executeUpdate(
                    "UPDATE subjects SET assigned_teacher_id = ? WHERE subject_code = ?",
                    statement -> {
                        statement.setString(1, teacherId);
                        statement.setString(2, subjectCode);
                    }
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to assign teacher to subject", e);
        }
    }

    public void delete(String subjectCode) throws CatalogException {
        try {
            if (!exists(subjectCode)) {
                throw new CatalogException("Subject with code " + subjectCode + " does not exist!");
            }

            writeService.executeUpdate(
                    "DELETE FROM subjects WHERE subject_code = ?",
                    statement -> statement.setString(1, subjectCode)
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to delete subject", e);
        }
    }

    public Subject findByCode(String subjectCode, Map<String, Teacher> teacherLookup) throws CatalogException {
        try {
            return readService.querySingle(
                    "SELECT subject_code, subject_name, credits, assigned_teacher_id FROM subjects WHERE subject_code = ?",
                    statement -> statement.setString(1, subjectCode),
                    resultSet -> mapSubject(resultSet, teacherLookup)
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to read subject", e);
        }
    }

    public List<Subject> findAll(Map<String, Teacher> teacherLookup) throws CatalogException {
        try {
            return readService.queryList(
                    "SELECT subject_code, subject_name, credits, assigned_teacher_id FROM subjects ORDER BY subject_code",
                    null,
                    resultSet -> mapSubject(resultSet, teacherLookup)
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to read subjects", e);
        }
    }

    public boolean exists(String subjectCode) throws CatalogException {
        try {
            return readService.exists(
                    "SELECT 1 FROM subjects WHERE subject_code = ? LIMIT 1",
                    statement -> statement.setString(1, subjectCode)
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to check if subject exists", e);
        }
    }

    public int count() throws CatalogException {
        try {
            return readService.queryInt("SELECT COUNT(*) FROM subjects", null);
        } catch (SQLException e) {
            throw new PersistenceException("Failed to count subjects", e);
        }
    }

    private Subject mapSubject(ResultSet resultSet, Map<String, Teacher> teacherLookup) throws SQLException {
        Subject subject = new Subject(
                resultSet.getString("subject_code"),
                resultSet.getString("subject_name"),
                resultSet.getInt("credits")
        );

        String teacherId = resultSet.getString("assigned_teacher_id");
        if (teacherId != null && teacherLookup != null) {
            subject.setAssignedTeacher(teacherLookup.get(teacherId));
        }

        return subject;
    }
}
