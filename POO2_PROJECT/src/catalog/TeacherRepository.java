package catalog;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public final class TeacherRepository {
    private static final TeacherRepository INSTANCE = new TeacherRepository();
    private final GenericWriteService writeService = GenericWriteService.getInstance();
    private final GenericReadService readService = GenericReadService.getInstance();

    private TeacherRepository() {
    }

    public static TeacherRepository getInstance() {
        return INSTANCE;
    }

    public void insert(Teacher teacher) throws CatalogException {
        try {
            if (exists(teacher.getTeacherId())) {
                throw new CatalogException("Teacher with ID " + teacher.getTeacherId() + " already exists!");
            }

            writeService.executeUpdate(
                    "INSERT INTO teachers(teacher_id, last_name, first_name, age, specialization, role, class_name) VALUES(?, ?, ?, ?, ?, ?, ?)",
                    statement -> {
                        statement.setString(1, teacher.getTeacherId());
                        statement.setString(2, teacher.getLastName());
                        statement.setString(3, teacher.getFirstName());
                        statement.setInt(4, teacher.getAge());
                        statement.setString(5, teacher.getSpecialization());
                        statement.setString(6, teacher instanceof Diriginte ? "DIRIGINTE" : "TEACHER");
                        statement.setString(7, teacher instanceof Diriginte ? ((Diriginte) teacher).getClassName() : null);
                    }
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to add teacher", e);
        }
    }

    public void update(Teacher teacher) throws CatalogException {
        try {
            Teacher existing = findById(teacher.getTeacherId());
            if (existing == null) {
                throw new CatalogException("Teacher with ID " + teacher.getTeacherId() + " does not exist!");
            }

            boolean diriginte = teacher instanceof Diriginte || existing instanceof Diriginte;
            String className = null;
            if (teacher instanceof Diriginte) {
                className = ((Diriginte) teacher).getClassName();
            } else if (existing instanceof Diriginte) {
                className = ((Diriginte) existing).getClassName();
            }

            String finalClassName = className;
            writeService.executeUpdate(
                    "UPDATE teachers SET last_name = ?, first_name = ?, age = ?, specialization = ?, role = ?, class_name = ? WHERE teacher_id = ?",
                    statement -> {
                        statement.setString(1, teacher.getLastName());
                        statement.setString(2, teacher.getFirstName());
                        statement.setInt(3, teacher.getAge());
                        statement.setString(4, teacher.getSpecialization());
                        statement.setString(5, diriginte ? "DIRIGINTE" : "TEACHER");
                        statement.setString(6, finalClassName);
                        statement.setString(7, teacher.getTeacherId());
                    }
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to update teacher", e);
        }
    }

    public Teacher findById(String teacherId) throws CatalogException {
        try {
            return readService.querySingle(
                    "SELECT teacher_id, last_name, first_name, age, specialization, role, class_name FROM teachers WHERE teacher_id = ?",
                    statement -> statement.setString(1, teacherId),
                    this::mapTeacher
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to read teacher", e);
        }
    }

    public List<Teacher> findAll() throws CatalogException {
        try {
            return readService.queryList(
                    "SELECT teacher_id, last_name, first_name, age, specialization, role, class_name FROM teachers ORDER BY teacher_id",
                    null,
                    this::mapTeacher
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to read teachers", e);
        }
    }

    public boolean exists(String teacherId) throws CatalogException {
        try {
            return readService.exists(
                    "SELECT 1 FROM teachers WHERE teacher_id = ? LIMIT 1",
                    statement -> statement.setString(1, teacherId)
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to check if teacher exists", e);
        }
    }

    public int count() throws CatalogException {
        try {
            return readService.queryInt("SELECT COUNT(*) FROM teachers", null);
        } catch (SQLException e) {
            throw new PersistenceException("Failed to count teachers", e);
        }
    }

    public void delete(String teacherId) throws CatalogException {
        try {
            if (!exists(teacherId)) {
                throw new CatalogException("Teacher with ID " + teacherId + " does not exist!");
            }

            writeService.executeUpdate(
                    "DELETE FROM teachers WHERE teacher_id = ?",
                    statement -> statement.setString(1, teacherId)
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to delete teacher", e);
        }
    }

    private Teacher mapTeacher(ResultSet resultSet) throws SQLException {
        String role = resultSet.getString("role");
        if ("DIRIGINTE".equalsIgnoreCase(role)) {
            return new Diriginte(
                    resultSet.getString("last_name"),
                    resultSet.getString("first_name"),
                    resultSet.getInt("age"),
                    resultSet.getString("teacher_id"),
                    resultSet.getString("specialization"),
                    resultSet.getString("class_name")
            );
        }

        return new Teacher(
                resultSet.getString("last_name"),
                resultSet.getString("first_name"),
                resultSet.getInt("age"),
                resultSet.getString("teacher_id"),
                resultSet.getString("specialization")
        );
    }
}
