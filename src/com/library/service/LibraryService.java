package com.library.service;
import com.library.config.DbConnection;
import com.library.dao. * ;
import com.library.exception.BusinessException;
import com.library.model. * ;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class LibraryService
{
    private final AuthorDao authors = new AuthorDao();
    private final CategoryDao categories = new CategoryDao();
    private final BookDao books = new BookDao();
    private final MemberDao members = new MemberDao();
    private final LoanDao loans = new LoanDao();
    public long createAuthor(Author a)
    {
        if(a.authorName() == null || a.authorName().isBlank()) throw new BusinessException("Author name is required.");
        try
        {
            return authors.insert(a);
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public Author getAuthor(long id)
    {
        try
        {
            return authors.findById(id).orElseThrow(() -> new BusinessException("Author not found."));
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public List < Author > listAuthors()
    {
        try
        {
            return authors.findAll();
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public List < Author > listAuthors(int limit, int offset)
    {
        validatePage(limit, offset);
        try
        {
            return authors.findAll(limit, offset);
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public int countAuthors()
    {
        try
        {
            return authors.countAll();
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public void updateAuthor(Author a)
    {
        if(a.authorId() == null) throw new BusinessException("Author ID is required.");
        if(a.authorName() == null || a.authorName().isBlank()) throw new BusinessException("Author name is required.");
        try
        {
            if(!authors.update(a)) throw new BusinessException("Author not found.");
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public void deleteAuthor(long id)
    {
        try
        {
            if(!authors.delete(id)) throw new BusinessException("Author not found.");
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public long createCategory(Category c)
    {
        if(c.categoryName() == null || c.categoryName().isBlank()) throw new BusinessException("Category name is required.");
        try
        {
            return categories.insert(c);
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public Category getCategory(long id)
    {
        try
        {
            return categories.findById(id).orElseThrow(() -> new BusinessException("Category not found."));
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public List < Category > listCategories()
    {
        try
        {
            return categories.findAll();
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public List < Category > listCategories(int limit, int offset)
    {
        validatePage(limit, offset);
        try
        {
            return categories.findAll(limit, offset);
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public int countCategories()
    {
        try
        {
            return categories.countAll();
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public void updateCategory(Category c)
    {
        if(c.categoryId() == null) throw new BusinessException("Category ID is required.");
        if(c.categoryName() == null || c.categoryName().isBlank()) throw new BusinessException("Category name is required.");
        try
        {
            if(!categories.update(c)) throw new BusinessException("Category not found.");
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public void deleteCategory(long id)
    {
        try
        {
            if(!categories.delete(id)) throw new BusinessException("Category not found.");
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public void addBook(Book b)
    {
        validateBook(b, true);
        try
        {
            books.insert(b);
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public Book findByIsbn(String isbn)
    {
        try
        {
            return books.findByIsbn(isbn).orElseThrow(() -> new BusinessException("Book not found"));
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public List < Book > listBooks()
    {
        try
        {
            return books.findAll();
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public List < Book > listBooks(int limit, int offset)
    {
        validatePage(limit, offset);
        try
        {
            return books.findAll(limit, offset);
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public int countBooks()
    {
        try
        {
            return books.countAll();
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public void updateBook(Book b)
    {
        validateBook(b, false);
        try
        {
            if(!books.update(b)) throw new BusinessException("Book not found");
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public void deleteByIsbn(String isbn)
    {
        try
        {
            if(!books.deleteByIsbn(isbn)) throw new BusinessException("Book not found");
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public int addCopies(String isbn, int n)
    {
        if(n <= 0) throw new BusinessException("Amount must be > 0.");
        findByIsbn(isbn);
        try
        {
            if(books.addCopies(isbn, n) != 1) throw new BusinessException("Book not found");
            return findByIsbn(isbn).availableCopies();
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    private void validateBook(Book b, boolean create)
    {
        if(b.isbn() == null || b.isbn().isBlank() || b.isbn().length() > 30) throw new BusinessException("ISBN is required and must be <= 30 characters.");
        if(b.bookTitle() == null || b.bookTitle().isBlank()) throw new BusinessException("Book title is required.");
        if(b.authorId() == null) throw new BusinessException("Author ID is required.");
        if(b.categoryId() == null) throw new BusinessException("Category ID is required.");
        if(b.price() != null && b.price().compareTo(BigDecimal.ZERO) < 0) throw new BusinessException("Price must be >= 0.");
        if(b.availableCopies() < (create ? 1 : 0)) throw new BusinessException("Available copies must be >= " + (create ? 1 : 0) + ".");
    }

    public long createMember(Member m)
    {
        return memberSave(m, true);
    }

    private long memberSave(Member m, boolean create)
    {
        normalize(m, create);
        try
        {
            return members.insert(m);
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public Member getMember(long id)
    {
        try
        {
            return members.findById(id).orElseThrow(() -> new BusinessException("Member not found."));
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public List < Member > listMembers()
    {
        try
        {
            return members.findAll();
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public List < Member > listMembers(int limit, int offset)
    {
        validatePage(limit, offset);
        try
        {
            return members.findAll(limit, offset);
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public int countMembers()
    {
        try
        {
            return members.countAll();
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public void updateMember(Member m)
    {
        if(m.memberId() == null) throw new BusinessException("Member ID is required.");
        normalize(m, false);
        try
        {
            if(!members.update(m)) throw new BusinessException("Member not found.");
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public void deleteMember(long id)
    {
        try
        {
            if(!members.delete(id)) throw new BusinessException("Member not found.");
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    private void normalize(Member m, boolean create)
    {
        if(m.memberName() == null || m.memberName().isBlank()) throw new BusinessException("Member name is required.");
        if(m.email() != null && !m.email().isBlank() && !m.email().contains("@")) throw new BusinessException("Email must contain '@'.");
        if(m.status() != null && !m.status().isBlank() && !m.status().equalsIgnoreCase("ACTIVE") && !m.status().equalsIgnoreCase("INACTIVE")) throw new BusinessException("Member status must be ACTIVE or INACTIVE.");
    }

    public long borrow(String isbn, long memberId)
    {
        try(Connection c = DbConnection.get())
        {
            c.setAutoCommit(false);
            try
            {
                Book b = books.findByIsbn(c, isbn).orElseThrow(() -> new BusinessException("Book not found."));
                Member m = members.findById(c, memberId).orElseThrow(() -> new BusinessException("Member not found."));
                if(!"ACTIVE".equalsIgnoreCase(m.status())) throw new BusinessException("Member is not ACTIVE.");
                if(loans.hasOpenLoanForMember(c, memberId)) throw new BusinessException("Member already has an open loan.");
                LocalDate due = LocalDate.now().plusDays(14);
                long id = loans.insert(c, new Loan(null, isbn, memberId, LocalDate.now(), due, null));
                if(books.decrementAvailable(c, isbn) != 1) throw new BusinessException("No copies available");
                c.commit();
                return id;
            }
            catch(BusinessException e)
            {
                rollback(c);
                throw e;
            }
            catch(SQLException e)
            {
                rollback(c);
                throw SqlExceptionTranslator.translate(e);
            }
            finally
            {
                restore(c);
            }
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public void returnLoan(long id)
    {
        try(Connection c = DbConnection.get())
        {
            c.setAutoCommit(false);
            try
            {
                Loan l = loans.findById(c, id).orElseThrow(() -> new BusinessException("Loan not found."));
                if(l.returnDate() != null) throw new BusinessException("Loan has already been returned.");
                if(loans.returnLoan(c, id) != 1) throw new BusinessException("Loan has already been returned.");
                if(books.incrementAvailable(c, l.bookIsbn()) != 1) throw new BusinessException("Book copy count could not be updated.");
                c.commit();
            }
            catch(BusinessException e)
            {
                rollback(c);
                throw e;
            }
            catch(SQLException e)
            {
                rollback(c);
                throw SqlExceptionTranslator.translate(e);
            }
            finally
            {
                restore(c);
            }
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public Loan findLoan(long id)
    {
        try
        {
            return loans.findById(id).orElseThrow(() -> new BusinessException("Loan not found."));
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public List < Loan > listLoans()
    {
        try
        {
            return loans.findAll();
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public List < Loan > listLoans(int limit, int offset)
    {
        validatePage(limit, offset);
        try
        {
            return loans.findAll(limit, offset);
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public int countLoans()
    {
        try
        {
            return loans.countAll();
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public void updateLoan(Loan l)
    {
        try
        {
            if(!loans.update(l)) throw new BusinessException("Loan not found.");
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public void deleteLoan(long id)
    {
        try
        {
            if(!loans.delete(id)) throw new BusinessException("Loan not found.");
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public String computeLoanStatus(Loan l)
    {
        return l.returnDate() != null ? "RETURNED" : l.dueDate().isBefore(LocalDate.now()) ? "OVERDUE" : "BORROWED";
    }

    private void validatePage(int limit, int offset)
    {
        if(limit < 1) throw new BusinessException("Page size must be at least 1.");
        if(offset < 0) throw new BusinessException("Offset must be >= 0.");
    }

    private void rollback(Connection c)
    {
        try
        {
            c.rollback();
        }
        catch(SQLException ignored)
        {
        }
    }

    private void restore(Connection c)
    {
        try
        {
            c.setAutoCommit(true);
        }
        catch(SQLException ignored)
        {
        }
    }
}
