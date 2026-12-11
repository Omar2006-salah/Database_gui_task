package com.library.exception;
/**
 * Thrown when an unexpected database error occurs.
 */
public class DataAccessException extends RuntimeException
{
    public DataAccessException(String message, Throwable cause)
    {
        super(message, cause);
    }
}
