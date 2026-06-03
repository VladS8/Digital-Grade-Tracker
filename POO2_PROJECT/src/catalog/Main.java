package catalog;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static final CatalogService catalog = new CatalogService();
    private static final AuditService auditService = AuditService.getInstance();
    private static final Scanner scanner = new Scanner(System.in);

    @FunctionalInterface
    private interface MenuAction {
        void run() throws CatalogException;
    }

    public static void main(String[] args) {
        initializeDefaultData();

        while (true) {
            displayMainMenu();

            try {
                int choice = getIntInput("Enter your choice: ");
                switch (choice) {
                    case 1:
                        runAuditedAction("add_student", Main::addStudentMenu);
                        break;
                    case 2:
                        runAuditedAction("add_teacher", Main::addTeacherMenu);
                        break;
                    case 3:
                        runAuditedAction("add_subject", Main::addSubjectMenu);
                        break;
                    case 4:
                        runAuditedAction("enroll_student_to_subject", Main::enrollStudentMenu);
                        break;
                    case 5:
                        runAuditedAction("assign_teacher_to_subject", Main::assignTeacherMenu);
                        break;
                    case 6:
                        runAuditedAction("add_grade", Main::addGradeMenu);
                        break;
                    case 7:
                        runAuditedAction("delete_grade", Main::deleteGradeMenu);
                        break;
                    case 8:
                        runAuditedAction("display_all_students", Main::displayAllStudents);
                        break;
                    case 9:
                        runAuditedAction("display_all_teachers", Main::displayAllTeachers);
                        break;
                    case 10:
                        runAuditedAction("display_all_diriginti", Main::displayAllDiriginti);
                        break;
                    case 11:
                        runAuditedAction("display_all_subjects", Main::displayAllSubjects);
                        break;
                    case 12:
                        runAuditedAction("search_student_by_last_name", Main::searchStudentMenu);
                        break;
                    case 13:
                        runAuditedAction("display_student_grades", Main::displayStudentGradesMenu);
                        break;
                    case 14:
                        runAuditedAction("display_students_sorted_by_average", Main::displayStudentsSortedByAverage);
                        break;
                    case 15:
                        runAuditedAction("delete_student", Main::deleteStudentMenu);
                        break;
                    case 16:
                        runAuditedAction("display_grade_report", Main::displayGradeReport);
                        break;
                    case 17:
                        runAuditedAction("calculate_student_average", Main::calculateAverageMenu);
                        break;
                    case 18:
                        runAuditedAction("add_diriginte", Main::addDiriginteMenu);
                        break;
                    case 19:
                        runAuditedAction("update_student", Main::updateStudentMenu);
                        break;
                    case 20:
                        runAuditedAction("update_teacher", Main::updateTeacherMenu);
                        break;
                    case 21:
                        runAuditedAction("update_subject", Main::updateSubjectMenu);
                        break;
                    case 22:
                        runAuditedAction("update_diriginte", Main::updateDiriginteMenu);
                        break;
                    case 23:
                        runAuditedAction("delete_teacher", Main::deleteTeacherMenu);
                        break;
                    case 24:
                        runAuditedAction("delete_subject", Main::deleteSubjectMenu);
                        break;
                    case 25:
                        runAuditedAction("delete_diriginte", Main::deleteDiriginteMenu);
                        break;
                    case 0:
                        System.out.println("Goodbye!");
                        scanner.close();
                        return;
                    default:
                        System.out.println("Invalid choice! Please try again.");
                }
            } catch (CatalogException e) {
                System.out.println("ERROR: " + e.getMessage());
            } catch (java.util.NoSuchElementException e) {
                System.out.println("No more input. Exiting.");
                scanner.close();
                return;
            }

            waitForEnter();
        }
    }

    private static void displayMainMenu() {
        System.out.println("         SCHOOL CATALOG SYSTEM");
        System.out.println("1. Add Student");
        System.out.println("2. Add Teacher");
        System.out.println("3. Add Subject");
        System.out.println("4. Enroll Student to Subject");
        System.out.println("5. Assign Teacher to Subject");
        System.out.println("6. Add Grade");
        System.out.println("7. Delete Grade");
        System.out.println("8. Display All Students");
        System.out.println("9. Display All Teachers");
        System.out.println("10. Display All Diriginti");
        System.out.println("11. Display All Subjects");
        System.out.println("12. Search Student by Last Name");
        System.out.println("13. Display Student Grades");
        System.out.println("14. Display Students Sorted by Average");
        System.out.println("15. Delete Student");
        System.out.println("16. Display Grade Report");
        System.out.println("17. Calculate Student Average");
        System.out.println("18. Add Diriginte");
        System.out.println("19. Update Student");
        System.out.println("20. Update Teacher");
        System.out.println("21. Update Subject");
        System.out.println("22. Update Diriginte");
        System.out.println("23. Delete Teacher");
        System.out.println("24. Delete Subject");
        System.out.println("25. Delete Diriginte");
        System.out.println("0. Exit");
    }

    private static void addStudentMenu() throws CatalogException {
        System.out.println("\n--- ADD NEW STUDENT ---");
        String lastName = getValidatedPersonNameInput("Last Name: ", "Last Name");
        String firstName = getValidatedPersonNameInput("First Name: ", "First Name");
        int age = getIntInputInRange("Age (5-100): ", 5, 100);
        String studentId = getValidatedIdInput("Student ID: ", "Student ID");

        Student student = new Student(lastName, firstName, age, studentId);
        catalog.addStudent(student);
    }

    private static void updateStudentMenu() throws CatalogException {
        System.out.println("\n--- UPDATE STUDENT ---");
        String studentId = getValidatedIdInput("Student ID: ", "Student ID");
        String lastName = getValidatedPersonNameInput("New Last Name: ", "Last Name");
        String firstName = getValidatedPersonNameInput("New First Name: ", "First Name");
        int age = getIntInputInRange("New Age (5-100): ", 5, 100);

        catalog.updateStudent(studentId, lastName, firstName, age);
    }

    private static void addTeacherMenu() throws CatalogException {
        System.out.println("\n--- ADD NEW TEACHER ---");
        String lastName = getValidatedPersonNameInput("Last Name: ", "Last Name");
        String firstName = getValidatedPersonNameInput("First Name: ", "First Name");
        int age = getIntInputInRange("Age (5-100): ", 5, 100);
        String teacherId = getValidatedIdInput("Teacher ID: ", "Teacher ID");
        String specialization = getValidatedFreeTextInput("Specialization: ", "Specialization");

        Teacher teacher = new Teacher(lastName, firstName, age, teacherId, specialization);
        catalog.addTeacher(teacher);
    }

    private static void updateTeacherMenu() throws CatalogException {
        System.out.println("\n--- UPDATE TEACHER ---");
        String teacherId = getValidatedIdInput("Teacher ID: ", "Teacher ID");
        String lastName = getValidatedPersonNameInput("New Last Name: ", "Last Name");
        String firstName = getValidatedPersonNameInput("New First Name: ", "First Name");
        int age = getIntInputInRange("New Age (5-100): ", 5, 100);
        String specialization = getValidatedFreeTextInput("New Specialization: ", "Specialization");

        catalog.updateTeacher(teacherId, lastName, firstName, age, specialization);
    }

    private static void addDiriginteMenu() throws CatalogException {
        System.out.println("\n--- ADD NEW DIRIGINTE ---");
        String lastName = getValidatedPersonNameInput("Last Name: ", "Last Name");
        String firstName = getValidatedPersonNameInput("First Name: ", "First Name");
        int age = getIntInputInRange("Age (5-100): ", 5, 100);
        String teacherId = getValidatedIdInput("Teacher ID: ", "Teacher ID");
        String specialization = getValidatedFreeTextInput("Specialization: ", "Specialization");
        String className = getValidatedFreeTextInput("Class Name: ", "Class Name");

        Diriginte diriginte = new Diriginte(lastName, firstName, age, teacherId, specialization, className);
        catalog.addDiriginte(diriginte);
    }

    private static void updateDiriginteMenu() throws CatalogException {
        System.out.println("\n--- UPDATE DIRIGINTE ---");
        String teacherId = getValidatedIdInput("Teacher ID: ", "Teacher ID");
        String lastName = getValidatedPersonNameInput("New Last Name: ", "Last Name");
        String firstName = getValidatedPersonNameInput("New First Name: ", "First Name");
        int age = getIntInputInRange("New Age (5-100): ", 5, 100);
        String specialization = getValidatedFreeTextInput("New Specialization: ", "Specialization");
        String className = getValidatedFreeTextInput("New Class Name: ", "Class Name");

        catalog.updateDiriginte(teacherId, lastName, firstName, age, specialization, className);
    }

    private static void addSubjectMenu() throws CatalogException {
        System.out.println("\n--- ADD NEW SUBJECT ---");
        String subjectCode = getValidatedIdInput("Subject Code: ", "Subject Code");
        String subjectName = getValidatedFreeTextInput("Subject Name: ", "Subject Name");
        int credits = getIntInputInRange("Credits (1-30): ", 1, 30);

        Subject subject = new Subject(subjectCode, subjectName, credits);
        catalog.addSubject(subject);
    }

    private static void updateSubjectMenu() throws CatalogException {
        System.out.println("\n--- UPDATE SUBJECT ---");
        String subjectCode = getValidatedIdInput("Subject Code: ", "Subject Code");
        String subjectName = getValidatedFreeTextInput("New Subject Name: ", "Subject Name");
        int credits = getIntInputInRange("New Credits (1-30): ", 1, 30);

        catalog.updateSubject(subjectCode, subjectName, credits);
    }

    private static void enrollStudentMenu() throws CatalogException {
        System.out.println("\n--- ENROLL STUDENT TO SUBJECT ---");
        String studentId = getValidatedIdInput("Student ID: ", "Student ID");

        if (!catalog.studentExists(studentId)) {
            System.out.println("Student not found!");
            return;
        }

        System.out.println("Available Subjects:");
        List<Subject> subjects = catalog.getAllSubjectsList();
        if (subjects.isEmpty()) {
            System.out.println("No subjects available!");
            return;
        }

        for (Subject subject : subjects) {
            System.out.println("  " + subject.getSubjectCode() + " - " + subject.getSubjectName());
        }

        String subjectCode = getValidatedIdInput("Subject Code: ", "Subject Code");
        catalog.enrollStudentToSubject(studentId, subjectCode);
    }

    private static void assignTeacherMenu() throws CatalogException {
        System.out.println("\n--- ASSIGN TEACHER TO SUBJECT ---");
        String teacherId = getValidatedIdInput("Teacher ID: ", "Teacher ID");
        String subjectCode = getValidatedIdInput("Subject Code: ", "Subject Code");

        catalog.assignTeacherToSubject(teacherId, subjectCode);
    }

    private static void addGradeMenu() throws CatalogException {
        System.out.println("\n--- ADD GRADE ---");
        String studentId = getValidatedIdInput("Student ID: ", "Student ID");

        if (!catalog.studentExists(studentId)) {
            System.out.println("Student not found!");
            return;
        }

        System.out.println("Available Subjects:");
        List<Subject> subjects = catalog.getAllSubjectsList();
        if (subjects.isEmpty()) {
            System.out.println("No subjects available!");
            return;
        }

        for (Subject subject : subjects) {
            System.out.println("  " + subject.getSubjectCode() + " - " + subject.getSubjectName());
        }

        String subjectCode = getValidatedIdInput("Subject Code: ", "Subject Code");
        double grade = getDoubleInputInRange("Grade (1-10): ", 1.0, 10.0);

        catalog.addGrade(studentId, subjectCode, grade);
    }

    private static void deleteGradeMenu() throws CatalogException {
        System.out.println("\n--- DELETE GRADE ---");
        String studentId = getValidatedIdInput("Student ID: ", "Student ID");

        if (!catalog.studentExists(studentId)) {
            System.out.println("Student not found!");
            return;
        }

        catalog.displayDetailedStudentGrades(studentId);

        if (catalog.calculateStudentAverage(studentId) == 0) {
            return;
        }

        String subjectCode = getValidatedIdInput("Subject Code: ", "Subject Code");
        int gradeIndex = getIntInputInRange("Grade Index to delete: ", 0, Integer.MAX_VALUE);

        catalog.deleteGrade(studentId, subjectCode, gradeIndex);
    }

    private static void displayAllStudents() {
        catalog.displayAllStudents();
    }

    private static void displayAllTeachers() {
        catalog.displayAllTeachers();
    }

    private static void displayAllDiriginti() {
        catalog.displayAllDiriginti();
    }

    private static void displayAllSubjects() {
        catalog.displayAllSubjects();
    }

    private static void searchStudentMenu() {
        System.out.println("\n--- SEARCH STUDENT ---");
        String lastName = getValidatedFreeTextInput("Enter last name to search: ", "Last Name");
        List<Student> results = catalog.searchStudentByName(lastName);

        if (results.isEmpty()) {
            System.out.println("No students found with last name containing: " + lastName);
        } else {
            System.out.println("Found " + results.size() + " student(s):");
            for (Student student : results) {
                System.out.println("  " + student);
            }
        }
    }

    private static void displayStudentGradesMenu() throws CatalogException {
        System.out.println("\n--- DISPLAY STUDENT GRADES ---");
        String studentId = getValidatedIdInput("Student ID: ", "Student ID");
        catalog.displayStudentGrades(studentId);
    }

    private static void displayStudentsSortedByAverage() {
        catalog.displayStudentsSortedByAverage();
    }

    private static void deleteStudentMenu() throws CatalogException {
        System.out.println("\n--- DELETE STUDENT ---");
        String studentId = getValidatedIdInput("Student ID: ", "Student ID");
        catalog.deleteStudent(studentId);
    }

    private static void deleteTeacherMenu() throws CatalogException {
        System.out.println("\n--- DELETE TEACHER ---");
        String teacherId = getValidatedIdInput("Teacher ID: ", "Teacher ID");
        catalog.deleteTeacher(teacherId);
    }

    private static void deleteDiriginteMenu() throws CatalogException {
        System.out.println("\n--- DELETE DIRIGINTE ---");
        String teacherId = getValidatedIdInput("Teacher ID: ", "Teacher ID");
        catalog.deleteDiriginte(teacherId);
    }

    private static void deleteSubjectMenu() throws CatalogException {
        System.out.println("\n--- DELETE SUBJECT ---");
        String subjectCode = getValidatedIdInput("Subject Code: ", "Subject Code");
        catalog.deleteSubject(subjectCode);
    }

    private static void displayGradeReport() {
        catalog.displayGradeReport();
    }

    private static void calculateAverageMenu() throws CatalogException {
        System.out.println("\n--- CALCULATE STUDENT AVERAGE ---");
        String studentId = getValidatedIdInput("Student ID: ", "Student ID");
        double average = catalog.calculateStudentAverage(studentId);
        System.out.printf("Student average: %.2f%n", average);
    }

    private static String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static String getValidatedIdInput(String prompt, String fieldName) {
        while (true) {
            try {
                return InputValidator.requireId(getStringInput(prompt), fieldName);
            } catch (ValidationException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    private static String getValidatedPersonNameInput(String prompt, String fieldName) {
        while (true) {
            try {
                return InputValidator.requirePersonName(getStringInput(prompt), fieldName);
            } catch (ValidationException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    private static String getValidatedFreeTextInput(String prompt, String fieldName) {
        while (true) {
            try {
                return InputValidator.requireFreeText(getStringInput(prompt), fieldName);
            } catch (ValidationException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    private static int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                if (!scanner.hasNext()) {
                    throw new java.util.NoSuchElementException("No input available");
                }

                String token = scanner.next();
                if (scanner.hasNextLine()) {
                    scanner.nextLine();
                }

                String sanitized = token.replaceAll("[^0-9+\\-]", "");
                if (sanitized.isEmpty() || "+".equals(sanitized) || "-".equals(sanitized)) {
                    throw new NumberFormatException();
                }

                return Integer.parseInt(sanitized);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid number.");
            }
        }
    }

    private static int getIntInputInRange(String prompt, int min, int max) {
        while (true) {
            int value = getIntInput(prompt);
            if (value < min || value > max) {
                System.out.println("Invalid input! Please enter a value between " + min + " and " + max + ".");
                continue;
            }
            return value;
        }
    }

    private static double getDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                if (!scanner.hasNext()) {
                    throw new java.util.NoSuchElementException("No input available");
                }

                String token = scanner.next();
                if (scanner.hasNextLine()) {
                    scanner.nextLine();
                }

                String sanitized = token.replaceAll("[^0-9+\\-\\.Ee]", "");
                if (sanitized.isEmpty() || "+".equals(sanitized) || "-".equals(sanitized) || ".".equals(sanitized)) {
                    throw new NumberFormatException();
                }

                return Double.parseDouble(sanitized);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid number.");
            }
        }
    }

    private static double getDoubleInputInRange(String prompt, double min, double max) {
        while (true) {
            double value = getDoubleInput(prompt);
            if (value < min || value > max) {
                System.out.println("Invalid input! Please enter a value between " + min + " and " + max + ".");
                continue;
            }
            return value;
        }
    }

    private static void waitForEnter() {
        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }

    private static void runAuditedAction(String actionName, MenuAction action) throws CatalogException {
        action.run();
        try {
            auditService.logAction(actionName);
        } catch (PersistenceException e) {
            System.out.println("AUDIT ERROR: " + e.getMessage());
        }
    }

    private static void initializeDefaultData() {
        if (!catalog.isDatabaseEmpty()) {
            return;
        }

        try {
            Diriginte t1 = new Diriginte("Popescu", "Ion", 45, "T001", "Mathematics", "12A");
            Teacher t2 = new Teacher("Ionescu", "Maria", 38, "T002", "Computer Science");
            Teacher t3 = new Teacher("Vasilescu", "Andrei", 52, "T003", "Physics");

            catalog.addDiriginte(t1);
            catalog.addTeacher(t2);
            catalog.addTeacher(t3);

            Subject math = new Subject("M101", "Mathematics", 6);
            Subject cs = new Subject("CS201", "Computer Science", 5);
            Subject physics = new Subject("P301", "Physics", 4);
            Subject english = new Subject("E401", "English", 3);

            catalog.addSubject(math);
            catalog.addSubject(cs);
            catalog.addSubject(physics);
            catalog.addSubject(english);

            catalog.assignTeacherToSubject("T001", "M101");
            catalog.assignTeacherToSubject("T002", "CS201");
            catalog.assignTeacherToSubject("T003", "P301");

            Student s1 = new Student("Georgescu", "Alex", 20, "S001");
            Student s2 = new Student("Dumitrescu", "Elena", 19, "S002");
            Student s3 = new Student("Constantinescu", "Mihai", 21, "S003");
            Student s4 = new Student("Andreescu", "Ioana", 20, "S004");

            catalog.addStudent(s1);
            catalog.addStudent(s2);
            catalog.addStudent(s3);
            catalog.addStudent(s4);

            catalog.assignStudentToDiriginte("T001", "S001");
            catalog.assignStudentToDiriginte("T001", "S002");
            catalog.assignStudentToDiriginte("T001", "S003");
            catalog.assignStudentToDiriginte("T001", "S004");

            catalog.enrollStudentToSubject("S001", "M101");
            catalog.enrollStudentToSubject("S001", "CS201");
            catalog.enrollStudentToSubject("S002", "M101");
            catalog.enrollStudentToSubject("S002", "P301");
            catalog.enrollStudentToSubject("S003", "CS201");
            catalog.enrollStudentToSubject("S003", "P301");
            catalog.enrollStudentToSubject("S004", "M101");
            catalog.enrollStudentToSubject("S004", "E401");

            catalog.addGrade("S001", "M101", 9.5);
            catalog.addGrade("S001", "CS201", 8.0);
            catalog.addGrade("S002", "M101", 7.5);
            catalog.addGrade("S002", "P301", 9.0);
            catalog.addGrade("S003", "CS201", 6.5);
            catalog.addGrade("S003", "P301", 8.5);
            catalog.addGrade("S004", "M101", 10.0);
            catalog.addGrade("S004", "E401", 9.0);
            catalog.addGrade("S001", "M101", 8.5);
            catalog.addGrade("S004", "M101", 9.5);
        } catch (CatalogException e) {
            System.out.println("Error initializing data: " + e.getMessage());
        }
    }
}
