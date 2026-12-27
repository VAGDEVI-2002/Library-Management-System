package Service.Search;

import Entity.Book;

import java.util.Locale;

public class IsbnSearchStrategy implements BookSearchStrategy {
    @Override
    public boolean matches(Book book, String searchTerm) {
        String normalizedIsbn = book.getIsbn().replace("-", "").toLowerCase(Locale.ROOT);
        String normalizedSearchTerm = searchTerm.replace("-", "");
        return normalizedIsbn.contains(normalizedSearchTerm);
    }
}
