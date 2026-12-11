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
        int code = e.getErrorCode();
        return switch(code)
        {
            case 1 -> new BusinessException("A record with the same value already exists (email or ISBN).", e);
            case 2291 -> new BusinessException("The referenced author/category/book/member does not exist.", e);
            case 1400 -> new BusinessException("A required field is missing.", e);
            case 2290 -> new BusinessException("Return date cannot be before borrow date.", e);
            case 2292, 2266 -> new BusinessException("Cannot delete: this record is linked to other data.", e);
            default -> new DataAccessException("Unable to complete the database operation. Please check your input or database connection and try again.", e);
        }
        ;
    }
}
