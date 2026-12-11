package com.library.gui;

import com.library.exception.BusinessException;
import com.library.model.*;
import com.library.service.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class BookPanel extends JPanel
{
    final BookService s = new BookService();
    final AuthorService as = new AuthorService();
    final CategoryService cs = new CategoryService();
    final JTextField isbn = new JTextField(), title = new JTextField(), date = new JTextField(), price = new JTextField(), copies = new JTextField();
    final JTextField pageSizeField = new JTextField("10", 4);
    final JComboBox<String> author = new JComboBox<>(), category = new JComboBox<>();
    final DefaultTableModel m = new DefaultTableModel(
            new Object[] { "ISBN", "Title", "Author", "Category", "Price", "Available", "Publish Date" }, 0)
    {
        @Override
        public boolean isCellEditable(int row, int column)
        {
            return false;
        }
    };
    final JTable t = new JTable(m);
    final JLabel pageLabel = new JLabel("Page 1 of 1");
    final JButton back = new JButton("Back"), next = new JButton("Next");
    List<Book> rows = List.of();
    int page;
    int pageSize = 10;
    int totalCount;
    Book x;

    public BookPanel()
    {
        setLayout(new BorderLayout());
        JPanel f = new JPanel(new GridBagLayout());
        Object[][] fields =
        {
            { "ISBN", isbn }, { "Title", title }, { "Author", author }, { "Category", category },
            { "Date", date }, { "Price", price }, { "Available", copies }
        };
        for(int i = 0; i < fields.length; i++)
        {
            JLabel label = new JLabel((String) fields[i][0]);
            label.setHorizontalAlignment(SwingConstants.LEFT);
            f.add(label, formConstraints(i, 0, false));
            f.add((Component) fields[i][1], formConstraints(i, 1, true));
        }

        JPanel b = new JPanel(new FlowLayout(FlowLayout.CENTER));
        for(String z : new String[] { "New", "Add", "Update", "Delete", "Refresh", "Find by ID", "Add copies" })
        {
            JButton q = new JButton(z);
            b.add(q);
            q.addActionListener(e -> act(z));
        }
        b.add(new JLabel("Page Size:"));
        b.add(pageSizeField);
        pageSizeField.addActionListener(e -> act("Refresh"));
        b.add(back);
        b.add(pageLabel);
        b.add(next);
        back.addActionListener(e -> { if(page > 0) { page--; refresh(); } });
        next.addActionListener(e -> { if(page + 1 < pageCount()) { page++; refresh(); } });

        add(f, BorderLayout.NORTH);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        add(new JScrollPane(t), BorderLayout.CENTER);
        add(b, BorderLayout.SOUTH);

        t.getSelectionModel().addListSelectionListener(e ->
        {
            if(!e.getValueIsAdjusting() && t.getSelectedRow() >= 0)
            {
                x = rows.get(t.convertRowIndexToModel(t.getSelectedRow()));
                fill();
            }
        });
        refresh();
    }

    GridBagConstraints formConstraints(int row, int column, boolean field)
    {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = column;
        c.gridy = row;
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        if(field)
        {
            c.fill = GridBagConstraints.HORIZONTAL;
            c.weightx = 1.0;
        }
        return c;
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

    void select(JComboBox<String> c, String id)
    {
        for(int i = 0; i < c.getItemCount(); i++)
        {
            if(c.getItemAt(i).startsWith(id + " -") || c.getItemAt(i).equals(id)) c.setSelectedIndex(i);
        }
    }

    String id(JComboBox<String> c)
    {
        String v = (String) c.getSelectedItem();
        return v == null ? "" : v.split(" - ")[0];
    }

    String v(Object z)
    {
        return z == null ? "" : z.toString();
    }

    int readPageSize()
    {
        int size = GuiValidation.parseInt(pageSizeField.getText(), "Page size");
        if(size < 1) throw new BusinessException("Page size must be at least 1.");
        return size;
    }

    Book parseBookFromForm(String bookIsbn)
    {
        String validIsbn = GuiValidation.requireNonBlank(bookIsbn, "ISBN");
        String validTitle = GuiValidation.requireNonBlank(title.getText(), "Book title");
        long authorId = GuiValidation.parseLong(id(author), "Author");
        long categoryId = GuiValidation.parseLong(id(category), "Category");
        LocalDate publishDate = GuiValidation.parseOptionalDate(date.getText(), "Publish date");
        BigDecimal bookPrice = GuiValidation.parseOptionalBigDecimal(price.getText(), "Price");
        int availableCopies = GuiValidation.parseInt(copies.getText(), "Available copies");
        return new Book(validIsbn, validTitle, authorId, categoryId, publishDate, bookPrice, availableCopies);
    }

    void act(String z)
    {
        try
        {
            if(z.equals("New"))
            {
                x = null;
                t.clearSelection();
                isbn.setEditable(true);
                isbn.setText("");
                title.setText("");
                date.setText("");
                price.setText("");
                copies.setText("");
            }
            else if(z.equals("Refresh"))
            {
                int newSize = readPageSize();
                if(newSize != pageSize) page = 0;
                pageSize = newSize;
                refresh();
            }
            else if(z.equals("Add"))
            {
                Book book = parseBookFromForm(isbn.getText());
                work(() -> s.add(book));
            }
            else if(z.equals("Update") && x != null)
            {
                Book book = parseBookFromForm(x.isbn());
                work(() -> s.update(book));
            }
            else if(z.equals("Delete") && x != null) work(() -> s.deleteByIsbn(x.isbn()));
            else if(z.equals("Add copies") && x != null)
            {
                int amount = GuiValidation.parseInt(copies.getText(), "Copies to add");
                if(amount <= 0) throw new BusinessException("Copies to add must be > 0.");
                work(() -> s.addCopies(x.isbn(), amount));
            }
            else if(z.equals("Find by ID"))
            {
                String searchIsbn = isbn.getText().trim();
                if(searchIsbn.isBlank())
                {
                    String input = JOptionPane.showInputDialog(this, "Book ISBN");
                    if(input == null) return;
                    searchIsbn = GuiValidation.requireNonBlank(input, "ISBN");
                }
                final String targetIsbn = searchIsbn;
                setPaginationEnabled(false);
                new SwingWorker<Book, Void>()
                {
                    protected Book doInBackground() { return s.findByIsbn(targetIsbn); }
                    protected void done()
                    {
                        try
                        {
                            x = get();
                            fill();
                        }
                        catch(Exception e)
                        {
                            GuiErrors.show(BookPanel.this, e);
                        }
                        finally
                        {
                            setPaginationEnabled(true);
                        }
                    }
                }.execute();
            }
        }
        catch(Exception e)
        {
            GuiErrors.show(this, e);
        }
    }

    void work(Runnable r)
    {
        setPaginationEnabled(false);
        new SwingWorker<Void, Void>()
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
                    setPaginationEnabled(true);
                }
            }
        }.execute();
    }

    public void refresh()
    {
        final int limit;
        try
        {
            limit = readPageSize();
            if(limit != pageSize) page = 0;
            pageSize = limit;
        }
        catch(BusinessException e)
        {
            GuiErrors.show(this, e);
            return;
        }
        final int offset = page * limit;
        setPaginationEnabled(false);
        new SwingWorker<PageData, Void>()
        {
            protected PageData doInBackground()
            {
                return new PageData(s.findAll(limit, offset), s.countAll(), as.findAll(), cs.findAll());
            }
            protected void done()
            {
                try
                {
                    PageData data = get();
                    totalCount = data.totalCount();
                    if(page >= pageCount())
                    {
                        page = Math.max(0, pageCount() - 1);
                        refresh();
                        return;
                    }
                    rows = data.rows();
                    author.removeAllItems();
                    for(Author a : data.authors()) author.addItem(a.authorId() + " - " + a.authorName());
                    category.removeAllItems();
                    for(Category c : data.categories()) category.addItem(c.categoryId() + " - " + c.categoryName());
                    render();
                }
                catch(Exception e)
                {
                    GuiErrors.show(BookPanel.this, e);
                    setPaginationEnabled(true);
                }
            }
        }.execute();
    }

    int pageCount() { return Math.max(1, (totalCount + pageSize - 1) / pageSize); }

    void render()
    {
        m.setRowCount(0);
        for(Book b : rows)
        {
            m.addRow(new Object[] { b.isbn(), b.bookTitle(), b.authorId(), b.categoryId(), b.price(), b.availableCopies(), b.publishDate() });
        }
        pageLabel.setText("Page " + (page + 1) + " of " + pageCount());
        setPaginationEnabled(true);
    }

    void setPaginationEnabled(boolean enabled)
    {
        back.setEnabled(enabled && page > 0);
        next.setEnabled(enabled && page + 1 < pageCount());
    }

    record PageData(List<Book> rows, int totalCount, List<Author> authors, List<Category> categories) {}
}
