package com.library.gui;
import com.library.model. * ;
import com.library.service. * ;
import javax.swing. * ;
import javax.swing.table.DefaultTableModel;
import java.awt. * ;
import java.time.LocalDate;
import java.util.List;

public class LoanPanel extends JPanel
{
    final LoanService s = new LoanService();
    final BookService bs = new BookService();
    final MemberService ms = new MemberService();
    final JComboBox < String > book = new JComboBox < > (), member = new JComboBox < > ();
    final JTextField days = new JTextField("14");
    final DefaultTableModel m = new DefaultTableModel(new Object[]
    {
        "Loan ID", "Book ISBN", "Member ID", "Borrow Date", "Due Date", "Return Date", "Status"
    }
    , 0);
    final JTable t = new JTable(m);
    final BookPanel books;
    Loan selected;
    public LoanPanel(BookPanel b)
    {
        books = b;
        setLayout(new BorderLayout());
        JPanel f = new JPanel(new GridLayout(1, 6));
        f.add(new JLabel("Book"));
        f.add(book);
        f.add(new JLabel("Member"));
        f.add(member);
        f.add(new JLabel("Loan days"));
        f.add(days);
        JPanel p = new JPanel();
        for(String z : new String[]
        {
            "New", "Add", "Update", "Delete", "Refresh", "Find by ID", "Borrow", "Return"
        }
        )
        {
            JButton q = new JButton(z);
            p.add(q);
            q.addActionListener(e -> act(z));
        }
        add(f, BorderLayout.NORTH);
        add(new JScrollPane(t), BorderLayout.CENTER);
        add(p, BorderLayout.SOUTH);
        t.getSelectionModel().addListSelectionListener(e ->
        {
            if(!e.getValueIsAdjusting() && t.getSelectedRow() >= 0) selected = s.findAll().get(t.getSelectedRow());
        }
        );
        refresh();
    }

    String val(JComboBox < String > c)
    {
        String v = (String) c.getSelectedItem();
        return v == null ? "" : v.split(" - ")[0];
    }

    void act(String z)
    {
        try
        {
            if(z.equals("Refresh")) refresh();
            else if(z.equals("Borrow")) work(() ->
            {
                s.borrow(val(book), Long.parseLong(val(member)));
                books.refresh();
            }
            );
            else if(z.equals("Return") && selected != null && selected.returnDate() == null) work(() ->
            {
                s.returnLoan(selected.loanId());
                books.refresh();
            }
            );
            else if(z.equals("Find by ID")) work(() -> selected = s.findById(Long.parseLong(JOptionPane.showInputDialog(this, "Loan ID"))));
        }
        catch(Exception e)
        {
            GuiErrors.show(this, e);
        }
    }

    void work(Runnable r)
    {
        new SwingWorker < Void, Void > ()
        {
            protected Void doInBackground()
            {
                r.run();
                return null;
            }
            protected void done()
            {
                try
                {
                    get();
                    refresh();
                }
                catch(Exception e)
                {
                    GuiErrors.show(LoanPanel.this, e);
                }
            }
        }
        .execute();
    }

    public void refresh()
    {
        new SwingWorker < List < Loan >, Void > ()
        {
            protected List < Loan > doInBackground()
            {
                return s.findAll();
            }
            protected void done()
            {
                try
                {
                    m.setRowCount(0);
                    for(Loan l : get()) m.addRow(new Object[]
                    {
                        l.loanId(), l.bookIsbn(), l.memberId(), l.borrowDate(), l.dueDate(), l.returnDate(), s.computeStatus(l)
                    }
                    );
                    book.removeAllItems();
                    for(Book b : bs.findAll()) book.addItem(b.isbn() + " - " + b.bookTitle());
                    member.removeAllItems();
                    for(Member x : ms.findAll()) member.addItem(x.memberId() + " - " + x.memberName());
                }
                catch(Exception e)
                {
                    GuiErrors.show(LoanPanel.this, e);
                }
            }
        }
        .execute();
    }
}
