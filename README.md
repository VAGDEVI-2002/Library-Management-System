# Library Management System

A console-based Java application for managing a library's books, patrons, and lending activity. Data is held in memory and is reset when the application exits; persistence and external services are out of scope.

## Requirements

- Java 17 or later
- A terminal or Java IDE

## Run

Compile from the project root:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -d out src\Main.java src\Entity\*.java src\Service\*.java src\Service\Factory\*.java src\Service\Search\*.java src\utilities\*.java
```

Run the application:

```powershell
java -cp out Main
```

In IntelliJ IDEA, open the project and run `Main`.

## Features

- Add, list, search, update, and remove books.
- Add and update patrons.
- Check books out to registered patrons and return them.
- Track a patron's borrowing history, including checkout and return dates.
- Track book availability with `AVAILABLE` and `BORROWED` statuses.
- Validate required text, email addresses, ISBN-10/ISBN-13 checksums, and publication years.
- Log successful book and patron operations and important failures with Java's built-in `java.util.logging`.

## Design

- **Encapsulation:** entities keep their state private and expose relevant methods.
- **Abstraction and polymorphism:** `BookSearchStrategy` defines search behavior; title, author, and ISBN implementations provide different matching rules.
- **Strategy pattern:** the selected search strategy determines how a book search is performed.
- **Factory pattern:** `BookFactory` centralizes `Book` object creation.
- **Collections:** maps index books by normalized ISBN and patrons by normalized email; each patron keeps a list of loan records.
- **Separation of responsibilities:** `Main` handles console input/output while services handle validation and library operations.

## Class diagram

```mermaid
classDiagram
    class Main
    class BookService
    class PatronService
    class BookFactory
    class BookSearchStrategy {
        <<interface>>
        +matches(Book, String) boolean
    }
    class TitleSearchStrategy
    class AuthorSearchStrategy
    class IsbnSearchStrategy
    class Book
    class Patron
    class Loan
    class BookStatus {
        <<enumeration>>
        AVAILABLE
        BORROWED
    }
    class Validations

    Main --> BookService
    Main --> PatronService
    BookService --> PatronService
    BookService --> BookFactory
    BookService --> BookSearchStrategy
    BookService --> Validations
    PatronService --> Validations
    BookSearchStrategy <|.. TitleSearchStrategy
    BookSearchStrategy <|.. AuthorSearchStrategy
    BookSearchStrategy <|.. IsbnSearchStrategy
    BookFactory ..> Book : creates
    Book "1" --> "1" BookStatus
    Patron "1" *-- "0..*" Loan : borrowing history
    BookService ..> Book : manages
```

## Logging

The application uses `java.util.logging`, included with the JDK. By default, log messages are emitted through the standard Java logging handlers.
