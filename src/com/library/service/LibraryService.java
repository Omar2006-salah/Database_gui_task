package com.library.service;

import com.library.config.DbConnection;
import com.library.dao.AuthorDao;
import com.library.dao.BookDao;
import com.library.dao.CategoryDao;
import com.library.dao.LoanDao;
import com.library.dao.MemberDao;
import com.library.exception.BusinessException;
import com.library.model.Author;
import com.library.model.Book;
import com.library.model.Category;
import com.library.model.Loan;
import com.library.model.Member;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class LibraryService {

    private final AuthorDao authorDao = new AuthorDao();
    private final CategoryDao categoryDao = new CategoryDao();
    private final BookDao bookDao = new BookDao();
    private final MemberDao memberDao = new MemberDao();
    private final LoanDao loanDao = new LoanDao();

    // ---- Authors ----

    public long createAuthor(Author author) {
        validateAuthor(author);
        try {
            return authorDao.insert(author);
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public Author getAuthor(long authorId) {
        try {
            return authorDao.findById(authorId)
                    .orElseThrow(() -> new BusinessException("Author not found."));
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public List<Author> listAuthors() {
        try {
            return authorDao.findAll();
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public void updateAuthor(Author author) {
        if (author.authorId() == null) {
            throw new BusinessException("Author ID is required.");
        }
        validateAuthor(author);
        try {
            if (!authorDao.update(author)) {
                throw new BusinessException("Author not found.");
            }
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public void deleteAuthor(long authorId) {
        try {
            if (!authorDao.delete(authorId)) {
                throw new BusinessException("Author not found.");
            }
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    private void validateAuthor(Author author) {
        requireNonBlank(author.authorName(), "Author name is required.");
    }

    // ---- Categories ----

    public long createCategory(Category category) {
        validateCategory(category);
        try {
            return categoryDao.insert(category);
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public Category getCategory(long categoryId) {
        try {
            return categoryDao.findById(categoryId)
                    .orElseThrow(() -> new BusinessException("Category not found."));
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public List<Category> listCategories() {
        try {
            return categoryDao.findAll();
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public void updateCategory(Category category) {
        if (category.categoryId() == null) {
            throw new BusinessException("Category ID is required.");
        }
        validateCategory(category);
        try {
            if (!categoryDao.update(category)) {
                throw new BusinessException("Category not found.");
            }
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public void deleteCategory(long categoryId) {
        try {
            if (!categoryDao.delete(categoryId)) {
                throw new BusinessException("Category not found.");
            }
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    private void validateCategory(Category category) {
        requireNonBlank(category.categoryName(), "Category name is required.");
    }

    // ---- Books ----

    public long createBook(Book book) {
        validateBook(book);
        try {
            return bookDao.insert(book);
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public Book getBook(long bookId) {
        try {
            return bookDao.findById(bookId)
                    .orElseThrow(() -> new BusinessException("Book not found."));
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public List<Book> listBooks() {
        try {
            return bookDao.findAll();
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public void updateBook(Book book) {
        if (book.bookId() == null) {
            throw new BusinessException("Book ID is required.");
        }
        validateBook(book);
        try {
            if (!bookDao.update(book)) {
                throw new BusinessException("Book not found.");
            }
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public void deleteBook(long bookId) {
        try {
            if (!bookDao.delete(bookId)) {
                throw new BusinessException("Book not found.");
            }
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    private void validateBook(Book book) {
        requireNonBlank(book.bookTitle(), "Book title is required.");
        if (book.authorId() == null) {
            throw new BusinessException("Author ID is required.");
        }
        if (book.categoryId() == null) {
            throw new BusinessException("Category ID is required.");
        }
        if (book.price() != null && book.price().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Price must be >= 0.");
        }
        if (book.totalCopies() < 0 || book.availableCopies() < 0) {
            throw new BusinessException("Copy counts must be >= 0.");
        }
        if (book.availableCopies() > book.totalCopies()) {
            throw new BusinessException("Available copies cannot exceed total copies.");
        }
    }

    // ---- Members ----

    public long createMember(Member member) {
        Member normalized = normalizeAndValidateMember(member, true);
        try {
            return memberDao.insert(normalized);
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public Member getMember(long memberId) {
        try {
            return memberDao.findById(memberId)
                    .orElseThrow(() -> new BusinessException("Member not found."));
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public List<Member> listMembers() {
        try {
            return memberDao.findAll();
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public void updateMember(Member member) {
        if (member.memberId() == null) {
            throw new BusinessException("Member ID is required.");
        }
        Member normalized = normalizeAndValidateMember(member, false);
        try {
            if (!memberDao.update(normalized)) {
                throw new BusinessException("Member not found.");
            }
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public void deleteMember(long memberId) {
        try {
            if (!memberDao.delete(memberId)) {
                throw new BusinessException("Member not found.");
            }
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    private Member normalizeAndValidateMember(Member member, boolean isCreate) {
        requireNonBlank(member.memberName(), "Member name is required.");
        String email = member.email();
        if (email != null && !email.isBlank() && !email.contains("@")) {
            throw new BusinessException("Email must contain '@'.");
        }
        String status = member.status();
        if (status == null || status.isBlank()) {
            status = isCreate ? "ACTIVE" : null;
        } else {
            status = status.trim().toUpperCase();
        }
        if (status == null || (!"ACTIVE".equals(status) && !"INACTIVE".equals(status))) {
            throw new BusinessException("Member status must be ACTIVE or INACTIVE.");
        }
        return new Member(
                member.memberId(),
                member.memberName().trim(),
                (email == null || email.isBlank()) ? null : email.trim(),
                member.phone(),
                member.address(),
                member.joinDate(),
                status
        );
    }

    // ---- Loans ----

    public long createLoan(Loan loan) {
        validateLoan(loan);
        try {
            return loanDao.insert(loan);
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public Loan getLoan(long loanId) {
        try {
            return loanDao.findById(loanId)
                    .orElseThrow(() -> new BusinessException("Loan not found."));
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public List<Loan> listLoans() {
        try {
            return loanDao.findAll();
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public void updateLoan(Loan loan) {
        if (loan.loanId() == null) {
            throw new BusinessException("Loan ID is required.");
        }
        validateLoan(loan);
        try {
            if (!loanDao.update(loan)) {
                throw new BusinessException("Loan not found.");
            }
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public void deleteLoan(long loanId) {
        try {
            if (!loanDao.delete(loanId)) {
                throw new BusinessException("Loan not found.");
            }
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public long borrowBook(long bookId, long memberId, LocalDate dueDate) {
        if (dueDate == null) {
            throw new BusinessException("Due date is required.");
        }
        if (dueDate.isBefore(LocalDate.now())) {
            throw new BusinessException("Due date cannot be in the past.");
        }

        try (Connection con = DbConnection.get()) {
            con.setAutoCommit(false);
            try {
                Book book = bookDao.findById(con, bookId)
                        .orElseThrow(() -> new BusinessException("Book not found."));
                if (book.availableCopies() <= 0) {
                    throw new BusinessException("No copies available for this book.");
                }

                Member member = memberDao.findById(con, memberId)
                        .orElseThrow(() -> new BusinessException("Member not found."));
                if (!"ACTIVE".equalsIgnoreCase(member.status())) {
                    throw new BusinessException("Member is not ACTIVE.");
                }
                if (loanDao.hasOpenLoanForMember(con, memberId)) {
                    throw new BusinessException("Member already has an open loan.");
                }

                long loanId = loanDao.insert(con, new Loan(null, bookId, memberId, null, dueDate, null));
                int updated = bookDao.decrementAvailableCopies(con, bookId);
                if (updated != 1) {
                    throw new BusinessException("No copies available for this book.");
                }

                con.commit();
                return loanId;
            } catch (BusinessException e) {
                rollbackQuietly(con);
                throw e;
            } catch (SQLException e) {
                rollbackQuietly(con);
                throw SqlExceptionTranslator.translate(e);
            } finally {
                restoreAutoCommitQuietly(con);
            }
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public void returnBook(long loanId) {
        try (Connection con = DbConnection.get()) {
            con.setAutoCommit(false);
            try {
                Loan loan = loanDao.findById(con, loanId)
                        .orElseThrow(() -> new BusinessException("Loan not found."));
                if (loan.returnDate() != null) {
                    throw new BusinessException("Loan has already been returned.");
                }

                int updatedLoan = loanDao.markReturned(con, loanId);
                if (updatedLoan != 1) {
                    throw new BusinessException("Loan has already been returned.");
                }

                int updatedBook = bookDao.incrementAvailableCopies(con, loan.bookId());
                if (updatedBook != 1) {
                    throw new BusinessException("Book copy count could not be updated.");
                }

                con.commit();
            } catch (BusinessException e) {
                rollbackQuietly(con);
                throw e;
            } catch (SQLException e) {
                rollbackQuietly(con);
                throw SqlExceptionTranslator.translate(e);
            } finally {
                restoreAutoCommitQuietly(con);
            }
        } catch (SQLException e) {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public String computeLoanStatus(Loan loan) {
        if (loan.returnDate() != null) {
            return "RETURNED";
        }
        if (loan.dueDate() != null && loan.dueDate().isBefore(LocalDate.now())) {
            return "OVERDUE";
        }
        return "BORROWED";
    }

    private void validateLoan(Loan loan) {
        if (loan.bookId() == null) {
            throw new BusinessException("Book ID is required.");
        }
        if (loan.memberId() == null) {
            throw new BusinessException("Member ID is required.");
        }
        if (loan.dueDate() == null) {
            throw new BusinessException("Due date is required.");
        }
    }

    private void requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(message);
        }
    }

    private void rollbackQuietly(Connection con) {
        try {
            con.rollback();
        } catch (SQLException ignored) {
        }
    }

    private void restoreAutoCommitQuietly(Connection con) {
        try {
            con.setAutoCommit(true);
        } catch (SQLException ignored) {
        }
    }
}
