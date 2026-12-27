package Entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Patron {
    private String name;
    private String email;
    private final List<Loan> borrowingHistory = new ArrayList<>();

    public Patron(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public List<Loan> getBorrowingHistory() {
        return Collections.unmodifiableList(borrowingHistory);
    }

    public void addLoan(Loan loan) {
        borrowingHistory.add(loan);
    }

    public void updateDetails(String name, String email) {
        this.name = name;
        this.email = email;
    }
}
