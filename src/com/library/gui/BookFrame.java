package com.library.gui;

/**
 * Independent window for managing Books.
 */
public class BookFrame extends EntityFrame
{
    public BookFrame()
    {
        super("Books", new BookPanel());
    }
}
