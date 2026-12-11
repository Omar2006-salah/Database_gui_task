package com.library.service;

import com.library.exception.BusinessException;
import com.library.exception.DataAccessException;
import java.sql.SQLException;

final class SqlExceptionTranslator
{
    private SqlExceptionTranslator()
    {
    }

    static RuntimeException translate(SQLException e)
    {
        int code = Math.abs(e.getErrorCode());
        return switch(code)
        {
            case 1 -> new BusinessException("A record with the same value already exists (duplicate email or ISBN).", e);
            case 1400 -> new BusinessException("A required field is missing.", e);
            case 2266, 2292 -> new BusinessException("Cannot delete: this record is linked to other data.", e);
            case 2290 -> new BusinessException("A database check constraint was violated (invalid price, copies, status, or dates).", e);
            case 2291 -> new BusinessException("The referenced author, category, book, or member does not exist.", e);
            case 12899 -> new BusinessException("One of the entered values exceeds the maximum allowed length.", e);
            case 1017 -> new DataAccessException("Database authentication failed. Please check database credentials.", e);
            case 17002, 17008 -> new DataAccessException("Database connection error. Please ensure Oracle Database is running.", e);
            case 20001 -> new BusinessException("Book not found.", e);
            case 20002 -> new BusinessException("Member not found.", e);
            case 20011 -> new BusinessException("Author name cannot be empty.", e);
            case 20012 -> new BusinessException("Category name cannot be empty.", e);
            case 20013 -> new BusinessException("Book title cannot be empty.", e);
            case 20014 -> new BusinessException("Invalid email address (must contain '@').", e);
            case 20015 -> new BusinessException("Return date cannot be before borrow date.", e);
            default ->
            {
                String original = e.getMessage();
                String msg = (original != null && !original.isBlank())
                        ? "Database Error: " + original.trim()
                        : "Database Error: SQL error code " + code;
                yield new DataAccessException(msg, e);
            }
        };
    }
}
