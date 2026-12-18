import java.util.*;

// ---------- Custom Exceptions ----------
class LibraryException extends Exception {
    public LibraryException(String message) {
        super(message);
    }
}

class BookNotFoundException extends LibraryException {
    public BookNotFoundException(String message) {
        super(message);
    }
}

class BookAlreadyIssuedException extends LibraryException {
    public BookAlreadyIssuedException(String message) {
        super(message);
    }
}

class BookNotAvailableException extends LibraryException {
    public BookNotAvailableException(String message) {
        super(message);
    }
}

class InvalidBookIDException extends LibraryException {
    public InvalidBookIDException(String message) {
        super(message);
    }
}

// ---------- Book ----------
class Book {
    int bookId;
    String title;
    String author;
    int copies;                                  // copies currently on the shelf
    Set<String> issuedTo = new HashSet<>();      // members holding this book

    Book(int bookId, String title, String author, int copies) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.copies = copies;
    }
}

// ---------- Library ----------
class Library {
    private Map<Integer, Book> books = new LinkedHashMap<>();

    void addBook(int id, String title, String author, int copies) {
        books.put(id, new Book(id, title, author, copies));
    }

    // Converts input to a valid int ID or throws InvalidBookIDException
    private int validateId(String rawId) throws InvalidBookIDException {
        rawId = rawId.trim();
        try {
            int id = Integer.parseInt(rawId);
            if (id <= 0) {
                throw new InvalidBookIDException("Book ID must be a positive number.");
            }
            return id;
        } catch (NumberFormatException e) {
            throw new InvalidBookIDException("'" + rawId + "' is not a valid Book ID. Use a positive number.");
        }
    }

    private Book findBook(String rawId) throws LibraryException {
        int id = validateId(rawId);
        Book book = books.get(id);
        if (book == null) {
            throw new BookNotFoundException("No book found with ID " + id + ".");
        }
        return book;
    }

    void issueBook(String rawId, String member) throws LibraryException {
        Book book = findBook(rawId);
        if (book.issuedTo.contains(member)) {
            throw new BookAlreadyIssuedException("'" + book.title + "' is already issued to " + member + ".");
        }
        if (book.copies == 0) {
            throw new BookNotAvailableException("'" + book.title + "' is not available right now (all copies issued).");
        }
        book.copies--;
        book.issuedTo.add(member);
        System.out.println("Success: '" + book.title + "' issued to " + member + ".");
    }

    void returnBook(String rawId, String member) throws LibraryException {
        Book book = findBook(rawId);
        if (!book.issuedTo.contains(member)) {
            throw new LibraryException("'" + book.title + "' was not issued to " + member + ".");
        }
        book.copies++;
        book.issuedTo.remove(member);
        System.out.println("Success: '" + book.title + "' returned by " + member + ".");
    }

    void displayBooks() {
        System.out.printf("%n%-5s%-30s%-20s%-6s%n", "ID", "Title", "Author", "Copies");
        System.out.println("-".repeat(61));
        for (Book b : books.values()) {
            System.out.printf("%-5d%-30s%-20s%-6d%n", b.bookId, b.title, b.author, b.copies);
        }
    }
}

// ---------- Main (CLI) ----------
public class LibraryManagement {
    public static void main(String[] args) {
        Library lib = new Library();
        lib.addBook(1, "Java: The Complete Reference", "Herbert Schildt", 2);
        lib.addBook(2, "Clean Code", "Robert Martin", 1);
        lib.addBook(3, "Data Structures", "Seymour Lipschutz", 0);

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== Library Menu =====");
            System.out.println("1. View Books");
            System.out.println("2. Issue Book");
            System.out.println("3. Return Book");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");
            String choice = sc.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        lib.displayBooks();
                        break;
                    case "2":
                        System.out.print("Enter Book ID: ");
                        String issueId = sc.nextLine();
                        System.out.print("Enter your name: ");
                        String issueMember = sc.nextLine().trim();
                        lib.issueBook(issueId, issueMember);
                        break;
                    case "3":
                        System.out.print("Enter Book ID: ");
                        String returnId = sc.nextLine();
                        System.out.print("Enter your name: ");
                        String returnMember = sc.nextLine().trim();
                        lib.returnBook(returnId, returnMember);
                        break;
                    case "4":
                        System.out.println("Goodbye!");
                        sc.close();
                        return;
                    default:
                        System.out.println("Invalid choice. Please enter 1-4.");
                }
            } catch (InvalidBookIDException e) {
                System.out.println("Invalid Book ID Error: " + e.getMessage());
            } catch (BookNotFoundException e) {
                System.out.println("Book Not Found Error: " + e.getMessage());
            } catch (BookAlreadyIssuedException e) {
                System.out.println("Book Already Issued Error: " + e.getMessage());
            } catch (BookNotAvailableException e) {
                System.out.println("Book Not Available Error: " + e.getMessage());
            } catch (LibraryException e) {
                System.out.println("Library Error: " + e.getMessage());
            }
        }
    }
}
