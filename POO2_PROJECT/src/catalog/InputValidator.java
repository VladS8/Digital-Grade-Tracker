package catalog;

import java.util.regex.Pattern;

public final class InputValidator {
    private static final Pattern ID_PATTERN = Pattern.compile("[A-Za-z][A-Za-z0-9_-]*");
    private static final Pattern TEXT_WITH_LETTERS_PATTERN = Pattern.compile(".*\\p{L}.*");
    private static final Pattern PERSON_NAME_PATTERN = Pattern.compile("[\\p{L}][\\p{L}\\p{M} '\\-]*");

    private InputValidator() {
    }

    public static String requireNonBlank(String value, String fieldName) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    public static String requireId(String value, String fieldName) throws ValidationException {
        String normalized = requireNonBlank(value, fieldName);
        if (!ID_PATTERN.matcher(normalized).matches()) {
            throw new ValidationException(fieldName + " must start with a letter and contain only letters, digits, '_' or '-'.");
        }
        return normalized;
    }

    public static String requirePersonName(String value, String fieldName) throws ValidationException {
        String normalized = requireNonBlank(value, fieldName);
        if (!PERSON_NAME_PATTERN.matcher(normalized).matches() || !TEXT_WITH_LETTERS_PATTERN.matcher(normalized).matches()) {
            throw new ValidationException(fieldName + " must contain letters and cannot be numeric.");
        }
        return normalized;
    }

    public static String requireFreeText(String value, String fieldName) throws ValidationException {
        String normalized = requireNonBlank(value, fieldName);
        if (!TEXT_WITH_LETTERS_PATTERN.matcher(normalized).matches()) {
            throw new ValidationException(fieldName + " must contain at least one letter.");
        }
        return normalized;
    }

    public static int requireAge(int age) throws ValidationException {
        if (age < 5 || age > 100) {
            throw new ValidationException("Age must be between 5 and 100.");
        }
        return age;
    }

    public static int requireCredits(int credits) throws ValidationException {
        if (credits <= 0 || credits > 30) {
            throw new ValidationException("Credits must be between 1 and 30.");
        }
        return credits;
    }

    public static double requireGrade(double grade) throws ValidationException {
        if (grade < 1.0 || grade > 10.0) {
            throw new ValidationException("Grade must be between 1 and 10.");
        }
        return grade;
    }

    public static int requireNonNegativeIndex(int index) throws ValidationException {
        if (index < 0) {
            throw new ValidationException("Index must be greater than or equal to 0.");
        }
        return index;
    }
}
