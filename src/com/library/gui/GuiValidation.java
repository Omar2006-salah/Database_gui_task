package com.library.gui;

import com.library.exception.BusinessException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Shared GUI input validation helpers that throw BusinessException with clear messages.
 */
final class GuiValidation
{
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private GuiValidation()
    {
    }

    static String requireNonBlank(String value, String fieldName)
    {
        if(value == null || value.isBlank())
        {
            throw new BusinessException(fieldName + " is required.");
        }
        return value.trim();
    }

    static int parseInt(String value, String fieldName)
    {
        String trimmed = requireNonBlank(value, fieldName);
        try
        {
            return Integer.parseInt(trimmed);
        }
        catch(NumberFormatException e)
        {
            throw new BusinessException(fieldName + " must be a valid whole number.", e);
        }
    }

    static long parseLong(String value, String fieldName)
    {
        String trimmed = requireNonBlank(value, fieldName);
        try
        {
            return Long.parseLong(trimmed);
        }
        catch(NumberFormatException e)
        {
            throw new BusinessException(fieldName + " must be a valid whole number.", e);
        }
    }

    static BigDecimal parseOptionalBigDecimal(String value, String fieldName)
    {
        if(value == null || value.isBlank())
        {
            return null;
        }
        try
        {
            return new BigDecimal(value.trim());
        }
        catch(NumberFormatException e)
        {
            throw new BusinessException(fieldName + " must be a valid number.", e);
        }
    }

    static LocalDate parseOptionalDate(String value, String fieldName)
    {
        if(value == null || value.isBlank())
        {
            return null;
        }
        try
        {
            return LocalDate.parse(value.trim(), DATE_FORMAT);
        }
        catch(DateTimeParseException e)
        {
            throw new BusinessException(fieldName + " must use yyyy-MM-dd format.", e);
        }
    }
}
