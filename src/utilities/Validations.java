package utilities;
import java.time.*;
import java.util.Locale;

public class Validations {
    public boolean validateInputText(String text, String fieldName) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        if ("ISBN".equalsIgnoreCase(fieldName)) {
            return validateIsbn(text);
        }
        return true;
    }

    public boolean validateIsbn(String isbn) {
        if (isbn == null) {
            return false;
        }

        String candidate = isbn.trim();
        if (!candidate.matches("[0-9Xx-]+")
                || candidate.startsWith("-") || candidate.endsWith("-") || candidate.contains("--")) {
            return false;
        }

        String normalized = candidate.replace("-", "").toUpperCase(Locale.ROOT);
        if (normalized.matches("[0-9]{9}[0-9X]")) {
            int checksum = 0;
            for (int i = 0; i < normalized.length(); i++) {
                int digit = normalized.charAt(i) == 'X' ? 10 : normalized.charAt(i) - '0';
                checksum += digit * (10 - i);
            }
            return checksum % 11 == 0;
        }

        if (normalized.matches("[0-9]{13}")) {
            int checksum = 0;
            for (int i = 0; i < 12; i++) {
                checksum += (normalized.charAt(i) - '0') * (i % 2 == 0 ? 1 : 3);
            }
            int checkDigit = (10 - checksum % 10) % 10;
            return checkDigit == normalized.charAt(12) - '0';
        }

        return false;
    }

    public boolean validateEmail(String email) {
        return email != null
                && email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    public boolean validatePublicationYear(int year) {
        return year > 0 && year <= LocalDate.now().getYear();
    }
}
