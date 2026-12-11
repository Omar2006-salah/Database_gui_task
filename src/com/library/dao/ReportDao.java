package com.library.dao;

import com.library.config.DbConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for executing paginated read-only report queries against Oracle views.
 */
public class ReportDao
{
    @FunctionalInterface
    private interface RowMapper
    {
        Object[] map(ResultSet rs) throws SQLException;
    }

    public List<Object[]> findBookDetails(int limit, int offset) throws SQLException
    {
        String sql = "SELECT isbn, book_title, author_name, category_name, publish_date, price, available_copies " +
                     "FROM book_details ORDER BY isbn OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        return queryPage(sql, limit, offset, rs ->
        {
            Date publishDate = rs.getDate("publish_date");
            return new Object[] {
                rs.getString("isbn"),
                rs.getString("book_title"),
                rs.getString("author_name"),
                rs.getString("category_name"),
                publishDate != null ? publishDate.toLocalDate() : null,
                rs.getBigDecimal("price"),
                rs.getInt("available_copies")
            };
        });
    }

    public int countBookDetails() throws SQLException
    {
        return countRows("SELECT COUNT(*) FROM book_details");
    }

    public List<Object[]> findMemberLoans(int limit, int offset) throws SQLException
    {
        String sql = "SELECT loan_id, member_id, member_name, book_title, borrow_date, due_date, return_date, loan_status " +
                     "FROM member_loans ORDER BY loan_id OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        return queryPage(sql, limit, offset, rs ->
        {
            Date borrowDate = rs.getDate("borrow_date");
            Date dueDate = rs.getDate("due_date");
            Date returnDate = rs.getDate("return_date");
            return new Object[] {
                rs.getLong("loan_id"),
                rs.getLong("member_id"),
                rs.getString("member_name"),
                rs.getString("book_title"),
                borrowDate != null ? borrowDate.toLocalDate() : null,
                dueDate != null ? dueDate.toLocalDate() : null,
                returnDate != null ? returnDate.toLocalDate() : null,
                rs.getString("loan_status")
            };
        });
    }

    public int countMemberLoans() throws SQLException
    {
        return countRows("SELECT COUNT(*) FROM member_loans");
    }

    private List<Object[]> queryPage(String sql, int limit, int offset, RowMapper mapper) throws SQLException
    {
        List<Object[]> rows = new ArrayList<>();
        try(Connection con = DbConnection.get();
            PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setInt(1, offset);
            ps.setInt(2, limit);
            try(ResultSet rs = ps.executeQuery())
            {
                while(rs.next())
                {
                    rows.add(mapper.map(rs));
                }
            }
        }
        return rows;
    }

    private int countRows(String sql) throws SQLException
    {
        try(Connection con = DbConnection.get();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery())
        {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
