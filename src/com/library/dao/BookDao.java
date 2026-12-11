package com.library.dao;
import com.library.config.DbConnection;
import com.library.model.Book;
import java.sql. * ;
import java.util. * ;

public class BookDao
{
    private static final String COLUMNS = "ISBN, BOOK_TITLE, AUTHOR_ID, CATEGORY_ID, PUBLISH_DATE, PRICE, AVAILABLE_COPIES";
    public void insert(Book b) throws SQLException
    {
        try(Connection c = DbConnection.get();
        PreparedStatement p = c.prepareStatement("INSERT INTO BOOKS (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?, ?)"))
        {
            bind(p, b);
            p.executeUpdate();
        }
    }

    public Optional < Book > findByIsbn(String isbn) throws SQLException
    {
        try(Connection c = DbConnection.get())
        {
            return findByIsbn(c, isbn);
        }
    }

    public Optional < Book > findByIsbn(Connection c, String isbn) throws SQLException
    {
        try(PreparedStatement p = c.prepareStatement("SELECT " + COLUMNS + " FROM BOOKS WHERE ISBN = ?"))
        {
            p.setString(1, isbn);
            try(ResultSet r = p.executeQuery())
            {
                return r.next() ? Optional.of(map(r)) : Optional.empty();
            }
        }
    }

    public List < Book > findAll() throws SQLException
    {
        List < Book > x = new ArrayList < > ();
        try(Connection c = DbConnection.get();
        PreparedStatement p = c.prepareStatement("SELECT " + COLUMNS + " FROM BOOKS ORDER BY ISBN");
        ResultSet r = p.executeQuery())
        {
            while(r.next()) x.add(map(r));
        }
        return x;
    }

    public List < Book > findAll(int limit, int offset) throws SQLException
    {
        List < Book > x = new ArrayList < > ();
        String sql = "SELECT " + COLUMNS + " FROM BOOKS ORDER BY ISBN OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        try(Connection c = DbConnection.get();
        PreparedStatement p = c.prepareStatement(sql))
        {
            p.setInt(1, offset);
            p.setInt(2, limit);
            try(ResultSet r = p.executeQuery())
            {
                while(r.next()) x.add(map(r));
            }
        }
        return x;
    }

    public int countAll() throws SQLException
    {
        try(Connection c = DbConnection.get();
        PreparedStatement p = c.prepareStatement("SELECT COUNT(*) FROM BOOKS");
        ResultSet r = p.executeQuery())
        {
            return r.next() ? r.getInt(1) : 0;
        }
    }

    public boolean update(Book b) throws SQLException
    {
        try(Connection c = DbConnection.get();
        PreparedStatement p = c.prepareStatement("UPDATE BOOKS SET BOOK_TITLE=?, AUTHOR_ID=?, CATEGORY_ID=?, PUBLISH_DATE=?, PRICE=?, AVAILABLE_COPIES=? WHERE ISBN=?"))
        {
            p.setString(1, b.bookTitle());
            p.setLong(2, b.authorId());
            p.setLong(3, b.categoryId());
            date(p, 4, b.publishDate());
            price(p, 5, b.price());
            p.setInt(6, b.availableCopies());
            p.setString(7, b.isbn());
            return p.executeUpdate() == 1;
        }
    }

    public boolean deleteByIsbn(String isbn) throws SQLException
    {
        try(Connection c = DbConnection.get();
        PreparedStatement p = c.prepareStatement("DELETE FROM BOOKS WHERE ISBN=?"))
        {
            p.setString(1, isbn);
            return p.executeUpdate() == 1;
        }
    }

    public int decrementAvailable(Connection c, String isbn) throws SQLException
    {
        try(PreparedStatement p = c.prepareStatement("UPDATE BOOKS SET AVAILABLE_COPIES=AVAILABLE_COPIES-1 WHERE ISBN=? AND AVAILABLE_COPIES>0"))
        {
            p.setString(1, isbn);
            return p.executeUpdate();
        }
    }

    public int incrementAvailable(Connection c, String isbn) throws SQLException
    {
        try(PreparedStatement p = c.prepareStatement("UPDATE BOOKS SET AVAILABLE_COPIES=AVAILABLE_COPIES+1 WHERE ISBN=?"))
        {
            p.setString(1, isbn);
            return p.executeUpdate();
        }
    }

    public int addCopies(String isbn, int n) throws SQLException
    {
        try(Connection c = DbConnection.get();
        PreparedStatement p = c.prepareStatement("UPDATE BOOKS SET AVAILABLE_COPIES=AVAILABLE_COPIES+? WHERE ISBN=?"))
        {
            p.setInt(1, n);
            p.setString(2, isbn);
            return p.executeUpdate();
        }
    }

    private void bind(PreparedStatement p, Book b) throws SQLException
    {
        p.setString(1, b.isbn());
        p.setString(2, b.bookTitle());
        p.setLong(3, b.authorId());
        p.setLong(4, b.categoryId());
        date(p, 5, b.publishDate());
        price(p, 6, b.price());
        p.setInt(7, b.availableCopies());
    }

    private void date(PreparedStatement p, int i, java.time.LocalDate d) throws SQLException
    {
        if(d == null) p.setNull(i, Types.DATE);
        else p.setDate(i, java.sql.Date.valueOf(d));
    }

    private void price(PreparedStatement p, int i, java.math.BigDecimal d) throws SQLException
    {
        if(d == null) p.setNull(i, Types.DECIMAL);
        else p.setBigDecimal(i, d);
    }

    private Book map(ResultSet r) throws SQLException
    {
        java.sql.Date d = r.getDate("PUBLISH_DATE");
        return new Book(r.getString("ISBN"), r.getString("BOOK_TITLE"), r.getLong("AUTHOR_ID"), r.getLong("CATEGORY_ID"), d == null ? null : d.toLocalDate(), r.getBigDecimal("PRICE"), r.getInt("AVAILABLE_COPIES"));
    }
}
