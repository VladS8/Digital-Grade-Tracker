package catalog;

import java.util.Comparator;

public class StudentNameComparator implements Comparator<Student> {
    @Override
    public int compare(Student s1, Student s2) {
        int lastNameCompare = s1.getLastName().compareTo(s2.getLastName());
        if (lastNameCompare != 0) return lastNameCompare;
        return s1.getFirstName().compareTo(s2.getFirstName());
    }
}