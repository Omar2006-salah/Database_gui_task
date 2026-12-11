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
    final AuthorService s = new AuthorService();
    final JTextField id = new JTextField(), name = new JTextField(), country = new JTextField(), date = new JTextField();
    final DefaultTableModel model = new DefaultTableModel(new Object[]
    {
        "ID", "Name", "Country", "Birth Date"
    }
    , 0);
    final JTable table = new JTable(model);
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
            f.add(new JLabel(labels[i]), g(i, 0));
            f.add(fs[i], g(i, 1));
        }
        JPanel b = new JPanel();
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
        add(f, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(b, BorderLayout.SOUTH);
        id.setEditable(false);
        table.getSelectionModel().addListSelectionListener(e ->
        {
            if(!e.getValueIsAdjusting() && table.getSelectedRow() >= 0)
            {
                loaded = s.findAll().get(table.getSelectedRow());
                fill();
            }
        }
        );
        refresh();
    }

    GridBagConstraints g(int x, int y)
    {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x * 2 + y;
        c.gridy = 0;
        c.insets = new Insets(3, 3, 3, 3);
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
                }
            }
        }
        .execute();
    }

    public void refresh()
    {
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
                    model.setRowCount(0);
                    for(Author a : get()) model.addRow(new Object[]
                    {
                        a.authorId(), a.authorName(), a.country(), a.birthDate()
                    }
                    );
                }
                catch(Exception e)
                {
                    GuiErrors.show(AuthorPanel.this, e);
                }
            }
        }
        .execute();
    }
}
