package catalog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Diriginte extends Teacher {
    private String className;
    private List<Student> classStudents;

    public Diriginte(String lastName, String firstName, int age, String teacherId, String specialization, String className) {
        super(lastName, firstName, age, teacherId, specialization);
        this.className = className;
        this.classStudents = new ArrayList<>();
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public List<Student> getClassStudents() {
        return Collections.unmodifiableList(classStudents);
    }

    public List<Student> getStudentsInClass() {
        return getClassStudents();
    }

    public void replaceClassStudents(List<Student> students) {
        classStudents.clear();
        if (students == null) {
            return;
        }

        for (Student student : students) {
            addStudentToClass(student);
        }
    }

    public void clearClassStudents() {
        classStudents.clear();
    }

    public int getClassSize() {
        return classStudents.size();
    }

    public int getStudentCount() {
        return getClassSize();
    }

    public boolean addStudentToClass(Student student) {
        if (student == null || isStudentInClass(student.getStudentId())) {
            return false;
        }

        classStudents.add(student);
        return true;
    }

    public boolean addStudent(Student student) {
        return addStudentToClass(student);
    }

    public boolean removeStudentFromClass(String studentId) {
        if (studentId == null) {
            return false;
        }

        for (int i = 0; i < classStudents.size(); i++) {
            if (studentId.equals(classStudents.get(i).getStudentId())) {
                classStudents.remove(i);
                return true;
            }
        }

        return false;
    }

    public boolean removeStudentFromClass(Student student) {
        if (student == null) {
            return false;
        }

        return removeStudentFromClass(student.getStudentId());
    }

    public boolean removeStudent(Student student) {
        return removeStudentFromClass(student);
    }

    public boolean isStudentInClass(String studentId) {
        if (studentId == null) {
            return false;
        }

        for (Student student : classStudents) {
            if (studentId.equals(student.getStudentId())) {
                return true;
            }
        }

        return false;
    }

    public double calculateClassAverage() {
        if (classStudents.isEmpty()) {
            return 0;
        }

        double total = 0;
        for (Student student : classStudents) {
            total += student.calculateOverallAverage();
        }

        return total / classStudents.size();
    }

    public double getClassAverage() {
        return calculateClassAverage();
    }

    @Override
    public String toString() {
        return String.format(
                "Diriginte: %s | ID: %s | Specialization: %s | Class: %s | Students: %d | Class average: %.2f",
                getFullName(), getTeacherId(), getSpecialization(), className, getClassSize(), calculateClassAverage());
    }
}
