package catalog;

import java.util.Objects;

public class Subject implements Comparable<Subject> {
    private String subjectCode;
    private String subjectName;
    private int credits;
    private Teacher assignedTeacher;

    public Subject(String subjectCode, String subjectName, int credits) {
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.credits = credits;
        this.assignedTeacher = null;
    }

    public String getSubjectCode() { return subjectCode; }
    public void setSubjectCode(String subjectCode) { this.subjectCode = subjectCode; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }

    public Teacher getAssignedTeacher() { return assignedTeacher; }
    public void setAssignedTeacher(Teacher assignedTeacher) { this.assignedTeacher = assignedTeacher; }

    @Override
    public int compareTo(Subject other) {
        return this.subjectName.compareToIgnoreCase(other.subjectName);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Subject subject = (Subject) obj;
        return Objects.equals(subjectCode, subject.subjectCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(subjectCode);
    }

    @Override
    public String toString() {
        String teacherInfo = assignedTeacher == null ? "N/A" : assignedTeacher.getFullName();
        return String.format("Subject: %s | Code: %s | Credits: %d | Teacher: %s",
                subjectName, subjectCode, credits, teacherInfo);
    }
}
