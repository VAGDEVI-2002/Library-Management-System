package Service.Search;

import Entity.Book;

import java.util.Locale;

public class AuthorSearchStrategy implements BookSearchStrategy {
    @Override
    public boolean matches(Book book, String searchTerm) {
        return book.getAuthor().toLowerCase(Locale.ROOT).contains(searchTerm);
    }
}
