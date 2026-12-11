package com.library.gui;
import javax.swing. * ;

public final class GuiMain
{
    private GuiMain()
    {

    }

    public static void main(String[] a)
    {
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> SwingUtilities.invokeLater(() -> GuiErrors.show(null, e)));
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
