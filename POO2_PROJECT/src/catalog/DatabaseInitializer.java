package catalog;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInitializer {
    private static boolean initialized = false;

    private DatabaseInitializer() {
    }

    public static synchronized void initialize() throws PersistenceException {
        if (initialized) {
            return;
        }

        try (Connection connection = DatabaseConnectionManager.getInstance().getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS students (" +
                            "student_id TEXT PRIMARY KEY, " +
                            "last_name TEXT NOT NULL, " +
                            "first_name TEXT NOT NULL, " +
                            "age INTEGER NOT NULL CHECK(age BETWEEN 5 AND 100)" +
                            ")"
            );

            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS teachers (" +
                            "teacher_id TEXT PRIMARY KEY, " +
                            "last_name TEXT NOT NULL, " +
                            "first_name TEXT NOT NULL, " +
                            "age INTEGER NOT NULL CHECK(age BETWEEN 5 AND 100), " +
                            "specialization TEXT NOT NULL, " +
                            "role TEXT NOT NULL CHECK(role IN ('TEACHER', 'DIRIGINTE')), " +
                            "class_name TEXT" +
                            ")"
            );

            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS subjects (" +
                            "subject_code TEXT PRIMARY KEY, " +
                            "subject_name TEXT NOT NULL, " +
                            "credits INTEGER NOT NULL CHECK(credits BETWEEN 1 AND 30), " +
                            "assigned_teacher_id TEXT, " +
                            "FOREIGN KEY(assigned_teacher_id) REFERENCES teachers(teacher_id) ON DELETE SET NULL" +
                            ")"
            );

            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS enrollments (" +
                            "student_id TEXT NOT NULL, " +
                            "subject_code TEXT NOT NULL, " +
                            "PRIMARY KEY(student_id, subject_code), " +
                            "FOREIGN KEY(student_id) REFERENCES students(student_id) ON DELETE CASCADE, " +
                            "FOREIGN KEY(subject_code) REFERENCES subjects(subject_code) ON DELETE CASCADE" +
                            ")"
            );

            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS grades (" +
                            "grade_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "student_id TEXT NOT NULL, " +
                            "subject_code TEXT NOT NULL, " +
                            "grade_value REAL NOT NULL CHECK(grade_value BETWEEN 1 AND 10), " +
                            "FOREIGN KEY(student_id, subject_code) REFERENCES enrollments(student_id, subject_code) ON DELETE CASCADE" +
                            ")"
            );

            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS diriginte_students (" +
                            "teacher_id TEXT NOT NULL, " +
                            "student_id TEXT NOT NULL, " +
                            "PRIMARY KEY(teacher_id, student_id), " +
                            "FOREIGN KEY(teacher_id) REFERENCES teachers(teacher_id) ON DELETE CASCADE, " +
                            "FOREIGN KEY(student_id) REFERENCES students(student_id) ON DELETE CASCADE" +
                            ")"
            );

            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_grades_student_subject ON grades(student_id, subject_code, grade_id)");
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_diriginte_students_teacher ON diriginte_students(teacher_id, student_id)");

            initialized = true;
        } catch (SQLException e) {
            throw new PersistenceException("Failed to initialize database schema", e);
        }
    }
}
