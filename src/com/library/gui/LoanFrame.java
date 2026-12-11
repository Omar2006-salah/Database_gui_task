package com.library.gui;

/**
 * Independent window for managing Loans.
 */
public class LoanFrame extends EntityFrame
{
    public LoanFrame()
    {
        super("Loans", new LoanPanel());
    }
}
