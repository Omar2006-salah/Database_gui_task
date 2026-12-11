package com.library.dao;
import com.library.config.DbConnection;
import com.library.model.Member;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MemberDao
{
    public long insert(Member member) throws SQLException
    {
        String sql = "INSERT INTO MEMBERS (MEMBER_NAME, EMAIL, PHONE, ADDRESS, JOIN_DATE, STATUS) " + "VALUES (?, ?, ?, ?, COALESCE(?, SYSDATE), COALESCE(?, 'ACTIVE'))";
        try(Connection con = DbConnection.get();
        PreparedStatement ps = con.prepareStatement(sql, new String[]
        {
            "MEMBER_ID"
        }
        ))
        {
            ps.setString(1, member.memberName());
            ps.setString(2, member.email());
            ps.setString(3, member.phone());
            ps.setString(4, member.address());
            if(member.joinDate() != null)
            {
                ps.setDate(5, Date.valueOf(member.joinDate()));
            }
            else
            {
                ps.setNull(5, Types.DATE);
            }
            ps.setString(6, member.status());
            ps.executeUpdate();
            try(ResultSet keys = ps.getGeneratedKeys())
            {
                if(keys.next())
                {
                    return keys.getLong(1);
                }
            }
            throw new SQLException("Failed to retrieve generated MEMBER_ID.");
        }
    }

    public Optional < Member > findById(long memberId) throws SQLException
    {
        try(Connection con = DbConnection.get())
        {
            return findById(con, memberId);
        }
    }

    public Optional < Member > findById(Connection con, long memberId) throws SQLException
    {
        String sql = "SELECT MEMBER_ID, MEMBER_NAME, EMAIL, PHONE, ADDRESS, JOIN_DATE, STATUS " + "FROM MEMBERS WHERE MEMBER_ID = ?";
        try(PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setLong(1, memberId);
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

    public List < Member > findAll() throws SQLException
    {
        String sql = "SELECT MEMBER_ID, MEMBER_NAME, EMAIL, PHONE, ADDRESS, JOIN_DATE, STATUS " + "FROM MEMBERS ORDER BY MEMBER_ID";
        List < Member > list = new ArrayList < > ();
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

    public List < Member > findAll(int limit, int offset) throws SQLException
    {
        String sql = "SELECT MEMBER_ID, MEMBER_NAME, EMAIL, PHONE, ADDRESS, JOIN_DATE, STATUS " +
                     "FROM MEMBERS ORDER BY MEMBER_ID OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        List < Member > list = new ArrayList < > ();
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
        String sql = "SELECT COUNT(*) FROM MEMBERS";
        try(Connection con = DbConnection.get();
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery())
        {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public boolean update(Member member) throws SQLException
    {
        String sql = "UPDATE MEMBERS SET MEMBER_NAME = ?, EMAIL = ?, PHONE = ?, ADDRESS = ?, STATUS = ? " + "WHERE MEMBER_ID = ?";
        try(Connection con = DbConnection.get();
        PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setString(1, member.memberName());
            ps.setString(2, member.email());
            ps.setString(3, member.phone());
            ps.setString(4, member.address());
            ps.setString(5, member.status());
            ps.setLong(6, member.memberId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(long memberId) throws SQLException
    {
        String sql = "DELETE FROM MEMBERS WHERE MEMBER_ID = ?";
        try(Connection con = DbConnection.get();
        PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setLong(1, memberId);
            return ps.executeUpdate() > 0;
        }
    }

    private Member mapRow(ResultSet rs) throws SQLException
    {
        Date joinDate = rs.getDate("JOIN_DATE");
        return new Member(rs.getLong("MEMBER_ID"), rs.getString("MEMBER_NAME"), rs.getString("EMAIL"), rs.getString("PHONE"), rs.getString("ADDRESS"), joinDate != null ? joinDate.toLocalDate() : null, rs.getString("STATUS"));
    }
}
