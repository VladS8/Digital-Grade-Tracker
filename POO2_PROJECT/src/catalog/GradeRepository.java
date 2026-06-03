package catalog;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class GradeRepository {
    private static final GradeRepository INSTANCE = new GradeRepository();
    private final GenericWriteService writeService = GenericWriteService.getInstance();
    private final GenericReadService readService = GenericReadService.getInstance();

    private GradeRepository() {
    }

    public static GradeRepository getInstance() {
        return INSTANCE;
    }

    public void insert(String studentId, String subjectCode, double grade) throws CatalogException {
        try {
            writeService.executeUpdate(
                    "INSERT INTO grades(student_id, subject_code, grade_value) VALUES(?, ?, ?)",
                    statement -> {
                        statement.setString(1, studentId);
                        statement.setString(2, subjectCode);
                        statement.setDouble(3, grade);
                    }
            );
        } catch (SQLException e) {
            throw new PersistenceException("Failed to add grade", e);
        }
    }

    public double deleteByIndex(String studentId, String subjectCode, int gradeIndex) throws CatalogException {
        try {
            List<GradeRow> rows = readService.queryList(
                    "SELECT grade_id, grade_value FROM grades WHERE student_id = ? AND subject_code = ? ORDER BY grade_id",
                    statement -> {
                        statement.setString(1, studentId);
                        statement.setString(2, subjectCode);
                    },
                    this::mapGradeRow
            );

            if (gradeIndex < 0 || gradeIndex >= rows.size()) {
                throw new CatalogException("Invalid grade index! Available indices: 0 - " + (rows.size() - 1));
            }

            GradeRow selectedRow = rows.get(gradeIndex);
            writeService.executeUpdate(
                    "DELETE FROM grades WHERE grade_id = ?",
                    statement -> statement.setLong(1, selectedRow.gradeId)
            );
            return selectedRow.gradeValue;
        } catch (SQLException e) {
            throw new PersistenceException("Failed to delete grade", e);
        }
    }

    public Map<String, List<Double>> findGradesByStudent(String studentId) throws CatalogException {
        try {
            List<GradeRow> rows = readService.queryList(
                    "SELECT subject_code, grade_value FROM grades WHERE student_id = ? ORDER BY subject_code, grade_id",
                    statement -> statement.setString(1, studentId),
                    this::mapSubjectGradeRow
            );

            Map<String, List<Double>> gradesBySubject = new LinkedHashMap<>();
            for (GradeRow row : rows) {
                gradesBySubject.computeIfAbsent(row.subjectCode, key -> new ArrayList<>()).add(row.gradeValue);
            }

            return gradesBySubject;
        } catch (SQLException e) {
            throw new PersistenceException("Failed to load student grades", e);
        }
    }

    private GradeRow mapGradeRow(ResultSet resultSet) throws SQLException {
        return new GradeRow(resultSet.getLong("grade_id"), null, resultSet.getDouble("grade_value"));
    }

    private GradeRow mapSubjectGradeRow(ResultSet resultSet) throws SQLException {
        return new GradeRow(-1L, resultSet.getString("subject_code"), resultSet.getDouble("grade_value"));
    }

    private static final class GradeRow {
        private final long gradeId;
        private final String subjectCode;
        private final double gradeValue;

        private GradeRow(long gradeId, String subjectCode, double gradeValue) {
            this.gradeId = gradeId;
            this.subjectCode = subjectCode;
            this.gradeValue = gradeValue;
        }
    }
}
