package com.library.ui;
import com.library.exception. * ;
import com.library.model. * ;
import com.library.service.LibraryService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class ConsoleUI
{
    private final LibraryService s;
    private final Scanner in;
    private final boolean debug;
    public ConsoleUI(LibraryService service, Scanner scanner, boolean debug)
    {
        s = service;
        in = scanner;
        this.debug = debug;
    }

    public void run()
    {
        while(true)
        {
            try
            {
                System.out.println("\n=== Library Management ===\n1) Authors\n2) Categories\n3) Books\n4) Members\n5) Loans\n6) Exit");
                switch(menu(1, 6))
                {
                    case 1 -> authors();
                    case 2 -> categories();
                    case 3 -> books();
                    case 4 -> members();
                    case 5 -> loans();
                    case 6 ->
                    {
                        System.out.println("Goodbye.");
                        return;
                    }
                }
            }
            catch(RuntimeException e)
            {
                show(e);
            }
        }
    }

    private void books()
    {
        while(true)
        {
            System.out.println("\n--- Books ---\n1) Add\n2) List all\n3) Find by ISBN\n4) Update\n5) Delete\n6) Add copies\n7) Back");
            int c = menu(1, 7);
            if(c == 7) return;
            try
            {
                switch(c)
                {
                    case 1 -> addBook();
                    case 2 -> listBooks();
                    case 3 -> findBook();
                    case 4 -> updateBook();
                    case 5 -> deleteBook();
                    case 6 -> addCopies();
                }
            }
            catch(RuntimeException e)
            {
                show(e);
            }
        }
    }

    private void addBook()
    {
        String isbn = req("ISBN: ");
        String title = req("Title: ");
        long a = num("Author ID: ");
        long cat = num("Category ID: ");
        LocalDate date = optionalDate("Publish date (YYYY-MM-DD, optional): ");
        BigDecimal price = optionalDecimal("Price (optional): ");
        int copies = integer("Available copies (>= 1): ");
        s.addBook(new Book(isbn, title, a, cat, date, price, copies));
        System.out.println("Book added.");
    }

    private void listBooks()
    {
        System.out.printf("%-15s %-28s %-10s %-12s %-10s %-10s %-12s%n", "ISBN", "TITLE", "AUTHOR_ID", "CATEGORY_ID", "PRICE", "AVAILABLE_COPIES", "PUBLISH_DATE");
        for(Book b : s.listBooks()) System.out.printf("%-15s %-28s %-10d %-12d %-10s %-16d %-12s%n", b.isbn(), cut(b.bookTitle(), 28), b.authorId(), b.categoryId(), b.price() == null ? "" : b.price(), b.availableCopies(), b.publishDate() == null ? "" : b.publishDate());
    }

    private void findBook()
    {
        Book b = s.findByIsbn(req("ISBN: "));
        System.out.println(b);
    }

    private void updateBook()
    {
        String isbn = req("ISBN to update: ");
        Book b = s.findByIsbn(isbn);
        System.out.println("Current: " + b);
        String title = def("Title", b.bookTitle());
        long a = numDef("Author ID", b.authorId());
        long c = numDef("Category ID", b.categoryId());
        LocalDate d = dateDef("Publish date", b.publishDate());
        BigDecimal p = decimalDef("Price", b.price());
        int n = intDef("Available copies", b.availableCopies());
        s.updateBook(new Book(isbn, title, a, c, d, p, n));
        System.out.println("Book updated.");
    }

    private void deleteBook()
    {
        s.deleteByIsbn(req("ISBN to delete: "));
        System.out.println("Book deleted.");
    }

    private void addCopies()
    {
        String isbn = req("ISBN: ");
        int n = integer("Amount: ");
        System.out.println("Available copies: " + s.addCopies(isbn, n));
    }

    private void loans()
    {
        while(true)
        {
            System.out.println("\n--- Loans ---\n1) Borrow\n2) Return\n3) List all\n4) Find by ID\n5) Back");
            int c = menu(1, 5);
            if(c == 5) return;
            try
            {
                switch(c)
                {
                    case 1 -> borrow();
                    case 2 -> ret();
                    case 3 -> listLoans();
                    case 4 -> System.out.println(s.findLoan(num("Loan ID: ")));
                }
            }
            catch(RuntimeException e)
            {
                show(e);
            }
        }
    }

    private void borrow()
    {
        long id = s.borrow(req("Book ISBN: "), num("Member ID: "));
        System.out.println("Book borrowed. Loan ID: " + id);
    }

    private void ret()
    {
        s.returnLoan(num("Loan ID: "));
        System.out.println("Book returned successfully.");
    }

    private void listLoans()
    {
        System.out.printf("%-8s %-15s %-10s %-12s %-12s %-12s %-10s%n", "LOAN_ID", "BOOK_ISBN", "MEMBER_ID", "BORROW_DATE", "DUE_DATE", "RETURN_DATE", "STATUS");
        for(Loan l : s.listLoans()) System.out.printf("%-8d %-15s %-10d %-12s %-12s %-12s %-10s%n", l.loanId(), l.bookIsbn(), l.memberId(), val(l.borrowDate()), val(l.dueDate()), val(l.returnDate()), s.computeLoanStatus(l));
    }

    private void authors()
    {
        System.out.println("Authors: " + s.listAuthors());
    }

    private void categories()
    {
        System.out.println("Categories: " + s.listCategories());
    }

    private void members()
    {
        while(true)
        {
            System.out.println("\n--- Members ---\n1) Add\n2) List all\n3) Update\n4) Back");
            int c = menu(1, 4);
            if(c == 4) return;
            try
            {
                if(c == 1) addMember();
                else if(c == 2) s.listMembers().forEach(System.out:: println);
                else updateMember();
            }
            catch(RuntimeException e)
            {
                show(e);
            }
        }
    }

    private void addMember()
    {
        String n = req("Name: ");
        String e = optional("Email: ");
        String p = optional("Phone: ");
        String a = optional("Address: ");
        String status = optional("Status (ACTIVE/INACTIVE, optional): ");
        System.out.println("Member created with ID: " + s.createMember(new Member(null, n, e, p, a, null, status)));
    }

    private void updateMember()
    {
        long id = num("Member ID: ");
        Member m = s.getMember(id);
        s.updateMember(new Member(id, def("Name", m.memberName()), def("Email", m.email()), def("Phone", m.phone()), def("Address", m.address()), m.joinDate(), def("Status", m.status())));
        System.out.println("Member updated.");
    }

    private int menu(int min, int max)
    {
        while(true)
        {
            String x = in.nextLine().trim();
            try
            {
                int n = Integer.parseInt(x);
                if(n >= min && n <= max) return n;
            }
            catch(NumberFormatException ignored)
            {
            }
            System.out.print("Invalid choice. Enter a number between " + min + " and " + max + ": ");
        }
    }

    private String req(String p)
    {
        while(true)
        {
            System.out.print(p);
            String x = in.nextLine().trim();
            if(!x.isEmpty()) return x;
            System.out.println("Value cannot be empty.");
        }
    }

    private String optional(String p)
    {
        System.out.print(p);
        String x = in.nextLine().trim();
        return x.isEmpty() ? null : x;
    }

    private long num(String p)
    {
        while(true)
        {
            try
            {
                return Long.parseLong(req(p));
            }
            catch(NumberFormatException e)
            {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    private int integer(String p)
    {
        while(true)
        {
            try
            {
                return Integer.parseInt(req(p));
            }
            catch(NumberFormatException e)
            {
                System.out.println("Invalid integer. Please try again.");
            }
        }
    }

    private LocalDate optionalDate(String p)
    {
        while(true)
        {
            String x = optional(p);
            if(x == null) return null;
            try
            {
                return LocalDate.parse(x);
            }
            catch(DateTimeParseException e)
            {
                System.out.println("Invalid date. Use YYYY-MM-DD.");
            }
        }
    }

    private LocalDate dateDef(String p, LocalDate d)
    {
        while(true)
        {
            String x = optional(p + " [" + val(d) + "]: ");
            if(x == null) return d;
            try
            {
                return LocalDate.parse(x);
            }
            catch(DateTimeParseException e)
            {
                System.out.println("Invalid date. Use YYYY-MM-DD.");
            }
        }
    }

    private BigDecimal optionalDecimal(String p)
    {
        while(true)
        {
            String x = optional(p);
            if(x == null) return null;
            try
            {
                return new BigDecimal(x);
            }
            catch(NumberFormatException e)
            {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    private BigDecimal decimalDef(String p, BigDecimal d)
    {
        while(true)
        {
            String x = optional(p + " [" + val(d) + "]: ");
            if(x == null) return d;
            try
            {
                return new BigDecimal(x);
            }
            catch(NumberFormatException e)
            {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    private long numDef(String p, long d)
    {
        while(true)
        {
            String x = optional(p + " [" + d + "]: ");
            if(x == null) return d;
            try
            {
                return Long.parseLong(x);
            }
            catch(NumberFormatException e)
            {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    private int intDef(String p, int d)
    {
        while(true)
        {
            String x = optional(p + " [" + d + "]: ");
            if(x == null) return d;
            try
            {
                return Integer.parseInt(x);
            }
            catch(NumberFormatException e)
            {
                System.out.println("Invalid integer. Please try again.");
            }
        }
    }

    private String def(String p, String d)
    {
        String x = optional(p + " [" + (d == null ? "" : d) + "]: ");
        return x == null ? d : x;
    }

    private String val(Object o)
    {
        return o == null ? "" : o.toString();
    }

    private String cut(String x, int n)
    {
        return x.length() > n ? x.substring(0, n) : x;
    }

    private void show(RuntimeException e)
    {
        System.out.println(e instanceof BusinessException || e instanceof DataAccessException ? "Error: " + e.getMessage() : "Unexpected error, please try again.");
        if(debug) e.printStackTrace(System.err);
    }
}
