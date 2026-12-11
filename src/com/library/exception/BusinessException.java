package com.library.exception;
/**
 * Thrown when a business rule or validation check fails.
 */
public class BusinessException extends RuntimeException
{
    public BusinessException(String message)
    {
        super(message);
    }

    public BusinessException(String message, Throwable cause)
    {
        super(message, cause);
    }
}
