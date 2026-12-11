package com.library.gui;

import com.library.exception.BusinessException;
import com.library.exception.DataAccessException;
import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeParseException;
import java.util.concurrent.ExecutionException;

public final class GuiErrors
{
    private GuiErrors()
    {
    }

    public static void show(Component parent, Throwable t)
    {
        Throwable cause = unwrap(t);
        cause.printStackTrace(System.err);

        String message;
        int messageType;

        if(cause instanceof BusinessException)
        {
            message = nonBlankOr(cause.getMessage(), "Validation or business rule error.");
            messageType = JOptionPane.WARNING_MESSAGE;
        }
        else if(cause instanceof DataAccessException)
        {
            message = nonBlankOr(cause.getMessage(), "Database error occurred. Please check your connection and try again.");
            messageType = JOptionPane.ERROR_MESSAGE;
        }
        else if(cause instanceof NumberFormatException)
        {
            message = "Please enter a valid number.";
            messageType = JOptionPane.WARNING_MESSAGE;
        }
        else if(cause instanceof DateTimeParseException)
        {
            message = "Please enter a valid date in yyyy-MM-dd format.";
            messageType = JOptionPane.WARNING_MESSAGE;
        }
        else
        {
            message = nonBlankOr(cause.getMessage(), "Unexpected error, please try again.");
            messageType = JOptionPane.ERROR_MESSAGE;
        }

        JOptionPane.showMessageDialog(parent, message, "Library", messageType);
    }

    private static Throwable unwrap(Throwable t)
    {
        Throwable current = t;
        while(current instanceof ExecutionException && current.getCause() != null)
        {
            current = current.getCause();
        }
        return current;
    }

    private static String nonBlankOr(String value, String fallback)
    {
        return (value != null && !value.isBlank()) ? value : fallback;
    }
}
