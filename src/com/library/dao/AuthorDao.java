package com.library.dao;
import com.library.config.DbConnection;
import com.library.model.Author;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AuthorDao
{
    public long insert(Author author) throws SQLException
    {
        String sql = "INSERT INTO AUTHORS (AUTHOR_NAME, COUNTRY, BIRTH_DATE) VALUES (?, ?, ?)";
        try(Connection con = DbConnection.get();
        PreparedStatement ps = con.prepareStatement(sql, new String[]
        {
            "AUTHOR_ID"
        }
        ))
        {
            ps.setString(1, author.authorName().trim());
            setOptionalString(ps, 2, author.country());
            if(author.birthDate() != null)
            {
                ps.setDate(3, Date.valueOf(author.birthDate()));
            }
            else
            {
                ps.setNull(3, Types.DATE);
            }
            ps.executeUpdate();
            try(ResultSet keys = ps.getGeneratedKeys())
            {
                if(keys.next())
                {
                    return keys.getLong(1);
                }
            }
            throw new SQLException("Failed to retrieve generated AUTHOR_ID.");
        }
    }

    public Optional < Author > findById(long authorId) throws SQLException
    {
        String sql = "SELECT AUTHOR_ID, AUTHOR_NAME, COUNTRY, BIRTH_DATE FROM AUTHORS WHERE AUTHOR_ID = ?";
        try(Connection con = DbConnection.get();
        PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setLong(1, authorId);
            try(ResultSet rs = ps.executeQuery())
            {
                if(rs.next())
                {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
    }

    public List < Author > findAll() throws SQLException
    {
        String sql = "SELECT AUTHOR_ID, AUTHOR_NAME, COUNTRY, BIRTH_DATE FROM AUTHORS ORDER BY AUTHOR_ID";
        List < Author > list = new ArrayList < > ();
        try(Connection con = DbConnection.get();
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery())
        {
            while(rs.next())
            {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List < Author > findAll(int limit, int offset) throws SQLException
    {
        String sql = "SELECT AUTHOR_ID, AUTHOR_NAME, COUNTRY, BIRTH_DATE FROM AUTHORS ORDER BY AUTHOR_ID OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        List < Author > list = new ArrayList < > ();
        try(Connection con = DbConnection.get();
        PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setInt(1, offset);
            ps.setInt(2, limit);
            try(ResultSet rs = ps.executeQuery())
            {
                while(rs.next())
                {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int countAll() throws SQLException
    {
        String sql = "SELECT COUNT(*) FROM AUTHORS";
        try(Connection con = DbConnection.get();
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery())
        {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public boolean update(Author author) throws SQLException
    {
        String sql = "UPDATE AUTHORS SET AUTHOR_NAME = ?, COUNTRY = ?, BIRTH_DATE = ? WHERE AUTHOR_ID = ?";
        try(Connection con = DbConnection.get();
        PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setString(1, author.authorName().trim());
            setOptionalString(ps, 2, author.country());
            if(author.birthDate() != null)
            {
                ps.setDate(3, Date.valueOf(author.birthDate()));
            }
            else
            {
                ps.setNull(3, Types.DATE);
            }
            ps.setLong(4, author.authorId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(long authorId) throws SQLException
    {
        String sql = "DELETE FROM AUTHORS WHERE AUTHOR_ID = ?";
        try(Connection con = DbConnection.get();
        PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setLong(1, authorId);
            return ps.executeUpdate() > 0;
        }
    }

    private void setOptionalString(PreparedStatement ps, int index, String value) throws SQLException
    {
        if(value == null || value.isBlank())
        {
            ps.setNull(index, Types.VARCHAR);
        }
        else
        {
            ps.setString(index, value.trim());
        }
    }

    private Author mapRow(ResultSet rs) throws SQLException
    {
        Date birthDate = rs.getDate("BIRTH_DATE");
        return new Author(rs.getLong("AUTHOR_ID"), rs.getString("AUTHOR_NAME"), rs.getString("COUNTRY"), birthDate != null ? birthDate.toLocalDate() : null);
    }
}
