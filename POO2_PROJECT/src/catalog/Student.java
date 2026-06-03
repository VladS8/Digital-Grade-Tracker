package catalog;

import java.util.*;
import java.util.Objects;

public class Student extends Person implements Comparable<Student> {
    private String studentId; ///uuid
    private Map<Subject, List<Double>> grades;

    public Student(String lastName, String firstName, int age, String studentId) {
        super(lastName, firstName, age);
        this.studentId = studentId;
        this.grades = new LinkedHashMap<>();
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public Map<Subject, List<Double>> getGrades() { return grades; }

    public void replaceGrades(Map<Subject, List<Double>> newGrades) {
        grades.clear();
        if (newGrades == null) {
            return;
        }

        for (Map.Entry<Subject, List<Double>> entry : newGrades.entrySet()) {
            grades.put(entry.getKey(), new ArrayList<>(entry.getValue()));
        }
    }

    public void addGrade(Subject subject, double grade) {
        if (!grades.containsKey(subject)) {
            grades.put(subject, new ArrayList<>());
        }
        grades.get(subject).add(grade);
    }

    public boolean removeGrade(Subject subject, int gradeIndex) {
        if (!grades.containsKey(subject)) {
            return false;
        }
        List<Double> subjectGrades = grades.get(subject);
        if (gradeIndex < 0 || gradeIndex >= subjectGrades.size()) {
            return false;
        }
        subjectGrades.remove(gradeIndex);
        if (subjectGrades.isEmpty()) {
            grades.remove(subject);
        }
        return true;
    }

    public List<Double> getGradesForSubject(Subject subject) {
        return grades.getOrDefault(subject, new ArrayList<>());
    }

    public double calculateOverallAverage() {
        if (grades.isEmpty()) return 0;

        double total = 0;
        int gradeCount = 0;

        for (List<Double> subjectGrades : grades.values()) {
            for (double grade : subjectGrades) {
                total += grade;
                gradeCount++;
            }
        }

        return gradeCount == 0 ? 0 : total / gradeCount;
    }

    @Override
    public int compareTo(Student other) {
        return Double.compare(other.calculateOverallAverage(), this.calculateOverallAverage());
    }

    @Override
    public String toString() {
        return String.format("Student: %s | ID: %s | Average: %.2f",
                getFullName(), studentId, calculateOverallAverage());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Student)) {
            return false;
        }
        Student other = (Student) obj;
        return Objects.equals(studentId, other.studentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId);
    }
}
