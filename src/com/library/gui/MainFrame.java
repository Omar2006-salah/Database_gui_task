package com.library.gui;
import javax.swing. * ;
import java.awt. * ;

public class MainFrame extends JFrame
{
    private final JTabbedPane tabs = new JTabbedPane();
    public MainFrame()
    {
        super("Library Management");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        AuthorPanel a = new AuthorPanel();
        BookPanel b = new BookPanel();
        CategoryPanel c = new CategoryPanel();
        MemberPanel m = new MemberPanel();
        LoanPanel l = new LoanPanel(b);
        tabs.addTab("Authors", a);
        tabs.addTab("Books", b);
        tabs.addTab("Categories", c);
        tabs.addTab("Members", m);
        tabs.addTab("Loans", l);
        add(tabs, BorderLayout.CENTER);
        tabs.addChangeListener(e ->
        {
            Component x = tabs.getSelectedComponent();
            if(x instanceof AuthorPanel)((AuthorPanel) x).refresh();
            if(x instanceof BookPanel)((BookPanel) x).refresh();
            if(x instanceof CategoryPanel)((CategoryPanel) x).refresh();
            if(x instanceof MemberPanel)((MemberPanel) x).refresh();
            if(x instanceof LoanPanel)((LoanPanel) x).refresh();
        }
        );
    }
}
