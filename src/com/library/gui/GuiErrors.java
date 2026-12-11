package com.library.gui;
import com.library.exception. * ;
import javax.swing. * ;
import java.awt. * ;

public final class GuiErrors
{
    public static final boolean DEBUG = false;
    private GuiErrors()
    {
    }

    public static void show(Component p, Throwable t)
    {
        Throwable x = t instanceof java.util.concurrent.ExecutionException && t.getCause() != null ? t.getCause() : t;
        String m = x instanceof BusinessException || x instanceof DataAccessException ? x.getMessage() : "Unexpected error, please try again.";
        JOptionPane.showMessageDialog(p, m, "Library", x instanceof BusinessException ? JOptionPane.WARNING_MESSAGE : JOptionPane.ERROR_MESSAGE);
        if(DEBUG) x.printStackTrace();
    }
}
