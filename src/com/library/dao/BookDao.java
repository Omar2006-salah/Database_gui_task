package com.library.dao;

import com.library.config.DbConnection;
import com.library.model.Book;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDao {

    public long insert(Book book) throws SQLException {
        String sql = "INSERT INTO BOOKS (BOOK_TITLE, AUTHOR_ID, CATEGORY_ID, ISBN, PUBLISH_DATE, PRICE, TOTAL_COPIES, AVAILABLE_COPIES) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DbConnection.get();
             PreparedStatement ps = con.prepareStatement(sql, new String[]{"BOOK_ID"})) {
            ps.setString(1, book.bookTitle());
            ps.setLong(2, book.authorId());
            ps.setLong(3, book.categoryId());
            ps.setString(4, book.isbn());
            if (book.publishDate() != null) {
                ps.setDate(5, Date.valueOf(book.publishDate()));
            } else {
                ps.setNull(5, Types.DATE);
            }
            if (book.price() != null) {
                ps.setBigDecimal(6, book.price());
            } else {
                ps.setNull(6, Types.DECIMAL);
            }
            ps.setInt(7, book.totalCopies());
            ps.setInt(8, book.availableCopies());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            throw new SQLException("Failed to retrieve generated BOOK_ID.");
        }
    }

    public Optional<Book> findById(long bookId) throws SQLException {
        try (Connection con = DbConnection.get()) {
            return findById(con, bookId);
        }
    }

    public Optional<Book> findById(Connection con, long bookId) throws SQLException {
        String sql = "SELECT BOOK_ID, BOOK_TITLE, AUTHOR_ID, CATEGORY_ID, ISBN, PUBLISH_DATE, PRICE, TOTAL_COPIES, AVAILABLE_COPIES "
                   + "FROM BOOKS WHERE BOOK_ID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
    }

    public List<Book> findAll() throws SQLException {
        String sql = "SELECT BOOK_ID, BOOK_TITLE, AUTHOR_ID, CATEGORY_ID, ISBN, PUBLISH_DATE, PRICE, TOTAL_COPIES, AVAILABLE_COPIES "
                   + "FROM BOOKS ORDER BY BOOK_ID";
        List<Book> list = new ArrayList<>();
        try (Connection con = DbConnection.get();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public boolean update(Book book) throws SQLException {
        String sql = "UPDATE BOOKS SET BOOK_TITLE = ?, AUTHOR_ID = ?, CATEGORY_ID = ?, ISBN = ?, "
                   + "PUBLISH_DATE = ?, PRICE = ?, TOTAL_COPIES = ?, AVAILABLE_COPIES = ? WHERE BOOK_ID = ?";
        try (Connection con = DbConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, book.bookTitle());
            ps.setLong(2, book.authorId());
            ps.setLong(3, book.categoryId());
            ps.setString(4, book.isbn());
            if (book.publishDate() != null) {
                ps.setDate(5, Date.valueOf(book.publishDate()));
            } else {
                ps.setNull(5, Types.DATE);
            }
            if (book.price() != null) {
                ps.setBigDecimal(6, book.price());
            } else {
                ps.setNull(6, Types.DECIMAL);
            }
            ps.setInt(7, book.totalCopies());
            ps.setInt(8, book.availableCopies());
            ps.setLong(9, book.bookId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(long bookId) throws SQLException {
        String sql = "DELETE FROM BOOKS WHERE BOOK_ID = ?";
        try (Connection con = DbConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, bookId);
            return ps.executeUpdate() > 0;
        }
    }

    public int decrementAvailableCopies(Connection con, long bookId) throws SQLException {
        String sql = "UPDATE BOOKS SET AVAILABLE_COPIES = AVAILABLE_COPIES - 1 WHERE BOOK_ID = ? AND AVAILABLE_COPIES > 0";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, bookId);
            return ps.executeUpdate();
        }
    }

    public int incrementAvailableCopies(Connection con, long bookId) throws SQLException {
        String sql = "UPDATE BOOKS SET AVAILABLE_COPIES = AVAILABLE_COPIES + 1 WHERE BOOK_ID = ? AND AVAILABLE_COPIES < TOTAL_COPIES";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, bookId);
            return ps.executeUpdate();
        }
    }

    private Book mapRow(ResultSet rs) throws SQLException {
        Date publishDate = rs.getDate("PUBLISH_DATE");
        return new Book(
                rs.getLong("BOOK_ID"),
                rs.getString("BOOK_TITLE"),
                rs.getLong("AUTHOR_ID"),
                rs.getLong("CATEGORY_ID"),
                rs.getString("ISBN"),
                publishDate != null ? publishDate.toLocalDate() : null,
                rs.getBigDecimal("PRICE"),
                rs.getInt("TOTAL_COPIES"),
                rs.getInt("AVAILABLE_COPIES")
        );
    }
}
