package com.library.dao;

import com.library.config.DbConnection;
import com.library.model.Loan;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LoanDao {

    public long insert(Loan loan) throws SQLException {
        try (Connection con = DbConnection.get()) {
            return insert(con, loan);
        }
    }

    public long insert(Connection con, Loan loan) throws SQLException {
        String sql = "INSERT INTO LOANS (BOOK_ID, MEMBER_ID, BORROW_DATE, DUE_DATE, RETURN_DATE) "
                   + "VALUES (?, ?, COALESCE(?, SYSDATE), ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, new String[]{"LOAN_ID"})) {
            ps.setLong(1, loan.bookId());
            ps.setLong(2, loan.memberId());
            if (loan.borrowDate() != null) {
                ps.setDate(3, Date.valueOf(loan.borrowDate()));
            } else {
                ps.setNull(3, Types.DATE);
            }
            ps.setDate(4, Date.valueOf(loan.dueDate()));
            if (loan.returnDate() != null) {
                ps.setDate(5, Date.valueOf(loan.returnDate()));
            } else {
                ps.setNull(5, Types.DATE);
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            throw new SQLException("Failed to retrieve generated LOAN_ID.");
        }
    }

    public Optional<Loan> findById(long loanId) throws SQLException {
        try (Connection con = DbConnection.get()) {
            return findById(con, loanId);
        }
    }

    public Optional<Loan> findById(Connection con, long loanId) throws SQLException {
        String sql = "SELECT LOAN_ID, BOOK_ID, MEMBER_ID, BORROW_DATE, DUE_DATE, RETURN_DATE "
                   + "FROM LOANS WHERE LOAN_ID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, loanId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
    }

    public List<Loan> findAll() throws SQLException {
        String sql = "SELECT LOAN_ID, BOOK_ID, MEMBER_ID, BORROW_DATE, DUE_DATE, RETURN_DATE "
                   + "FROM LOANS ORDER BY LOAN_ID";
        List<Loan> list = new ArrayList<>();
        try (Connection con = DbConnection.get();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public boolean update(Loan loan) throws SQLException {
        String sql = "UPDATE LOANS SET BOOK_ID = ?, MEMBER_ID = ?, BORROW_DATE = ?, DUE_DATE = ?, RETURN_DATE = ? "
                   + "WHERE LOAN_ID = ?";
        try (Connection con = DbConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, loan.bookId());
            ps.setLong(2, loan.memberId());
            if (loan.borrowDate() != null) {
                ps.setDate(3, Date.valueOf(loan.borrowDate()));
            } else {
                ps.setNull(3, Types.DATE);
            }
            ps.setDate(4, Date.valueOf(loan.dueDate()));
            if (loan.returnDate() != null) {
                ps.setDate(5, Date.valueOf(loan.returnDate()));
            } else {
                ps.setNull(5, Types.DATE);
            }
            ps.setLong(6, loan.loanId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(long loanId) throws SQLException {
        String sql = "DELETE FROM LOANS WHERE LOAN_ID = ?";
        try (Connection con = DbConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, loanId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hasOpenLoanForMember(Connection con, long memberId) throws SQLException {
        String sql = "SELECT 1 FROM LOANS WHERE MEMBER_ID = ? AND RETURN_DATE IS NULL";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int markReturned(Connection con, long loanId) throws SQLException {
        String sql = "UPDATE LOANS SET RETURN_DATE = SYSDATE WHERE LOAN_ID = ? AND RETURN_DATE IS NULL";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, loanId);
            return ps.executeUpdate();
        }
    }

    private Loan mapRow(ResultSet rs) throws SQLException {
        Date borrowDate = rs.getDate("BORROW_DATE");
        Date dueDate = rs.getDate("DUE_DATE");
        Date returnDate = rs.getDate("RETURN_DATE");
        return new Loan(
                rs.getLong("LOAN_ID"),
                rs.getLong("BOOK_ID"),
                rs.getLong("MEMBER_ID"),
                borrowDate != null ? borrowDate.toLocalDate() : null,
                dueDate != null ? dueDate.toLocalDate() : null,
                returnDate != null ? returnDate.toLocalDate() : null
        );
    }
}
