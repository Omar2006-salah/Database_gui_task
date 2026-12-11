package com.library.gui;

/**
 * Independent window for managing Authors.
 */
public class AuthorFrame extends EntityFrame
{
    public AuthorFrame()
    {
        super("Authors", new AuthorPanel());
    }
}
