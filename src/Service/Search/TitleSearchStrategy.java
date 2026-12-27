package Service.Search;

import Entity.Book;

import java.util.Locale;

public class TitleSearchStrategy implements BookSearchStrategy {
    @Override
    public boolean matches(Book book, String searchTerm) {
        return book.getTitle().toLowerCase(Locale.ROOT).contains(searchTerm);
    }
}
