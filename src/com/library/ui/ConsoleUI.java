package com.library.ui;

import com.library.exception.BusinessException;
import com.library.exception.DataAccessException;
import com.library.model.Author;
import com.library.model.Book;
import com.library.model.Category;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.service.LibraryService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {

    private final LibraryService service;
    private final Scanner scanner;
    private final boolean debug;

    public ConsoleUI(LibraryService service, Scanner scanner, boolean debug) {
        this.service = service;
        this.scanner = scanner;
        this.debug = debug;
    }

    public void run() {
        while (true) {
            try {
                printMainMenu();
                int choice = readMenuChoice(1, 6);
                switch (choice) {
                    case 1 -> authorsMenu();
                    case 2 -> categoriesMenu();
                    case 3 -> booksMenu();
                    case 4 -> membersMenu();
                    case 5 -> loansMenu();
                    case 6 -> {
                        System.out.println("Goodbye.");
                        return;
                    }
                }
            } catch (BusinessException e) {
                System.out.println("Error: " + e.getMessage());
                logDebug(e);
            } catch (DataAccessException e) {
                System.out.println("Error: " + e.getMessage());
                logDebug(e);
            } catch (Exception e) {
                System.out.println("Unexpected error, please try again.");
                logDebug(e);
            }
        }
    }

    private void printMainMenu() {
        System.out.println();
        System.out.println("=== Library Management ===");
        System.out.println("1) Authors");
        System.out.println("2) Categories");
        System.out.println("3) Books");
        System.out.println("4) Members");
        System.out.println("5) Loans");
        System.out.println("6) Exit");
        System.out.print("Choose an option: ");
    }

    private void printCrudMenu(String entity) {
        System.out.println();
        System.out.println("--- " + entity + " ---");
        System.out.println("1) Add");
        System.out.println("2) List all");
        System.out.println("3) Find by ID");
        System.out.println("4) Update");
        System.out.println("5) Delete");
        System.out.println("6) Back");
        System.out.print("Choose an option: ");
    }

    // ---- Authors ----

    private void authorsMenu() {
        while (true) {
            printCrudMenu("Authors");
            int choice = readMenuChoice(1, 6);
            if (choice == 6) {
                return;
            }
            executeSafely(() -> {
                switch (choice) {
                    case 1 -> addAuthor();
                    case 2 -> listAuthors();
                    case 3 -> findAuthor();
                    case 4 -> updateAuthor();
                    case 5 -> deleteAuthor();
                }
            });
        }
    }

    private void addAuthor() {
        String name = readRequiredString("Author name: ");
        String country = readOptionalString("Country (optional): ");
        LocalDate birthDate = readOptionalDate("Birth date (YYYY-MM-DD, optional): ");
        long id = service.createAuthor(new Author(null, name, country, birthDate));
        System.out.println("Author created with ID: " + id);
    }

    private void listAuthors() {
        List<Author> authors = service.listAuthors();
        if (authors.isEmpty()) {
            System.out.println("No authors found.");
            return;
        }
        System.out.printf("%-6s %-28s %-20s %-12s%n", "ID", "Name", "Country", "Birth Date");
        System.out.println("-".repeat(70));
        for (Author a : authors) {
            System.out.printf("%-6d %-28s %-20s %-12s%n",
                    a.authorId(),
                    truncate(a.authorName(), 28),
                    truncate(nullToEmpty(a.country()), 20),
                    a.birthDate() != null ? a.birthDate() : "");
        }
    }

    private void findAuthor() {
        maybeShowList(this::listAuthors);
        long id = readLong("Author ID: ");
        Author a = service.getAuthor(id);
        System.out.printf("ID: %d | Name: %s | Country: %s | Birth Date: %s%n",
                a.authorId(), a.authorName(), nullToEmpty(a.country()),
                a.birthDate() != null ? a.birthDate() : "");
    }

    private void updateAuthor() {
        maybeShowList(this::listAuthors);
        long id = readLong("Author ID to update: ");
        Author existing = service.getAuthor(id);
        String name = readStringWithDefault("Author name", existing.authorName());
        String country = readStringWithDefault("Country", existing.country());
        LocalDate birthDate = readDateWithDefault("Birth date (YYYY-MM-DD)", existing.birthDate());
        service.updateAuthor(new Author(id, name, country, birthDate));
        System.out.println("Author updated.");
    }

    private void deleteAuthor() {
        maybeShowList(this::listAuthors);
        long id = readLong("Author ID to delete: ");
        service.deleteAuthor(id);
        System.out.println("Author deleted.");
    }

    // ---- Categories ----

    private void categoriesMenu() {
        while (true) {
            printCrudMenu("Categories");
            int choice = readMenuChoice(1, 6);
            if (choice == 6) {
                return;
            }
            executeSafely(() -> {
                switch (choice) {
                    case 1 -> addCategory();
                    case 2 -> listCategories();
                    case 3 -> findCategory();
                    case 4 -> updateCategory();
                    case 5 -> deleteCategory();
                }
            });
        }
    }

    private void addCategory() {
        String name = readRequiredString("Category name: ");
        String desc = readOptionalString("Description (optional): ");
        long id = service.createCategory(new Category(null, name, desc));
        System.out.println("Category created with ID: " + id);
    }

    private void listCategories() {
        List<Category> categories = service.listCategories();
        if (categories.isEmpty()) {
            System.out.println("No categories found.");
            return;
        }
        System.out.printf("%-6s %-25s %-40s%n", "ID", "Name", "Description");
        System.out.println("-".repeat(74));
        for (Category c : categories) {
            System.out.printf("%-6d %-25s %-40s%n",
                    c.categoryId(),
                    truncate(c.categoryName(), 25),
                    truncate(nullToEmpty(c.description()), 40));
        }
    }

    private void findCategory() {
        maybeShowList(this::listCategories);
        long id = readLong("Category ID: ");
        Category c = service.getCategory(id);
        System.out.printf("ID: %d | Name: %s | Description: %s%n",
                c.categoryId(), c.categoryName(), nullToEmpty(c.description()));
    }

    private void updateCategory() {
        maybeShowList(this::listCategories);
        long id = readLong("Category ID to update: ");
        Category existing = service.getCategory(id);
        String name = readStringWithDefault("Category name", existing.categoryName());
        String desc = readStringWithDefault("Description", existing.description());
        service.updateCategory(new Category(id, name, desc));
        System.out.println("Category updated.");
    }

    private void deleteCategory() {
        maybeShowList(this::listCategories);
        long id = readLong("Category ID to delete: ");
        service.deleteCategory(id);
        System.out.println("Category deleted.");
    }

    // ---- Books ----

    private void booksMenu() {
        while (true) {
            printCrudMenu("Books");
            int choice = readMenuChoice(1, 6);
            if (choice == 6) {
                return;
            }
            executeSafely(() -> {
                switch (choice) {
                    case 1 -> addBook();
                    case 2 -> listBooks();
                    case 3 -> findBook();
                    case 4 -> updateBook();
                    case 5 -> deleteBook();
                }
            });
        }
    }

    private void addBook() {
        String title = readRequiredString("Book title: ");
        maybeShowList("Show authors list first? (y/n): ", this::listAuthors);
        long authorId = readLong("Author ID: ");
        maybeShowList("Show categories list first? (y/n): ", this::listCategories);
        long categoryId = readLong("Category ID: ");
        String isbn = readOptionalString("ISBN (optional): ");
        LocalDate publishDate = readOptionalDate("Publish date (YYYY-MM-DD, optional): ");
        BigDecimal price = readOptionalDecimal("Price (optional): ");
        int totalCopies = readInt("Total copies: ");
        int availableCopies = readInt("Available copies: ");
        long id = service.createBook(new Book(null, title, authorId, categoryId, isbn, publishDate, price, totalCopies, availableCopies));
        System.out.println("Book created with ID: " + id);
    }

    private void listBooks() {
        List<Book> books = service.listBooks();
        if (books.isEmpty()) {
            System.out.println("No books found.");
            return;
        }
        System.out.printf("%-6s %-28s %-8s %-8s %-15s %-10s %-6s %-6s%n",
                "ID", "Title", "Author", "Cat", "ISBN", "Price", "Total", "Avail");
        System.out.println("-".repeat(94));
        for (Book b : books) {
            System.out.printf("%-6d %-28s %-8d %-8d %-15s %-10s %-6d %-6d%n",
                    b.bookId(),
                    truncate(b.bookTitle(), 28),
                    b.authorId(),
                    b.categoryId(),
                    truncate(nullToEmpty(b.isbn()), 15),
                    b.price() != null ? b.price().toPlainString() : "",
                    b.totalCopies(),
                    b.availableCopies());
        }
    }

    private void findBook() {
        maybeShowList(this::listBooks);
        long id = readLong("Book ID: ");
        Book b = service.getBook(id);
        System.out.printf("ID: %d | Title: %s | AuthorID: %d | CategoryID: %d | ISBN: %s | Published: %s | Price: %s | Copies: %d/%d%n",
                b.bookId(), b.bookTitle(), b.authorId(), b.categoryId(),
                nullToEmpty(b.isbn()),
                b.publishDate() != null ? b.publishDate() : "",
                b.price() != null ? b.price().toPlainString() : "",
                b.availableCopies(), b.totalCopies());
    }

    private void updateBook() {
        maybeShowList(this::listBooks);
        long id = readLong("Book ID to update: ");
        Book existing = service.getBook(id);
        String title = readStringWithDefault("Book title", existing.bookTitle());
        long authorId = readLongWithDefault("Author ID", existing.authorId());
        long categoryId = readLongWithDefault("Category ID", existing.categoryId());
        String isbn = readStringWithDefault("ISBN", existing.isbn());
        LocalDate publishDate = readDateWithDefault("Publish date (YYYY-MM-DD)", existing.publishDate());
        BigDecimal price = readDecimalWithDefault("Price", existing.price());
        int totalCopies = readIntWithDefault("Total copies", existing.totalCopies());
        int availableCopies = readIntWithDefault("Available copies", existing.availableCopies());
        service.updateBook(new Book(id, title, authorId, categoryId, isbn, publishDate, price, totalCopies, availableCopies));
        System.out.println("Book updated.");
    }

    private void deleteBook() {
        maybeShowList(this::listBooks);
        long id = readLong("Book ID to delete: ");
        service.deleteBook(id);
        System.out.println("Book deleted.");
    }

    // ---- Members ----

    private void membersMenu() {
        while (true) {
            printCrudMenu("Members");
            int choice = readMenuChoice(1, 6);
            if (choice == 6) {
                return;
            }
            executeSafely(() -> {
                switch (choice) {
                    case 1 -> addMember();
                    case 2 -> listMembers();
                    case 3 -> findMember();
                    case 4 -> updateMember();
                    case 5 -> deleteMember();
                }
            });
        }
    }

    private void addMember() {
        String name = readRequiredString("Member name: ");
        String email = readOptionalString("Email (optional): ");
        String phone = readOptionalString("Phone (optional): ");
        String address = readOptionalString("Address (optional): ");
        String status = readOptionalString("Status (ACTIVE/INACTIVE, default ACTIVE): ");
        long id = service.createMember(new Member(null, name, email, phone, address, null, status));
        System.out.println("Member created with ID: " + id);
    }

    private void listMembers() {
        List<Member> members = service.listMembers();
        if (members.isEmpty()) {
            System.out.println("No members found.");
            return;
        }
        System.out.printf("%-6s %-24s %-26s %-15s %-12s %-10s%n",
                "ID", "Name", "Email", "Phone", "Join Date", "Status");
        System.out.println("-".repeat(98));
        for (Member m : members) {
            System.out.printf("%-6d %-24s %-26s %-15s %-12s %-10s%n",
                    m.memberId(),
                    truncate(m.memberName(), 24),
                    truncate(nullToEmpty(m.email()), 26),
                    truncate(nullToEmpty(m.phone()), 15),
                    m.joinDate() != null ? m.joinDate() : "",
                    nullToEmpty(m.status()));
        }
    }

    private void findMember() {
        maybeShowList(this::listMembers);
        long id = readLong("Member ID: ");
        Member m = service.getMember(id);
        System.out.printf("ID: %d | Name: %s | Email: %s | Phone: %s | Address: %s | Joined: %s | Status: %s%n",
                m.memberId(), m.memberName(), nullToEmpty(m.email()), nullToEmpty(m.phone()),
                nullToEmpty(m.address()), m.joinDate() != null ? m.joinDate() : "", nullToEmpty(m.status()));
    }

    private void updateMember() {
        maybeShowList(this::listMembers);
        long id = readLong("Member ID to update: ");
        Member existing = service.getMember(id);
        String name = readStringWithDefault("Member name", existing.memberName());
        String email = readStringWithDefault("Email", existing.email());
        String phone = readStringWithDefault("Phone", existing.phone());
        String address = readStringWithDefault("Address", existing.address());
        String status = readStringWithDefault("Status (ACTIVE/INACTIVE)", existing.status());
        service.updateMember(new Member(id, name, email, phone, address, existing.joinDate(), status));
        System.out.println("Member updated.");
    }

    private void deleteMember() {
        maybeShowList(this::listMembers);
        long id = readLong("Member ID to delete: ");
        service.deleteMember(id);
        System.out.println("Member deleted.");
    }

    // ---- Loans ----

    private void loansMenu() {
        while (true) {
            System.out.println();
            System.out.println("--- Loans ---");
            System.out.println("1) Add");
            System.out.println("2) List all");
            System.out.println("3) Find by ID");
            System.out.println("4) Update");
            System.out.println("5) Delete");
            System.out.println("6) Borrow a book");
            System.out.println("7) Return a book");
            System.out.println("8) Back");
            System.out.print("Choose an option: ");
            int choice = readMenuChoice(1, 8);
            if (choice == 8) {
                return;
            }
            executeSafely(() -> {
                switch (choice) {
                    case 1 -> addLoan();
                    case 2 -> listLoans();
                    case 3 -> findLoan();
                    case 4 -> updateLoan();
                    case 5 -> deleteLoan();
                    case 6 -> borrowBook();
                    case 7 -> returnBook();
                }
            });
        }
    }

    private void addLoan() {
        maybeShowList("Show books list first? (y/n): ", this::listBooks);
        long bookId = readLong("Book ID: ");
        maybeShowList("Show members list first? (y/n): ", this::listMembers);
        long memberId = readLong("Member ID: ");
        LocalDate borrowDate = readOptionalDate("Borrow date (YYYY-MM-DD, optional for today): ");
        LocalDate dueDate = readRequiredDate("Due date (YYYY-MM-DD): ");
        LocalDate returnDate = readOptionalDate("Return date (YYYY-MM-DD, optional): ");
        long id = service.createLoan(new Loan(null, bookId, memberId, borrowDate, dueDate, returnDate));
        System.out.println("Loan created with ID: " + id);
    }

    private void listLoans() {
        List<Loan> loans = service.listLoans();
        if (loans.isEmpty()) {
            System.out.println("No loans found.");
            return;
        }
        System.out.printf("%-6s %-8s %-10s %-12s %-12s %-12s %-10s%n",
                "ID", "BookID", "MemberID", "BorrowDate", "DueDate", "ReturnDate", "Status");
        System.out.println("-".repeat(76));
        for (Loan l : loans) {
            System.out.printf("%-6d %-8d %-10d %-12s %-12s %-12s %-10s%n",
                    l.loanId(),
                    l.bookId(),
                    l.memberId(),
                    l.borrowDate() != null ? l.borrowDate() : "",
                    l.dueDate() != null ? l.dueDate() : "",
                    l.returnDate() != null ? l.returnDate() : "",
                    service.computeLoanStatus(l));
        }
    }

    private void findLoan() {
        maybeShowList(this::listLoans);
        long id = readLong("Loan ID: ");
        Loan l = service.getLoan(id);
        System.out.printf("ID: %d | BookID: %d | MemberID: %d | Borrowed: %s | Due: %s | Returned: %s | Status: %s%n",
                l.loanId(), l.bookId(), l.memberId(),
                l.borrowDate() != null ? l.borrowDate() : "",
                l.dueDate() != null ? l.dueDate() : "",
                l.returnDate() != null ? l.returnDate() : "",
                service.computeLoanStatus(l));
    }

    private void updateLoan() {
        maybeShowList(this::listLoans);
        long id = readLong("Loan ID to update: ");
        Loan existing = service.getLoan(id);
        long bookId = readLongWithDefault("Book ID", existing.bookId());
        long memberId = readLongWithDefault("Member ID", existing.memberId());
        LocalDate borrowDate = readDateWithDefault("Borrow date (YYYY-MM-DD)", existing.borrowDate());
        LocalDate dueDate = readDateWithDefault("Due date (YYYY-MM-DD)", existing.dueDate());
        LocalDate returnDate = readDateWithDefault("Return date (YYYY-MM-DD)", existing.returnDate());
        service.updateLoan(new Loan(id, bookId, memberId, borrowDate, dueDate, returnDate));
        System.out.println("Loan updated.");
    }

    private void deleteLoan() {
        maybeShowList(this::listLoans);
        long id = readLong("Loan ID to delete: ");
        service.deleteLoan(id);
        System.out.println("Loan deleted.");
    }

    private void borrowBook() {
        maybeShowList("Show books list first? (y/n): ", this::listBooks);
        long bookId = readLong("Book ID: ");
        maybeShowList("Show members list first? (y/n): ", this::listMembers);
        long memberId = readLong("Member ID: ");
        LocalDate defaultDue = LocalDate.now().plusDays(14);
        LocalDate dueDate = readDateWithDefault("Due date (YYYY-MM-DD)", defaultDue);
        long loanId = service.borrowBook(bookId, memberId, dueDate);
        System.out.println("Book borrowed. Loan ID: " + loanId);
    }

    private void returnBook() {
        maybeShowList("Show loans list first? (y/n): ", this::listLoans);
        long loanId = readLong("Loan ID to return: ");
        service.returnBook(loanId);
        System.out.println("Book returned successfully.");
    }

    // ---- Safe execution & input helpers ----

    private void executeSafely(Runnable action) {
        try {
            action.run();
        } catch (BusinessException | DataAccessException e) {
            System.out.println("Error: " + e.getMessage());
            logDebug(e);
        } catch (Exception e) {
            System.out.println("Unexpected error, please try again.");
            logDebug(e);
        }
    }

    private void logDebug(Throwable t) {
        if (!debug) {
            return;
        }
        Throwable current = t;
        while (current != null) {
            if (current instanceof SQLException sqlEx) {
                System.err.println("[DEBUG] ORA-" + sqlEx.getErrorCode() + ": " + sqlEx.getMessage());
            } else {
                System.err.println("[DEBUG] " + current.getClass().getSimpleName() + ": " + current.getMessage());
            }
            current = current.getCause();
        }
    }

    private int readMenuChoice(int min, int max) {
        while (true) {
            String line = scanner.nextLine().trim();
            try {
                int val = Integer.parseInt(line);
                if (val >= min && val <= max) {
                    return val;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.print("Invalid choice. Enter a number between " + min + " and " + max + ": ");
        }
    }

    private String readRequiredString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Value cannot be empty.");
        }
    }

    private String readOptionalString(String prompt) {
        System.out.print(prompt);
        String line = scanner.nextLine().trim();
        return line.isEmpty() ? null : line;
    }

    private String readStringWithDefault(String label, String current) {
        System.out.print(label + " [" + nullToEmpty(current) + "]: ");
        String line = scanner.nextLine().trim();
        return line.isEmpty() ? current : line;
    }

    private long readLong(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Long.parseLong(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    private long readLongWithDefault(String label, long current) {
        while (true) {
            System.out.print(label + " [" + current + "]: ");
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                return current;
            }
            try {
                return Long.parseLong(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid integer. Please try again.");
            }
        }
    }

    private int readIntWithDefault(String label, int current) {
        while (true) {
            System.out.print(label + " [" + current + "]: ");
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                return current;
            }
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid integer. Please try again.");
            }
        }
    }

    private BigDecimal readOptionalDecimal(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                return null;
            }
            try {
                return new BigDecimal(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid decimal number. Please try again.");
            }
        }
    }

    private BigDecimal readDecimalWithDefault(String label, BigDecimal current) {
        while (true) {
            System.out.print(label + " [" + (current != null ? current.toPlainString() : "") + "]: ");
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                return current;
            }
            try {
                return new BigDecimal(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid decimal number. Please try again.");
            }
        }
    }

    private LocalDate readRequiredDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return LocalDate.parse(line);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use YYYY-MM-DD format.");
            }
        }
    }

    private LocalDate readOptionalDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(line);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use YYYY-MM-DD format.");
            }
        }
    }

    private LocalDate readDateWithDefault(String label, LocalDate current) {
        while (true) {
            System.out.print(label + " [" + (current != null ? current : "") + "]: ");
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                return current;
            }
            try {
                return LocalDate.parse(line);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use YYYY-MM-DD format.");
            }
        }
    }

    private void maybeShowList(Runnable listAction) {
        maybeShowList("Show list first? (y/n): ", listAction);
    }

    private void maybeShowList(String prompt, Runnable listAction) {
        System.out.print(prompt);
        String ans = scanner.nextLine().trim();
        if ("y".equalsIgnoreCase(ans) || "yes".equalsIgnoreCase(ans)) {
            listAction.run();
        }
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private String truncate(String s, int maxLen) {
        if (s.length() <= maxLen) {
            return s;
        }
        return s.substring(0, maxLen - 3) + "...";
    }
}
