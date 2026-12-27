import Entity.Book;
import Entity.Loan;
import Entity.Patron;
import Service.BookService;
import Service.PatronService;
import Service.Search.AuthorSearchStrategy;
import Service.Search.BookSearchStrategy;
import Service.Search.IsbnSearchStrategy;
import Service.Search.TitleSearchStrategy;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        PatronService patronService = new PatronService();
        BookService bookService = new BookService(patronService);

        System.out.println("========== Welcome to the Library Management System! ==========");
        boolean running = true;
        while (running) {
            printMenu();
            String input = prompt("Enter your choice: ").trim();
            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid menu number.");
                continue;
            }

            switch (choice) {
                case 1 -> printBooks(bookService.listBooks());
                case 2 -> addBook(bookService);
                case 3 -> System.out.println(bookService.removeBook(prompt("Enter ISBN of the book to remove: ")));
                case 4 -> updateBook(bookService);
                case 5 -> searchBooks(bookService);
                case 6 -> addPatron(patronService);
                case 7 -> updatePatron(patronService);
                case 8 -> checkoutBook(bookService);
                case 9 -> returnBook(bookService);
                case 10 -> displayPatronHistory(patronService);
                case 0 -> running = false;
                default -> System.out.println("Please choose an option from the menu.");
            }
            System.out.println();
        }
        System.out.println("Goodbye.");
    }

    private static void printMenu() {
        System.out.println("1. List Books");
        System.out.println("2. Add Book");
        System.out.println("3. Remove Book");
        System.out.println("4. Update Book");
        System.out.println("5. Search Books");
        System.out.println("6. Add Patron");
        System.out.println("7. Update Patron");
        System.out.println("8. Checkout Book");
        System.out.println("9. Return Book");
        System.out.println("10. View Patron Borrowing History");
        System.out.println("0. Exit");
    }

    private static void addBook(BookService bookService) {
        String title = prompt("Enter title: ");
        String author = prompt("Enter author: ");
        String isbn = prompt("Enter ISBN: ").trim();
        Integer year = readYear("Enter publication year: ");
        if (year != null) {
            System.out.println(bookService.addBook(title, author, isbn, year));
        }
    }

    private static void updateBook(BookService bookService) {
        String isbn = prompt("Enter ISBN of the book to update: ").trim();
        String title = prompt("Enter new title: ");
        String author = prompt("Enter new author: ");
        Integer year = readYear("Enter new publication year: ");
        if (year != null) {
            System.out.println(bookService.updateBook(isbn, title, author, year));
        }
    }

    private static void searchBooks(BookService bookService) {
        System.out.println("Search by: 1. Title  2. Author  3. ISBN");
        String field = prompt("Choose a search field: ").trim();
        BookSearchStrategy strategy = switch (field) {
            case "1" -> new TitleSearchStrategy();
            case "2" -> new AuthorSearchStrategy();
            case "3" -> new IsbnSearchStrategy();
            default -> null;
        };
        if (strategy == null) {
            System.out.println("Please choose a valid search field.");
            return;
        }

        String searchTerm = prompt("Enter search term: ");
        List<Book> results = bookService.searchBooks(searchTerm, strategy);
        if (results.isEmpty()) {
            System.out.println("No books found matching the search term.");
            return;
        }
        printBooks(results);
    }

    private static void addPatron(PatronService patronService) {
        String name = prompt("Enter patron name: ");
        String email = prompt("Enter patron email: ").trim();
        System.out.println(patronService.addPatron(name, email));
    }

    private static void updatePatron(PatronService patronService) {
        String currentEmail = prompt("Enter the current email of the patron to update: ").trim();
        String newName = prompt("Enter new patron name: ");
        String newEmail = prompt("Enter new patron email: ").trim();
        System.out.println(patronService.updatePatron(currentEmail, newName, newEmail));
    }

    private static void checkoutBook(BookService bookService) {
        String patronEmail = prompt("Enter patron email: ").trim();
        String isbn = prompt("Enter book ISBN: ").trim();
        System.out.println(bookService.checkoutBook(patronEmail, isbn));
    }

    private static void returnBook(BookService bookService) {
        String patronEmail = prompt("Enter patron email: ").trim();
        String isbn = prompt("Enter book ISBN: ").trim();
        System.out.println(bookService.returnBook(patronEmail, isbn));
    }

    private static void displayPatronHistory(PatronService patronService) {
        String email = prompt("Enter patron email: ").trim();
        Patron patron = patronService.findPatronByEmail(email);
        if (patron == null) {
            System.out.println("No patron found with email " + email + ".");
            return;
        }

        System.out.println("Patron Name: " + patron.getName());
        System.out.println("Patron Email: " + patron.getEmail());
        List<Loan> history = patron.getBorrowingHistory();
        if (history.isEmpty()) {
            System.out.println("No borrowing history.");
            return;
        }

        System.out.println("Borrowing history:");
        for (Loan loan : history) {
            String returnDate = loan.getReturnDate() == null
                    ? "Not yet returned"
                    : loan.getReturnDate().toString();
            System.out.println("Title: " + loan.getBookTitle()
                    + ", ISBN: " + loan.getIsbn()
                    + ", Checked out: " + loan.getCheckoutDate()
                    + ", Returned: " + returnDate);
        }
    }

    private static void printBooks(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("No books available.");
            return;
        }
        for (Book book : books) {
            System.out.println("Title: " + book.getTitle()
                    + ", Author: " + book.getAuthor()
                    + ", ISBN: " + book.getIsbn()
                    + ", Publication Year: " + book.getPublicationYear()
                    + ", Status: " + book.getStatus());
        }
    }

    private static Integer readYear(String message) {
        String input = prompt(message).trim();
        if (!input.matches("[0-9]+")) {
            System.out.println("Publication year must contain digits only.");
            return null;
        }
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Publication year is outside the supported range.");
            return null;
        }
    }

    private static String prompt(String message) {
        System.out.print(message);
        return scanner.nextLine();
    }
}
