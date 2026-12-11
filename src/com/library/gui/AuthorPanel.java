package com.library.gui;
import com.library.model.Author;
import com.library.service.AuthorService;
import javax.swing. * ;
import javax.swing.table.DefaultTableModel;
import java.awt. * ;
import java.time.LocalDate;
import java.util.List;

public class AuthorPanel extends JPanel
{
    static final int PAGE_SIZE = 10;
    final AuthorService s = new AuthorService();
    final JTextField id = new JTextField(), name = new JTextField(), country = new JTextField(), date = new JTextField();
    final DefaultTableModel model = new DefaultTableModel(new Object[]
    {
        "ID", "Name", "Country", "Birth Date"
    }
    , 0);
    final JTable table = new JTable(model);
    final JLabel pageLabel = new JLabel("Page 1 of 1");
    final JButton back = new JButton("Back"), next = new JButton("Next");
    List<Author> rows = List.of();
    int page;
    Author loaded;
    public AuthorPanel()
    {
        setLayout(new BorderLayout());
        JPanel f = new JPanel(new GridBagLayout());
        String[] labels =
        {
            "ID", "Name", "Country", "Birth date"
        }
        ;
        JTextField[] fs =
        {
            id, name, country, date
        }
        ;
        for(int i = 0; i < 4; i++)
        {
            JLabel label = new JLabel(labels[i]);
            label.setHorizontalAlignment(SwingConstants.LEFT);
            f.add(label, g(i, 0, false));
            f.add(fs[i], g(i, 1, true));
        }
        JPanel b = new JPanel(new FlowLayout(FlowLayout.CENTER));
        for(String x : new String[]
        {
            "New", "Add", "Update", "Delete", "Refresh", "Find by ID"
        }
        )
        {
            JButton q = new JButton(x);
            b.add(q);
            q.addActionListener(e -> act(x));
        }
        b.add(back);
        b.add(pageLabel);
        b.add(next);
        back.addActionListener(e -> { if(page > 0) { page--; render(); } });
        next.addActionListener(e -> { if(page + 1 < pageCount()) { page++; render(); } });
        add(f, BorderLayout.NORTH);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);
        add(b, BorderLayout.SOUTH);
        id.setEditable(false);
        table.getSelectionModel().addListSelectionListener(e ->
        {
            if(!e.getValueIsAdjusting() && table.getSelectedRow() >= 0)
            {
                loaded = rows.get(page * PAGE_SIZE + table.convertRowIndexToModel(table.getSelectedRow()));
                fill();
            }
        }
        );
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

    void act(String x)
    {
        try
        {
            if(x.equals("New"))
            {
                loaded = null;
                id.setText("");
                name.setText("");
                country.setText("");
                date.setText("");
            }
            else if(x.equals("Refresh"))
            {
                refresh();
            }
            else if(x.equals("Add"))
            {
                work(() -> s.add(new Author(null, name.getText(), country.getText(), date.getText().isBlank() ? null : LocalDate.parse(date.getText()))));
            }
            else if(x.equals("Update") && loaded != null)
            {
                work(() -> s.update(new Author(loaded.authorId(), name.getText(), country.getText(), date.getText().isBlank() ? null : LocalDate.parse(date.getText()))));
            }
            else if(x.equals("Delete") && loaded != null)
            {
                work(() -> s.delete(loaded.authorId()));
            }
            else if(x.equals("Find by ID"))
            {
                work(() ->
                {
                    loaded = s.findById(Long.parseLong(id.getText()));
                    fill();
                }
                );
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
                    GuiErrors.show(AuthorPanel.this, e);
                    setPaginationEnabled(true);
                }
            }
        }
        .execute();
    }

    public void refresh()
    {
        setPaginationEnabled(false);
        new SwingWorker < List < Author >, Void > ()
        {
            protected List < Author > doInBackground()
            {
                return s.findAll();
            }
            protected void done()
            {
                try
                {
                    rows = get();
                    render();
                }
                catch(Exception e)
                {
                    GuiErrors.show(AuthorPanel.this, e);
                    setPaginationEnabled(true);
                }
            }
        }
        .execute();
    }

    int pageCount() { return Math.max(1, (rows.size() + PAGE_SIZE - 1) / PAGE_SIZE); }
    void render()
    {
        page = Math.max(0, Math.min(page, pageCount() - 1));
        model.setRowCount(0);
        int from = page * PAGE_SIZE, to = Math.min(from + PAGE_SIZE, rows.size());
        for(int i = from; i < to; i++) { Author a = rows.get(i); model.addRow(new Object[] { a.authorId(), a.authorName(), a.country(), a.birthDate() }); }
        pageLabel.setText("Page " + (page + 1) + " of " + pageCount());
        setPaginationEnabled(true);
    }
    void setPaginationEnabled(boolean enabled) { back.setEnabled(enabled && page > 0); next.setEnabled(enabled && page + 1 < pageCount()); }
}
