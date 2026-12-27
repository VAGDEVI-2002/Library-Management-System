package Service;

import Entity.Book;
import Entity.Loan;
import Entity.Patron;
import Service.Factory.BookFactory;
import Service.Search.BookSearchStrategy;
import utilities.BookStatus;
import utilities.Validations;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Logger;

public class BookService {
    private static final Logger LOGGER = Logger.getLogger(BookService.class.getName());

    private final PatronService patronService;
    private final BookFactory bookFactory = new BookFactory();
    private final Validations validations = new Validations();
    private final Map<String, Book> booksByIsbn = new LinkedHashMap<>();

    public BookService(PatronService patronService) {
        this.patronService = patronService;
    }

    public List<Book> listBooks() {
        return List.copyOf(booksByIsbn.values());
    }

    public String addBook(String title, String author, String isbn, int publicationYear) {
        if (!validations.validateInputText(title, "Title")) {
            return "Title cannot be empty. Please enter a valid value.";
        }
        if (!validations.validateInputText(author, "Author")) {
            return "Author cannot be empty. Please enter a valid value.";
        }
        if (!validations.validateInputText(isbn, "ISBN")) {
            return "Enter a valid ISBN-10 or ISBN-13, including its checksum.";
        }
        if (!validations.validatePublicationYear(publicationYear)) {
            return "Publication year must be between 1 and the current year.";
        }
        String normalizedIsbn = normalizeIsbn(isbn);
        if (booksByIsbn.containsKey(normalizedIsbn)) {
            return "A book with this ISBN already exists.";
        }

        Book book = bookFactory.createBook(title.trim(), author.trim(), isbn.trim(), publicationYear);
        booksByIsbn.put(normalizedIsbn, book);
        LOGGER.info(() -> "Book added: ISBN " + normalizedIsbn);
        return "Book added successfully!";
    }

    public String removeBook(String isbn) {
        if (!validations.validateInputText(isbn, "ISBN")) {
            return "Enter a valid ISBN-10 or ISBN-13, including its checksum.";
        }

        String normalizedIsbn = normalizeIsbn(isbn);
        Book book = booksByIsbn.get(normalizedIsbn);
        if (book == null) {
            return "Book with ISBN " + isbn + " not found.";
        }
        if (book.getStatus() == BookStatus.BORROWED) {
            return "Cannot remove a book while it is borrowed.";
        }

        booksByIsbn.remove(normalizedIsbn);
        LOGGER.info(() -> "Book removed: ISBN " + normalizedIsbn);
        return "Book removed successfully!";
    }

    public String updateBook(String isbn, String newTitle, String newAuthor, int newPublicationYear) {
        if (!validations.validateInputText(isbn, "ISBN")) {
            return "Enter a valid ISBN-10 or ISBN-13, including its checksum.";
        }
        if (!validations.validateInputText(newTitle, "Title")) {
            return "Title cannot be empty. Please enter a valid value.";
        }
        if (!validations.validateInputText(newAuthor, "Author")) {
            return "Author cannot be empty. Please enter a valid value.";
        }
        if (!validations.validatePublicationYear(newPublicationYear)) {
            return "Publication year must be between 1 and the current year.";
        }

        String normalizedIsbn = normalizeIsbn(isbn);
        Book book = booksByIsbn.get(normalizedIsbn);
        if (book == null) {
            return "Book with ISBN " + isbn + " not found.";
        }
        if (book.getStatus() == BookStatus.BORROWED) {
            return "Cannot update a book while it is borrowed.";
        }

        Book updatedBook = bookFactory.createBook(
                newTitle.trim(), newAuthor.trim(), book.getIsbn(), newPublicationYear);
        updatedBook.setStatus(book.getStatus());
        booksByIsbn.put(normalizedIsbn, updatedBook);
        LOGGER.info(() -> "Book updated: ISBN " + normalizedIsbn);
        return "Book updated successfully!";
    }

    public List<Book> searchBooks(String searchTerm, BookSearchStrategy strategy) {
        if (searchTerm == null || searchTerm.trim().isEmpty() || strategy == null) {
            return Collections.emptyList();
        }

        String query = searchTerm.trim().toLowerCase(Locale.ROOT);
        List<Book> matches = new ArrayList<>();
        for (Book book : booksByIsbn.values()) {
            if (strategy.matches(book, query)) {
                matches.add(book);
            }
        }
        return List.copyOf(matches);
    }

    public String checkoutBook(String patronEmail, String isbn) {
        if (!validations.validateEmail(patronEmail)) {
            return "Email address is invalid. Please enter a valid email.";
        }
        Patron patron = patronService.findPatronByEmail(patronEmail);
        if (patron == null) {
            LOGGER.warning(() -> "Checkout rejected: patron not found for email " + patronEmail);
            return "No patron found with email " + patronEmail + ".";
        }
        if (!validations.validateInputText(isbn, "ISBN")) {
            return "Enter a valid ISBN-10 or ISBN-13, including its checksum.";
        }

        Book book = booksByIsbn.get(normalizeIsbn(isbn));
        if (book == null) {
            LOGGER.warning(() -> "Checkout rejected: book not found for ISBN " + isbn);
            return "Book with ISBN " + isbn + " not found.";
        }
        if (book.getStatus() == BookStatus.BORROWED) {
            LOGGER.warning(() -> "Checkout rejected: book already borrowed, ISBN " + isbn);
            return "Book is already borrowed.";
        }
        if (patronService.hasActiveLoanForIsbn(isbn)) {
            return "An active loan already exists for this book.";
        }

        patron.addLoan(new Loan(book.getTitle(), book.getIsbn(), LocalDate.now(), null));
        book.setStatus(BookStatus.BORROWED);
        LOGGER.info(() -> "Book checked out: ISBN " + normalizeIsbn(isbn)
                + " to patron " + patron.getEmail());
        return "Book \"" + book.getTitle() + "\" checked out to " + patron.getName() + " successfully!";
    }

    public String returnBook(String patronEmail, String isbn) {
        if (!validations.validateEmail(patronEmail)) {
            return "Email address is invalid. Please enter a valid email.";
        }
        Patron patron = patronService.findPatronByEmail(patronEmail);
        if (patron == null) {
            LOGGER.warning(() -> "Return rejected: patron not found for email " + patronEmail);
            return "No patron found with email " + patronEmail + ".";
        }
        if (!validations.validateInputText(isbn, "ISBN")) {
            return "Enter a valid ISBN-10 or ISBN-13, including its checksum.";
        }

        Book book = booksByIsbn.get(normalizeIsbn(isbn));
        if (book == null) {
            LOGGER.warning(() -> "Return rejected: book not found for ISBN " + isbn);
            return "Book with ISBN " + isbn + " not found.";
        }
        if (book.getStatus() == BookStatus.AVAILABLE) {
            LOGGER.warning(() -> "Return rejected: book is already available, ISBN " + isbn);
            return "Book is already available in the library.";
        }

        Loan loan = patronService.findActiveLoanByIsbn(patronEmail, isbn);
        if (loan == null) {
            LOGGER.warning(() -> "Return rejected: no active loan for patron "
                    + patronEmail + " and ISBN " + isbn);
            return "This patron has no active checkout for this book.";
        }

        loan.setReturnDate(LocalDate.now());
        book.setStatus(BookStatus.AVAILABLE);
        LOGGER.info(() -> "Book returned: ISBN " + normalizeIsbn(isbn)
                + " by patron " + patron.getEmail());
        return "Book \"" + book.getTitle() + "\" returned successfully!";
    }

    private String normalizeIsbn(String isbn) {
        return isbn.trim().replace("-", "").toUpperCase(Locale.ROOT);
    }
}
