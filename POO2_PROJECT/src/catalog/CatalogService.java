package catalog;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CatalogService {
    private final Map<String, Student> students;
    private final Map<String, Teacher> teachers;
    private final Map<String, Subject> subjects;

    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final SubjectRepository subjectRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final GradeRepository gradeRepository;
    private final DiriginteStudentRepository diriginteStudentRepository;
    private final GenericWriteService writeService;

    public CatalogService() {
        this.students = new LinkedHashMap<>();
        this.teachers = new LinkedHashMap<>();
        this.subjects = new LinkedHashMap<>();
        this.studentRepository = StudentRepository.getInstance();
        this.teacherRepository = TeacherRepository.getInstance();
        this.subjectRepository = SubjectRepository.getInstance();
        this.enrollmentRepository = EnrollmentRepository.getInstance();
        this.gradeRepository = GradeRepository.getInstance();
        this.diriginteStudentRepository = DiriginteStudentRepository.getInstance();
        this.writeService = GenericWriteService.getInstance();

        try {
            DatabaseInitializer.initialize();
            loadFromDatabase();
        } catch (CatalogException e) {
            throw new IllegalStateException("Failed to initialize catalog service", e);
        }
    }

    public void addStudent(Student student) throws CatalogException {
        validateStudent(student);
        studentRepository.insert(student);
        students.put(student.getStudentId(), student);
        System.out.println("Student added: " + student.getFullName());
    }

    public void updateStudent(String studentId, String lastName, String firstName, int age) throws CatalogException {
        Student student = requireStudent(studentId);
        String normalizedLastName = InputValidator.requirePersonName(lastName, "Last Name");
        String normalizedFirstName = InputValidator.requirePersonName(firstName, "First Name");
        int normalizedAge = InputValidator.requireAge(age);

        Student updatedStudent = new Student(normalizedLastName, normalizedFirstName, normalizedAge, studentId);
        studentRepository.update(updatedStudent);

        student.setLastName(normalizedLastName);
        student.setFirstName(normalizedFirstName);
        student.setAge(normalizedAge);
        System.out.println("Student updated: " + student.getFullName());
    }

    public void addTeacher(Teacher teacher) throws CatalogException {
        validateTeacher(teacher);
        teacherRepository.insert(teacher);
        teachers.put(teacher.getTeacherId(), teacher);
        String role = teacher instanceof Diriginte ? "Diriginte" : "Teacher";
        System.out.println(role + " added: " + teacher.getFullName());
    }

    public void updateTeacher(String teacherId, String lastName, String firstName, int age, String specialization) throws CatalogException {
        Teacher teacher = requireTeacher(teacherId);
        String normalizedLastName = InputValidator.requirePersonName(lastName, "Last Name");
        String normalizedFirstName = InputValidator.requirePersonName(firstName, "First Name");
        int normalizedAge = InputValidator.requireAge(age);
        String normalizedSpecialization = InputValidator.requireFreeText(specialization, "Specialization");

        Teacher updatedTeacher = teacher instanceof Diriginte
                ? new Diriginte(
                        normalizedLastName,
                        normalizedFirstName,
                        normalizedAge,
                        teacherId,
                        normalizedSpecialization,
                        ((Diriginte) teacher).getClassName())
                : new Teacher(normalizedLastName, normalizedFirstName, normalizedAge, teacherId, normalizedSpecialization);

        teacherRepository.update(updatedTeacher);

        teacher.setLastName(normalizedLastName);
        teacher.setFirstName(normalizedFirstName);
        teacher.setAge(normalizedAge);
        teacher.setSpecialization(normalizedSpecialization);
        System.out.println("Teacher updated: " + teacher.getFullName());
    }

    public void addDiriginte(Diriginte diriginte) throws CatalogException {
        validateDiriginte(diriginte);
        teacherRepository.insert(diriginte);
        teachers.put(diriginte.getTeacherId(), diriginte);
        System.out.println("Diriginte added: " + diriginte.getFullName());
    }

    public void updateDiriginte(String teacherId, String lastName, String firstName, int age, String specialization, String className) throws CatalogException {
        Diriginte diriginte = requireDiriginte(teacherId);
        String normalizedLastName = InputValidator.requirePersonName(lastName, "Last Name");
        String normalizedFirstName = InputValidator.requirePersonName(firstName, "First Name");
        int normalizedAge = InputValidator.requireAge(age);
        String normalizedSpecialization = InputValidator.requireFreeText(specialization, "Specialization");
        String normalizedClassName = InputValidator.requireFreeText(className, "Class Name");

        Diriginte updatedDiriginte = new Diriginte(
                normalizedLastName,
                normalizedFirstName,
                normalizedAge,
                teacherId,
                normalizedSpecialization,
                normalizedClassName
        );
        updatedDiriginte.replaceClassStudents(new ArrayList<>(diriginte.getClassStudents()));
        teacherRepository.update(updatedDiriginte);

        diriginte.setLastName(normalizedLastName);
        diriginte.setFirstName(normalizedFirstName);
        diriginte.setAge(normalizedAge);
        diriginte.setSpecialization(normalizedSpecialization);
        diriginte.setClassName(normalizedClassName);
        System.out.println("Diriginte updated: " + diriginte.getFullName());
    }

    public void addSubject(Subject subject) throws CatalogException {
        validateSubject(subject);
        subjectRepository.insert(subject);
        subjects.put(subject.getSubjectCode(), subject);
        System.out.println("Subject added: " + subject.getSubjectName());
    }

    public void updateSubject(String subjectCode, String subjectName, int credits) throws CatalogException {
        Subject subject = requireSubject(subjectCode);
        String normalizedName = InputValidator.requireFreeText(subjectName, "Subject Name");
        int normalizedCredits = InputValidator.requireCredits(credits);

        Subject updatedSubject = new Subject(subjectCode, normalizedName, normalizedCredits);
        updatedSubject.setAssignedTeacher(subject.getAssignedTeacher());
        subjectRepository.update(updatedSubject);

        subject.setSubjectName(normalizedName);
        subject.setCredits(normalizedCredits);
        System.out.println("Subject updated: " + subject.getSubjectName());
    }

    public void enrollStudentToSubject(String studentId, String subjectCode) throws CatalogException {
        Student student = requireStudent(studentId);
        Subject subject = requireSubject(subjectCode);

        if (enrollmentRepository.exists(student.getStudentId(), subject.getSubjectCode())) {
            throw new CatalogException("Student " + student.getFullName() + " is already enrolled in " + subject.getSubjectName());
        }

        enrollmentRepository.insert(student.getStudentId(), subject.getSubjectCode());
        System.out.println("Student " + student.getFullName() + " enrolled in " + subject.getSubjectName());
    }

    public void assignTeacherToSubject(String teacherId, String subjectCode) throws CatalogException {
        Teacher teacher = requireTeacher(teacherId);
        Subject subject = requireSubject(subjectCode);

        subjectRepository.assignTeacher(subject.getSubjectCode(), teacher.getTeacherId());
        subject.setAssignedTeacher(teacher);
        System.out.println("Teacher " + teacher.getFullName() + " assigned to " + subject.getSubjectName());
    }

    public void addGrade(String studentId, String subjectCode, double grade) throws CatalogException {
        Student student = requireStudent(studentId);
        Subject subject = requireSubject(subjectCode);
        double normalizedGrade = InputValidator.requireGrade(grade);

        try {
            if (!enrollmentRepository.exists(student.getStudentId(), subject.getSubjectCode())) {
                writeService.executeTransaction(connection -> insertEnrollmentAndGrade(connection, student, subject, normalizedGrade));
            } else {
                gradeRepository.insert(student.getStudentId(), subject.getSubjectCode(), normalizedGrade);
            }
        } catch (SQLException e) {
            throw new PersistenceException("Failed to store grade", e);
        }

        student.addGrade(subject, normalizedGrade);
        System.out.printf("Grade %.2f added for student %s at subject %s%n",
                normalizedGrade, student.getFullName(), subject.getSubjectName());
    }

    public void deleteGrade(String studentId, String subjectCode, int gradeIndex) throws CatalogException {
        Student student = requireStudent(studentId);
        Subject subject = requireSubject(subjectCode);
        int normalizedIndex = InputValidator.requireNonNegativeIndex(gradeIndex);

        double removedGrade = gradeRepository.deleteByIndex(student.getStudentId(), subject.getSubjectCode(), normalizedIndex);
        List<Double> grades = student.getGrades().get(subject);
        if (grades != null) {
            if (normalizedIndex < grades.size()) {
                grades.remove(normalizedIndex);
            }
            if (grades.isEmpty()) {
                student.getGrades().remove(subject);
            }
        }

        System.out.printf("Grade %.2f deleted for student %s at subject %s%n",
                removedGrade, student.getFullName(), subject.getSubjectName());
    }

    public void deleteStudent(String studentId) throws CatalogException {
        Student student = requireStudent(studentId);
        studentRepository.delete(student.getStudentId());

        for (Teacher teacher : teachers.values()) {
            if (teacher instanceof Diriginte) {
                ((Diriginte) teacher).removeStudentFromClass(student.getStudentId());
            }
        }

        students.remove(student.getStudentId());
        System.out.println("Student deleted: " + student.getFullName());
    }

    public void deleteTeacher(String teacherId) throws CatalogException {
        Teacher teacher = requireTeacher(teacherId);
        teacherRepository.delete(teacher.getTeacherId());

        for (Subject subject : subjects.values()) {
            if (subject.getAssignedTeacher() != null && teacher.getTeacherId().equals(subject.getAssignedTeacher().getTeacherId())) {
                subject.setAssignedTeacher(null);
            }
        }

        teachers.remove(teacher.getTeacherId());
        System.out.println("Teacher deleted: " + teacher.getFullName());
    }

    public void deleteDiriginte(String teacherId) throws CatalogException {
        Diriginte diriginte = requireDiriginte(teacherId);
        teacherRepository.delete(diriginte.getTeacherId());

        for (Subject subject : subjects.values()) {
            if (subject.getAssignedTeacher() != null && diriginte.getTeacherId().equals(subject.getAssignedTeacher().getTeacherId())) {
                subject.setAssignedTeacher(null);
            }
        }

        teachers.remove(diriginte.getTeacherId());
        System.out.println("Diriginte deleted: " + diriginte.getFullName());
    }

    public void deleteSubject(String subjectCode) throws CatalogException {
        Subject subject = requireSubject(subjectCode);
        subjectRepository.delete(subject.getSubjectCode());

        for (Student student : students.values()) {
            student.getGrades().entrySet().removeIf(entry -> entry.getKey().getSubjectCode().equals(subject.getSubjectCode()));
        }

        subjects.remove(subject.getSubjectCode());
        System.out.println("Subject deleted: " + subject.getSubjectName());
    }

    public void assignStudentToDiriginte(String teacherId, String studentId) throws CatalogException {
        Diriginte diriginte = requireDiriginte(teacherId);
        Student student = requireStudent(studentId);

        diriginteStudentRepository.insert(diriginte.getTeacherId(), student.getStudentId());
        diriginte.addStudentToClass(student);
        System.out.println("Student " + student.getFullName() + " assigned to diriginte " + diriginte.getFullName());
    }

    public void removeStudentFromDiriginte(String teacherId, String studentId) throws CatalogException {
        Diriginte diriginte = requireDiriginte(teacherId);
        Student student = requireStudent(studentId);

        if (!diriginteStudentRepository.exists(diriginte.getTeacherId(), student.getStudentId())) {
            throw new CatalogException("Student " + student.getFullName() + " is not assigned to diriginte " + diriginte.getFullName());
        }

        diriginteStudentRepository.delete(diriginte.getTeacherId(), student.getStudentId());
        diriginte.removeStudentFromClass(student.getStudentId());
        System.out.println("Student " + student.getFullName() + " removed from diriginte " + diriginte.getFullName());
    }

    public void displayAllStudents() {
        if (students.isEmpty()) {
            System.out.println("No students in catalog.");
            return;
        }

        for (Student student : students.values()) {
            System.out.println(student);
        }
    }

    public void displayAllSubjects() {
        if (subjects.isEmpty()) {
            System.out.println("No subjects in catalog.");
            return;
        }

        for (Subject subject : subjects.values()) {
            System.out.println(subject);
        }
    }

    public void displayAllTeachers() {
        System.out.println("\n=== TEACHER LIST ===");
        if (teachers.isEmpty()) {
            System.out.println("No teachers in catalog.");
            return;
        }

        for (Teacher teacher : teachers.values()) {
            System.out.println(teacher);
        }
    }

    public List<Diriginte> getAllDirigintiList() {
        List<Diriginte> diriginti = new ArrayList<>();
        for (Teacher teacher : teachers.values()) {
            if (teacher instanceof Diriginte) {
                diriginti.add((Diriginte) teacher);
            }
        }
        return diriginti;
    }

    public void displayAllDiriginti() {
        System.out.println("\n=== DIRIGINTE LIST ===");
        List<Diriginte> diriginti = getAllDirigintiList();
        if (diriginti.isEmpty()) {
            System.out.println("No diriginti in catalog.");
            return;
        }

        for (Diriginte diriginte : diriginti) {
            System.out.println(diriginte);
        }
    }

    public List<Student> searchStudentByName(String lastName) {
        List<Student> results = new ArrayList<>();
        if (lastName == null) {
            return results;
        }

        String normalizedLastName = lastName.trim().toLowerCase();
        for (Student student : students.values()) {
            if (student.getLastName().toLowerCase().contains(normalizedLastName)) {
                results.add(student);
            }
        }

        results.sort(new StudentNameComparator());
        return results;
    }

    public void displayStudentGrades(String studentId) throws CatalogException {
        Student student = requireStudent(studentId);

        System.out.println("\n=== GRADES FOR STUDENT " + student.getFullName().toUpperCase() + " ===");
        Map<Subject, List<Double>> grades = student.getGrades();

        if (grades.isEmpty()) {
            System.out.println("Student has no grades.");
            return;
        }

        for (Map.Entry<Subject, List<Double>> entry : grades.entrySet()) {
            System.out.print(entry.getKey().getSubjectName() + ": ");
            List<Double> gradeList = entry.getValue();
            for (int i = 0; i < gradeList.size(); i++) {
                System.out.print(gradeList.get(i));
                if (i < gradeList.size() - 1) {
                    System.out.print(", ");
                }
            }
            System.out.println();
        }
        System.out.printf("Overall average: %.2f%n", student.calculateOverallAverage());
    }

    public void displayDetailedStudentGrades(String studentId) throws CatalogException {
        Student student = requireStudent(studentId);

        System.out.println("\n=== DETAILED GRADES FOR STUDENT " + student.getFullName().toUpperCase() + " ===");
        Map<Subject, List<Double>> grades = student.getGrades();

        if (grades.isEmpty()) {
            System.out.println("Student has no grades.");
            return;
        }

        for (Map.Entry<Subject, List<Double>> entry : grades.entrySet()) {
            System.out.println("\nSubject: " + entry.getKey().getSubjectName());
            System.out.println("Subject Code: " + entry.getKey().getSubjectCode());
            List<Double> gradeList = entry.getValue();
            System.out.print("Grades: ");
            for (int i = 0; i < gradeList.size(); i++) {
                System.out.printf("[%d] %.2f ", i, gradeList.get(i));
            }
            System.out.println();
        }
        System.out.printf("\nOverall average: %.2f%n", student.calculateOverallAverage());
    }

    public double calculateStudentAverage(String studentId) throws CatalogException {
        Student student = requireStudent(studentId);
        return student.calculateOverallAverage();
    }

    public void displayStudentsSortedByAverage() {
        List<Student> studentList = new ArrayList<>(students.values());
        Collections.sort(studentList);

        if (studentList.isEmpty()) {
            System.out.println("No students in catalog.");
            return;
        }

        for (int i = 0; i < studentList.size(); i++) {
            Student student = studentList.get(i);
            System.out.printf("%d. %s - Average: %.2f%n", i + 1, student.getFullName(), student.calculateOverallAverage());
        }
    }

    public boolean studentExists(String studentId) {
        return students.containsKey(studentId);
    }

    public boolean subjectExists(String subjectCode) {
        return subjects.containsKey(subjectCode);
    }

    public List<Subject> getAllSubjectsList() {
        return new ArrayList<>(subjects.values());
    }

    public List<Student> getAllStudentsList() {
        return new ArrayList<>(students.values());
    }

    public List<Teacher> getAllTeachersList() {
        return new ArrayList<>(teachers.values());
    }

    public boolean isDatabaseEmpty() {
        return students.isEmpty() && teachers.isEmpty() && subjects.isEmpty();
    }

    public String[][] generateGradeReport() {
        List<Student> studentList = new ArrayList<>(students.values());
        List<Subject> subjectList = new ArrayList<>(subjects.values());
        Collections.sort(subjectList);

        String[][] report = new String[studentList.size() + 1][subjectList.size() + 1];

        report[0][0] = "Student / Subject";
        for (int j = 0; j < subjectList.size(); j++) {
            report[0][j + 1] = subjectList.get(j).getSubjectName();
        }

        for (int i = 0; i < studentList.size(); i++) {
            Student student = studentList.get(i);
            report[i + 1][0] = student.getFullName();

            for (int j = 0; j < subjectList.size(); j++) {
                Subject subject = subjectList.get(j);
                List<Double> grades = student.getGradesForSubject(subject);
                if (grades.isEmpty()) {
                    report[i + 1][j + 1] = "-";
                } else {
                    report[i + 1][j + 1] = String.format("%.2f", grades.get(grades.size() - 1));
                }
            }
        }

        return report;
    }

    public void displayGradeReport() {
        String[][] report = generateGradeReport();
        System.out.println("\n=== GRADE REPORT (LAST GRADES) ===");

        for (String[] row : report) {
            for (String cell : row) {
                System.out.printf("%-20s ", cell);
            }
            System.out.println();
        }
    }

    private void loadFromDatabase() throws CatalogException {
        students.clear();
        teachers.clear();
        subjects.clear();

        for (Teacher teacher : teacherRepository.findAll()) {
            teachers.put(teacher.getTeacherId(), teacher);
        }

        for (Student student : studentRepository.findAll()) {
            students.put(student.getStudentId(), student);
        }

        for (Subject subject : subjectRepository.findAll(teachers)) {
            subjects.put(subject.getSubjectCode(), subject);
        }

        for (Student student : students.values()) {
            Map<String, List<Double>> gradeRows = gradeRepository.findGradesByStudent(student.getStudentId());
            Map<Subject, List<Double>> gradeMap = new LinkedHashMap<>();

            for (Map.Entry<String, List<Double>> entry : gradeRows.entrySet()) {
                Subject subject = subjects.get(entry.getKey());
                if (subject != null) {
                    gradeMap.put(subject, entry.getValue());
                }
            }

            student.replaceGrades(gradeMap);
        }

        for (Teacher teacher : teachers.values()) {
            if (teacher instanceof Diriginte) {
                List<String> studentIds = diriginteStudentRepository.findStudentIdsByTeacherId(teacher.getTeacherId());
                List<Student> classStudents = new ArrayList<>();

                for (String studentId : studentIds) {
                    Student student = students.get(studentId);
                    if (student != null) {
                        classStudents.add(student);
                    }
                }

                ((Diriginte) teacher).replaceClassStudents(classStudents);
            }
        }
    }

    private void insertEnrollmentAndGrade(Connection connection, Student student, Subject subject, double grade) throws SQLException {
        try (PreparedStatement enrollmentStatement = connection.prepareStatement(
                "INSERT INTO enrollments(student_id, subject_code) VALUES(?, ?)")) {
            enrollmentStatement.setString(1, student.getStudentId());
            enrollmentStatement.setString(2, subject.getSubjectCode());
            enrollmentStatement.executeUpdate();
        }

        try (PreparedStatement gradeStatement = connection.prepareStatement(
                "INSERT INTO grades(student_id, subject_code, grade_value) VALUES(?, ?, ?)")) {
            gradeStatement.setString(1, student.getStudentId());
            gradeStatement.setString(2, subject.getSubjectCode());
            gradeStatement.setDouble(3, grade);
            gradeStatement.executeUpdate();
        }
    }

    private Student requireStudent(String studentId) throws CatalogException {
        String normalizedStudentId = InputValidator.requireId(studentId, "Student ID");
        Student student = students.get(normalizedStudentId);
        if (student == null) {
            throw new CatalogException("Student with ID " + normalizedStudentId + " does not exist!");
        }
        return student;
    }

    private Teacher requireTeacher(String teacherId) throws CatalogException {
        String normalizedTeacherId = InputValidator.requireId(teacherId, "Teacher ID");
        Teacher teacher = teachers.get(normalizedTeacherId);
        if (teacher == null) {
            throw new CatalogException("Teacher with ID " + normalizedTeacherId + " does not exist!");
        }
        return teacher;
    }

    private Diriginte requireDiriginte(String teacherId) throws CatalogException {
        Teacher teacher = requireTeacher(teacherId);
        if (!(teacher instanceof Diriginte)) {
            throw new CatalogException("Teacher with ID " + teacher.getTeacherId() + " is not a diriginte!");
        }
        return (Diriginte) teacher;
    }

    private Subject requireSubject(String subjectCode) throws CatalogException {
        String normalizedSubjectCode = InputValidator.requireId(subjectCode, "Subject Code");
        Subject subject = subjects.get(normalizedSubjectCode);
        if (subject == null) {
            throw new CatalogException("Subject with code " + normalizedSubjectCode + " does not exist!");
        }
        return subject;
    }

    private void validateStudent(Student student) throws CatalogException {
        if (student == null) {
            throw new ValidationException("Student cannot be null.");
        }

        student.setStudentId(InputValidator.requireId(student.getStudentId(), "Student ID"));
        student.setLastName(InputValidator.requirePersonName(student.getLastName(), "Last Name"));
        student.setFirstName(InputValidator.requirePersonName(student.getFirstName(), "First Name"));
        student.setAge(InputValidator.requireAge(student.getAge()));
    }

    private void validateTeacher(Teacher teacher) throws CatalogException {
        if (teacher == null) {
            throw new ValidationException("Teacher cannot be null.");
        }

        teacher.setTeacherId(InputValidator.requireId(teacher.getTeacherId(), "Teacher ID"));
        teacher.setLastName(InputValidator.requirePersonName(teacher.getLastName(), "Last Name"));
        teacher.setFirstName(InputValidator.requirePersonName(teacher.getFirstName(), "First Name"));
        teacher.setAge(InputValidator.requireAge(teacher.getAge()));
        teacher.setSpecialization(InputValidator.requireFreeText(teacher.getSpecialization(), "Specialization"));

        if (teacher instanceof Diriginte) {
            Diriginte diriginte = (Diriginte) teacher;
            diriginte.setClassName(InputValidator.requireFreeText(diriginte.getClassName(), "Class Name"));
        }
    }

    private void validateDiriginte(Diriginte diriginte) throws CatalogException {
        validateTeacher(diriginte);
    }

    private void validateSubject(Subject subject) throws CatalogException {
        if (subject == null) {
            throw new ValidationException("Subject cannot be null.");
        }

        subject.setSubjectCode(InputValidator.requireId(subject.getSubjectCode(), "Subject Code"));
        subject.setSubjectName(InputValidator.requireFreeText(subject.getSubjectName(), "Subject Name"));
        subject.setCredits(InputValidator.requireCredits(subject.getCredits()));
    }
}
