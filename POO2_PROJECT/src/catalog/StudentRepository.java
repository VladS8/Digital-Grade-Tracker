package catalog;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public final class StudentRepository {
    private static final StudentRepository INSTANCE = new StudentRepository();
    private final GenericWriteService writeService = GenericWriteService.getInstance();
    private final GenericReadService readService = GenericReadService.getInstance();

    private StudentRepository() {
    }

    public static StudentRepository getInstance() {
        return INSTANCE;
    }

    public void insert(Student student) throws CatalogException {
        try {
            if (exists(student.getStudentId())) {
                throw new CatalogException("Student with ID " + student.getStudentId() + " already exists!");
            }

            writeService.executeUpdate(
                    "INSERT INTO students(student_id, last_name, first_name, age) VALUES(?, ?, ?, ?)",
                    statement -> bindStudent(statement, student)
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to add student", e);
        }
    }

    public void update(Student student) throws CatalogException {
        try {
            if (!exists(student.getStudentId())) {
                throw new CatalogException("Student with ID " + student.getStudentId() + " does not exist!");
            }

            writeService.executeUpdate(
                    "UPDATE students SET last_name = ?, first_name = ?, age = ? WHERE student_id = ?",
                    statement -> {
                        statement.setString(1, student.getLastName());
                        statement.setString(2, student.getFirstName());
                        statement.setInt(3, student.getAge());
                        statement.setString(4, student.getStudentId());
                    }
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to update student", e);
        }
    }

    public Student findById(String studentId) throws CatalogException {
        try {
            return readService.querySingle(
                    "SELECT student_id, last_name, first_name, age FROM students WHERE student_id = ?",
                    statement -> statement.setString(1, studentId),
                    this::mapStudent
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to read student", e);
        }
    }

    public List<Student> findAll() throws CatalogException {
        try {
            return readService.queryList(
                    "SELECT student_id, last_name, first_name, age FROM students ORDER BY student_id",
                    null,
                    this::mapStudent
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to read students", e);
        }
    }

    public boolean exists(String studentId) throws CatalogException {
        try {
            return readService.exists(
                    "SELECT 1 FROM students WHERE student_id = ? LIMIT 1",
                    statement -> statement.setString(1, studentId)
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to check if student exists", e);
        }
    }

    public int count() throws CatalogException {
        try {
            return readService.queryInt("SELECT COUNT(*) FROM students", null);
        } catch (SQLException e) {
            throw new PersistenceException("Failed to count students", e);
        }
    }

    public void delete(String studentId) throws CatalogException {
        try {
            if (!exists(studentId)) {
                throw new CatalogException("Student with ID " + studentId + " does not exist!");
            }

            writeService.executeUpdate(
                    "DELETE FROM students WHERE student_id = ?",
                    statement -> statement.setString(1, studentId)
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to delete student", e);
        }
    }

    private void bindStudent(PreparedStatement statement, Student student) throws SQLException {
        statement.setString(1, student.getStudentId());
        statement.setString(2, student.getLastName());
        statement.setString(3, student.getFirstName());
        statement.setInt(4, student.getAge());
    }

    private Student mapStudent(ResultSet resultSet) throws SQLException {
        return new Student(
                resultSet.getString("last_name"),
                resultSet.getString("first_name"),
                resultSet.getInt("age"),
                resultSet.getString("student_id")
        );
    }
}
