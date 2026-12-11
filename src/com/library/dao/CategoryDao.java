package com.library.dao;
import com.library.config.DbConnection;
import com.library.model.Category;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategoryDao
{
    public long insert(Category category) throws SQLException
    {
        String sql = "INSERT INTO CATEGORIES (CATEGORY_NAME, DESCRIPTION) VALUES (?, ?)";
        try(Connection con = DbConnection.get();
        PreparedStatement ps = con.prepareStatement(sql, new String[]
        {
            "CATEGORY_ID"
        }
        ))
        {
            ps.setString(1, category.categoryName());
            ps.setString(2, category.description());
            ps.executeUpdate();
            try(ResultSet keys = ps.getGeneratedKeys())
            {
                if(keys.next())
                {
                    return keys.getLong(1);
                }
            }
            throw new SQLException("Failed to retrieve generated CATEGORY_ID.");
        }
    }

    public Optional < Category > findById(long categoryId) throws SQLException
    {
        String sql = "SELECT CATEGORY_ID, CATEGORY_NAME, DESCRIPTION FROM CATEGORIES WHERE CATEGORY_ID = ?";
        try(Connection con = DbConnection.get();
        PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setLong(1, categoryId);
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

    public List < Category > findAll() throws SQLException
    {
        String sql = "SELECT CATEGORY_ID, CATEGORY_NAME, DESCRIPTION FROM CATEGORIES ORDER BY CATEGORY_ID";
        List < Category > list = new ArrayList < > ();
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

    public List < Category > findAll(int limit, int offset) throws SQLException
    {
        String sql = "SELECT CATEGORY_ID, CATEGORY_NAME, DESCRIPTION FROM CATEGORIES ORDER BY CATEGORY_ID OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        List < Category > list = new ArrayList < > ();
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
        String sql = "SELECT COUNT(*) FROM CATEGORIES";
        try(Connection con = DbConnection.get();
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery())
        {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public boolean update(Category category) throws SQLException
    {
        String sql = "UPDATE CATEGORIES SET CATEGORY_NAME = ?, DESCRIPTION = ? WHERE CATEGORY_ID = ?";
        try(Connection con = DbConnection.get();
        PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setString(1, category.categoryName());
            ps.setString(2, category.description());
            ps.setLong(3, category.categoryId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(long categoryId) throws SQLException
    {
        String sql = "DELETE FROM CATEGORIES WHERE CATEGORY_ID = ?";
        try(Connection con = DbConnection.get();
        PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setLong(1, categoryId);
            return ps.executeUpdate() > 0;
        }
    }

    private Category mapRow(ResultSet rs) throws SQLException
    {
        return new Category(rs.getLong("CATEGORY_ID"), rs.getString("CATEGORY_NAME"), rs.getString("DESCRIPTION"));
    }
}
