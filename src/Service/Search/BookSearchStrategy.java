package Service.Search;

import Entity.Book;

public interface BookSearchStrategy {
    boolean matches(Book book, String searchTerm);
}
