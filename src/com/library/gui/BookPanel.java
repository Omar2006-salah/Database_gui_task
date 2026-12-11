package com.library.gui;
import com.library.model. * ;
import com.library.service. * ;
import javax.swing. * ;
import javax.swing.table.DefaultTableModel;
import java.awt. * ;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class BookPanel extends JPanel
{
    final BookService s = new BookService();
    final AuthorService as = new AuthorService();
    final CategoryService cs = new CategoryService();
    final JTextField isbn = new JTextField(), title = new JTextField(), date = new JTextField(), price = new JTextField(), copies = new JTextField();
    final JComboBox < String > author = new JComboBox < > (), category = new JComboBox < > ();
    final DefaultTableModel m = new DefaultTableModel(new Object[]
    {
        "ISBN", "Title", "Author", "Category", "Price", "Available", "Publish Date"
    }
    , 0);
    final JTable t = new JTable(m);
    Book x;
    public BookPanel()
    {
        setLayout(new BorderLayout());
        JPanel f = new JPanel(new GridLayout(2, 10));
        for(Object z : new Object[]
        {
            "ISBN", isbn, "Title", title, "Author", author, "Category", category, "Date", date, "Price", price, "Available", copies
        }
        )
        {
            if(z instanceof String) f.add(new JLabel((String) z));
            else f.add((Component) z);
        }
        JPanel b = new JPanel();
        for(String z : new String[]
        {
            "New", "Add", "Update", "Delete", "Refresh", "Find by ID", "Add copies"
        }
        )
        {
            JButton q = new JButton(z);
            b.add(q);
            q.addActionListener(e -> act(z));
        }
        add(f, BorderLayout.NORTH);
        add(new JScrollPane(t), BorderLayout.CENTER);
        add(b, BorderLayout.SOUTH);
        t.getSelectionModel().addListSelectionListener(e ->
        {
            if(!e.getValueIsAdjusting() && t.getSelectedRow() >= 0)
            {
                x = s.findAll().get(t.getSelectedRow());
                fill();
            }
        }
        );
        refresh();
    }

    void fill()
    {
        isbn.setText(x.isbn());
        isbn.setEditable(false);
        title.setText(x.bookTitle());
        date.setText(v(x.publishDate()));
        price.setText(v(x.price()));
        copies.setText("" + x.availableCopies());
        select(author, "" + x.authorId());
        select(category, "" + x.categoryId());
    }

    void select(JComboBox < String > c, String id)
    {
        for(int i = 0; i < c.getItemCount(); i++) if(c.getItemAt(i).startsWith(id + " -") || c.getItemAt(i).equals(id)) c.setSelectedIndex(i);
    }

    String id(JComboBox < String > c)
    {
        String v = (String) c.getSelectedItem();
        return v == null ? "" : v.split(" - ")[0];
    }

    String v(Object z)
    {
        return z == null ? "" : z.toString();
    }

    void act(String z)
    {
        try
        {
            if(z.equals("New"))
            {
                x = null;
                isbn.setEditable(true);
                isbn.setText("");
                title.setText("");
                date.setText("");
                price.setText("");
                copies.setText("");
            }
            else if(z.equals("Refresh")) refresh();
            else if(z.equals("Add")) work(() -> s.add(new Book(isbn.getText(), title.getText(), Long.parseLong(id(author)), Long.parseLong(id(category)), date.getText().isBlank() ? null : LocalDate.parse(date.getText()), price.getText().isBlank() ? null : new BigDecimal(price.getText()), Integer.parseInt(copies.getText()))));
            else if(z.equals("Update") && x != null) work(() -> s.update(new Book(x.isbn(), title.getText(), Long.parseLong(id(author)), Long.parseLong(id(category)), date.getText().isBlank() ? null : LocalDate.parse(date.getText()), price.getText().isBlank() ? null : new BigDecimal(price.getText()), Integer.parseInt(copies.getText()))));
            else if(z.equals("Delete") && x != null) work(() -> s.deleteByIsbn(x.isbn()));
            else if(z.equals("Add copies") && x != null) work(() -> s.addCopies(x.isbn(), Integer.parseInt(copies.getText())));
            else if(z.equals("Find by ID")) work(() ->
            {
                x = s.findByIsbn(isbn.getText());
                fill();
            }
            );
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
                    GuiErrors.show(BookPanel.this, e);
                }
            }
        }
        .execute();
    }

    public void refresh()
    {
        new SwingWorker < List < Book >, Void > ()
        {
            protected List < Book > doInBackground()
            {
                return s.findAll();
            }
            protected void done()
            {
                try
                {
                    m.setRowCount(0);
                    for(Book b : get()) m.addRow(new Object[]
                    {
                        b.isbn(), b.bookTitle(), b.authorId(), b.categoryId(), b.price(), b.availableCopies(), b.publishDate()
                    }
                    );
                    author.removeAllItems();
                    for(Author a : as.findAll()) author.addItem(a.authorId() + " - " + a.authorName());
                    category.removeAllItems();
                    for(Category c : cs.findAll()) category.addItem(c.categoryId() + " - " + c.categoryName());
                }
                catch(Exception e)
                {
                    GuiErrors.show(BookPanel.this, e);
                }
            }
        }
        .execute();
    }
}
