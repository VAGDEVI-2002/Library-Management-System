package Service;

import Entity.Loan;
import Entity.Patron;
import utilities.Validations;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Logger;

public class PatronService {
    private static final Logger LOGGER = Logger.getLogger(PatronService.class.getName());

    private final Validations validations = new Validations();
    private final Map<String, Patron> patronsByEmail = new LinkedHashMap<>();

    public String addPatron(String name, String email) {
        if (!validations.validateInputText(name, "Name")) {
            return "Name cannot be empty. Please enter a valid value.";
        }
        if (!validations.validateEmail(email)) {
            return "Email address is invalid. Please enter a valid email.";
        }
        String normalizedEmail = normalizeEmail(email);
        if (patronsByEmail.containsKey(normalizedEmail)) {
            LOGGER.warning(() -> "Patron creation rejected: duplicate email " + normalizedEmail);
            return "A patron with this email already exists.";
        }

        patronsByEmail.put(normalizedEmail, new Patron(name.trim(), email.trim()));
        LOGGER.info(() -> "Patron added: " + normalizedEmail);
        return "Patron added successfully!";
    }

    public String updatePatron(String currentEmail, String newName, String newEmail) {
        if (!validations.validateEmail(currentEmail)) {
            return "Email address is invalid. Please enter a valid email.";
        }
        String currentEmailKey = normalizeEmail(currentEmail);
        Patron patron = patronsByEmail.get(currentEmailKey);
        if (patron == null) {
            LOGGER.warning(() -> "Patron update rejected: patron not found for email " + currentEmailKey);
            return "No patron found with email " + currentEmail + ".";
        }
        if (!validations.validateInputText(newName, "Name")) {
            return "Name cannot be empty. Please enter a valid value.";
        }
        if (!validations.validateEmail(newEmail)) {
            return "Email address is invalid. Please enter a valid email.";
        }
        String newEmailKey = normalizeEmail(newEmail);
        Patron emailOwner = patronsByEmail.get(newEmailKey);
        if (emailOwner != null && emailOwner != patron) {
            LOGGER.warning(() -> "Patron update rejected: email already registered " + newEmailKey);
            return "A patron with this email already exists.";
        }

        patronsByEmail.remove(currentEmailKey);
        patron.updateDetails(newName.trim(), newEmail.trim());
        patronsByEmail.put(newEmailKey, patron);
        LOGGER.info(() -> "Patron updated: " + newEmailKey);
        return "Patron updated successfully!";
    }

    public Patron findPatronByEmail(String email) {
        if (email == null) {
            return null;
        }
        return patronsByEmail.get(normalizeEmail(email));
    }

    public List<Patron> getPatrons() {
        return List.copyOf(patronsByEmail.values());
    }

    public Loan findActiveLoanByIsbn(String email, String isbn) {
        Patron patron = findPatronByEmail(email);
        if (patron == null) {
            return null;
        }
        String normalizedIsbn = normalizeIsbn(isbn);
        for (Loan loan : patron.getBorrowingHistory()) {
            if (normalizeIsbn(loan.getIsbn()).equals(normalizedIsbn)
                    && loan.getReturnDate() == null) {
                return loan;
            }
        }
        return null;
    }

    public boolean hasActiveLoanForIsbn(String isbn) {
        String normalizedIsbn = normalizeIsbn(isbn);
        for (Patron patron : patronsByEmail.values()) {
            for (Loan loan : patron.getBorrowingHistory()) {
                if (normalizeIsbn(loan.getIsbn()).equals(normalizedIsbn)
                        && loan.getReturnDate() == null) {
                    return true;
                }
            }
        }
        return false;
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeIsbn(String isbn) {
        return isbn.trim().replace("-", "").toUpperCase(Locale.ROOT);
    }
}
