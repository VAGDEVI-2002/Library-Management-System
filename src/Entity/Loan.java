package Entity;

import java.time.LocalDate;

public class Loan {
    private final String bookTitle;
    private final String isbn;
    private final LocalDate checkoutDate;
    private LocalDate returnDate;

    public Loan(String bookTitle, String isbn, LocalDate checkoutDate, LocalDate returnDate) {
        this.bookTitle = bookTitle;
        this.isbn = isbn;
        this.checkoutDate = checkoutDate;
        this.returnDate = returnDate;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public String getIsbn() {
        return isbn;
    }

    public LocalDate getCheckoutDate() {
        return checkoutDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }
}
