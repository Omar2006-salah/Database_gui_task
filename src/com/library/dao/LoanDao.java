package com.library.dao;
import com.library.config.DbConnection;
import com.library.model.Loan;
import java.sql. * ;
import java.util. * ;

public class LoanDao
{
    private static final String COLUMNS = "LOAN_ID, BOOK_ISBN, MEMBER_ID, BORROW_DATE, DUE_DATE, RETURN_DATE";
    public long insert(Loan l) throws SQLException
    {
        try(Connection c = DbConnection.get())
        {
            return insert(c, l);
        }
    }

    public long insert(Connection c, Loan l) throws SQLException
    {
        try(PreparedStatement p = c.prepareStatement("INSERT INTO LOANS (BOOK_ISBN,MEMBER_ID,BORROW_DATE,DUE_DATE,RETURN_DATE) VALUES (?, ?, COALESCE(?,SYSDATE), ?, ?)", new String[]
        {
            "LOAN_ID"
        }
        ))
        {
            p.setString(1, l.bookIsbn());
            p.setLong(2, l.memberId());
            date(p, 3, l.borrowDate());
            p.setDate(4, java.sql.Date.valueOf(l.dueDate()));
            date(p, 5, l.returnDate());
            p.executeUpdate();
            try(ResultSet k = p.getGeneratedKeys())
            {
                if(k.next()) return k.getLong(1);
            }
            throw new SQLException("Failed to retrieve generated LOAN_ID.");
        }
    }

    public Optional < Loan > findById(long id) throws SQLException
    {
        try(Connection c = DbConnection.get())
        {
            return findById(c, id);
        }
    }

    public Optional < Loan > findById(Connection c, long id) throws SQLException
    {
        try(PreparedStatement p = c.prepareStatement("SELECT " + COLUMNS + " FROM LOANS WHERE LOAN_ID=?"))
        {
            p.setLong(1, id);
            try(ResultSet r = p.executeQuery())
            {
                return r.next() ? Optional.of(map(r)) : Optional.empty();
            }
        }
    }

    public List < Loan > findAll() throws SQLException
    {
        List < Loan > x = new ArrayList < > ();
        try(Connection c = DbConnection.get();
        PreparedStatement p = c.prepareStatement("SELECT " + COLUMNS + " FROM LOANS ORDER BY LOAN_ID");
        ResultSet r = p.executeQuery())
        {
            while(r.next()) x.add(map(r));
        }
        return x;
    }

    public List < Loan > findAll(int limit, int offset) throws SQLException
    {
        List < Loan > x = new ArrayList < > ();
        String sql = "SELECT " + COLUMNS + " FROM LOANS ORDER BY LOAN_ID OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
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
        PreparedStatement p = c.prepareStatement("SELECT COUNT(*) FROM LOANS");
        ResultSet r = p.executeQuery())
        {
            return r.next() ? r.getInt(1) : 0;
        }
    }

    public boolean update(Loan l) throws SQLException
    {
        try(Connection c = DbConnection.get();
        PreparedStatement p = c.prepareStatement("UPDATE LOANS SET BOOK_ISBN=?, MEMBER_ID=?, BORROW_DATE=?, DUE_DATE=?, RETURN_DATE=? WHERE LOAN_ID=?"))
        {
            p.setString(1, l.bookIsbn());
            p.setLong(2, l.memberId());
            date(p, 3, l.borrowDate());
            p.setDate(4, java.sql.Date.valueOf(l.dueDate()));
            date(p, 5, l.returnDate());
            p.setLong(6, l.loanId());
            return p.executeUpdate() == 1;
        }
    }

    public boolean delete(long id) throws SQLException
    {
        try(Connection c = DbConnection.get();
        PreparedStatement p = c.prepareStatement("DELETE FROM LOANS WHERE LOAN_ID=?"))
        {
            p.setLong(1, id);
            return p.executeUpdate() == 1;
        }
    }

    public boolean hasOpenLoanForMember(Connection c, long id) throws SQLException
    {
        try(PreparedStatement p = c.prepareStatement("SELECT 1 FROM LOANS WHERE MEMBER_ID=? AND RETURN_DATE IS NULL"))
        {
            p.setLong(1, id);
            try(ResultSet r = p.executeQuery())
            {
                return r.next();
            }
        }
    }

    public int returnLoan(Connection c, long id) throws SQLException
    {
        try(PreparedStatement p = c.prepareStatement("UPDATE LOANS SET RETURN_DATE=SYSDATE WHERE LOAN_ID=? AND RETURN_DATE IS NULL"))
        {
            p.setLong(1, id);
            return p.executeUpdate();
        }
    }

    private void date(PreparedStatement p, int i, java.time.LocalDate d) throws SQLException
    {
        if(d == null) p.setNull(i, Types.DATE);
        else p.setDate(i, java.sql.Date.valueOf(d));
    }

    private Loan map(ResultSet r) throws SQLException
    {
        java.sql.Date b = r.getDate("BORROW_DATE"), d = r.getDate("DUE_DATE"), x = r.getDate("RETURN_DATE");
        return new Loan(r.getLong("LOAN_ID"), r.getString("BOOK_ISBN"), r.getLong("MEMBER_ID"), b == null ? null : b.toLocalDate(), d == null ? null : d.toLocalDate(), x == null ? null : x.toLocalDate());
    }
}
