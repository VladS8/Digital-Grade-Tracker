package catalog;

import java.util.Objects;

public class Teacher extends Person {
    private String teacherId;
    private String specialization;

    public Teacher(String lastName, String firstName, int age, String teacherId, String specialization) {
        super(lastName, firstName, age);
        this.teacherId = teacherId;
        this.specialization = specialization;
    }

    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    @Override
    public String toString() {
        return String.format("Teacher: %s | ID: %s | Specialization: %s",
                getFullName(), teacherId, specialization);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Teacher)) {
            return false;
        }
        Teacher other = (Teacher) obj;
        return Objects.equals(teacherId, other.teacherId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(teacherId);
    }
}
