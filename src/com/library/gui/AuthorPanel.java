package com.library.gui;

import com.library.exception.BusinessException;
import com.library.model.Author;
import com.library.service.AuthorService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class AuthorPanel extends JPanel
{
    final AuthorService s = new AuthorService();
    final JTextField id = new JTextField(), name = new JTextField(), country = new JTextField(), date = new JTextField();
    final JTextField pageSizeField = new JTextField("10", 4);
    final DefaultTableModel model = new DefaultTableModel(new Object[] { "ID", "Name", "Country", "Birth Date" }, 0)
    {
        @Override
        public boolean isCellEditable(int row, int column)
        {
            return false;
        }
    };
    final JTable table = new JTable(model);
    final JLabel pageLabel = new JLabel("Page 1 of 1");
    final JButton back = new JButton("Back"), next = new JButton("Next");
    List<Author> rows = List.of();
    int page;
    int pageSize = 10;
    int totalCount;
    Author loaded;

    public AuthorPanel()
    {
        setLayout(new BorderLayout());
        JPanel f = new JPanel(new GridBagLayout());
        String[] labels = { "ID", "Name", "Country", "Birth date" };
        JTextField[] fs = { id, name, country, date };
        for(int i = 0; i < 4; i++)
        {
            JLabel label = new JLabel(labels[i]);
            label.setHorizontalAlignment(SwingConstants.LEFT);
            f.add(label, g(i, 0, false));
            f.add(fs[i], g(i, 1, true));
        }

        JPanel b = new JPanel(new FlowLayout(FlowLayout.CENTER));
        for(String x : new String[] { "New", "Add", "Update", "Delete", "Refresh", "Find by ID" })
        {
            JButton q = new JButton(x);
            b.add(q);
            q.addActionListener(e -> act(x));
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
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(b, BorderLayout.SOUTH);
        id.setEditable(false);

        table.getSelectionModel().addListSelectionListener(e ->
        {
            if(!e.getValueIsAdjusting() && table.getSelectedRow() >= 0)
            {
                loaded = rows.get(table.convertRowIndexToModel(table.getSelectedRow()));
                fill();
            }
        });
        refresh();
    }

    GridBagConstraints g(int row, int column, boolean field)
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
        id.setText("" + loaded.authorId());
        name.setText(loaded.authorName());
        country.setText(v(loaded.country()));
        date.setText(v(loaded.birthDate()));
    }

    String v(Object x)
    {
        return x == null ? "" : x.toString();
    }

    int readPageSize()
    {
        int size = GuiValidation.parseInt(pageSizeField.getText(), "Page size");
        if(size < 1) throw new BusinessException("Page size must be at least 1.");
        return size;
    }

    void act(String x)
    {
        try
        {
            if(x.equals("New"))
            {
                loaded = null;
                table.clearSelection();
                id.setText("");
                name.setText("");
                country.setText("");
                date.setText("");
            }
            else if(x.equals("Refresh"))
            {
                int newSize = readPageSize();
                if(newSize != pageSize) page = 0;
                pageSize = newSize;
                refresh();
            }
            else if(x.equals("Add"))
            {
                String authorName = GuiValidation.requireNonBlank(name.getText(), "Author name");
                LocalDate birthDate = GuiValidation.parseOptionalDate(date.getText(), "Birth date");
                work(() -> s.add(new Author(null, authorName, country.getText(), birthDate)));
            }
            else if(x.equals("Update") && loaded != null)
            {
                String authorName = GuiValidation.requireNonBlank(name.getText(), "Author name");
                LocalDate birthDate = GuiValidation.parseOptionalDate(date.getText(), "Birth date");
                work(() -> s.update(new Author(loaded.authorId(), authorName, country.getText(), birthDate)));
            }
            else if(x.equals("Delete") && loaded != null)
            {
                work(() -> s.delete(loaded.authorId()));
            }
            else if(x.equals("Find by ID"))
            {
                String input = JOptionPane.showInputDialog(this, "Author ID");
                if(input == null) return;
                long searchId = GuiValidation.parseLong(input, "Author ID");
                setPaginationEnabled(false);
                new SwingWorker<Author, Void>()
                {
                    protected Author doInBackground() { return s.findById(searchId); }
                    protected void done()
                    {
                        try
                        {
                            loaded = get();
                            fill();
                        }
                        catch(Exception e)
                        {
                            GuiErrors.show(AuthorPanel.this, e);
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
                    GuiErrors.show(AuthorPanel.this, e);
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
                return new PageData(s.findAll(limit, offset), s.countAll());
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
                    render();
                }
                catch(Exception e)
                {
                    GuiErrors.show(AuthorPanel.this, e);
                    setPaginationEnabled(true);
                }
            }
        }.execute();
    }

    int pageCount() { return Math.max(1, (totalCount + pageSize - 1) / pageSize); }

    void render()
    {
        model.setRowCount(0);
        for(Author a : rows)
        {
            model.addRow(new Object[] { a.authorId(), a.authorName(), a.country(), a.birthDate() });
        }
        pageLabel.setText("Page " + (page + 1) + " of " + pageCount());
        setPaginationEnabled(true);
    }

    void setPaginationEnabled(boolean enabled)
    {
        back.setEnabled(enabled && page > 0);
        next.setEnabled(enabled && page + 1 < pageCount());
    }

    record PageData(List<Author> rows, int totalCount) {}
}
