package com.library.gui;
import com.library.model.Category;
import com.library.service.CategoryService;
import javax.swing. * ;
import javax.swing.table.DefaultTableModel;
import java.awt. * ;
import java.util.List;

public class CategoryPanel extends JPanel
{
    static final int PAGE_SIZE = 10;
    final CategoryService s = new CategoryService();
    final JTextField id = new JTextField(), name = new JTextField(), desc = new JTextField();
    final DefaultTableModel m = new DefaultTableModel(new Object[]
    {
        "ID", "Name", "Description"
    }
    , 0);
    final JTable t = new JTable(m);
    final JLabel pageLabel = new JLabel("Page 1 of 1");
    final JButton back = new JButton("Back"), next = new JButton("Next");
    List<Category> rows = List.of();
    int page;
    Category x;
    public CategoryPanel()
    {
        setLayout(new BorderLayout());
        JPanel f = new JPanel(new GridBagLayout());
        String[] labels = { "ID", "Name", "Description" };
        JTextField[] fields = { id, name, desc };
        for(int i = 0; i < fields.length; i++)
        {
            JLabel label = new JLabel(labels[i]);
            label.setHorizontalAlignment(SwingConstants.LEFT);
            f.add(label, formConstraints(i, 0, false));
            f.add(fields[i], formConstraints(i, 1, true));
        }
        JPanel b = new JPanel(new FlowLayout(FlowLayout.CENTER));
        for(String z : new String[]
        {
            "New", "Add", "Update", "Delete", "Refresh", "Find by ID"
        }
        )
        {
            JButton q = new JButton(z);
            b.add(q);
            q.addActionListener(e -> act(z));
        }
        b.add(back); b.add(pageLabel); b.add(next);
        back.addActionListener(e -> { if(page > 0) { page--; render(); } });
        next.addActionListener(e -> { if(page + 1 < pageCount()) { page++; render(); } });
        add(f, BorderLayout.NORTH);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        JScrollPane scroll = new JScrollPane(t);
        add(scroll, BorderLayout.CENTER);
        add(b, BorderLayout.SOUTH);
        id.setEditable(false);
        t.getSelectionModel().addListSelectionListener(e ->
        {
            if(!e.getValueIsAdjusting() && t.getSelectedRow() >= 0)
            {
                x = rows.get(page * PAGE_SIZE + t.convertRowIndexToModel(t.getSelectedRow()));
                fill();
            }
        }
        );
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
        id.setText("" + x.categoryId());
        name.setText(x.categoryName());
        desc.setText(x.description() == null ? "" : x.description());
    }

    void act(String z)
    {
        try
        {
            if(z.equals("New"))
            {
                x = null;
                id.setText("");
                name.setText("");
                desc.setText("");
            }
            else if(z.equals("Refresh")) refresh();
            else if(z.equals("Add")) work(() -> s.add(new Category(null, name.getText(), desc.getText())));
            else if(z.equals("Update") && x != null) work(() -> s.update(new Category(x.categoryId(), name.getText(), desc.getText())));
            else if(z.equals("Delete") && x != null) work(() -> s.delete(x.categoryId()));
            else if(z.equals("Find by ID")) work(() ->
            {
                x = s.findById(Long.parseLong(id.getText()));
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
                    GuiErrors.show(CategoryPanel.this, e);
                    setPaginationEnabled(true);
                }
            }
        }
        .execute();
    }

    public void refresh()
    {
        setPaginationEnabled(false);
        new SwingWorker < List < Category >, Void > ()
        {
            protected List < Category > doInBackground()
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
                    GuiErrors.show(CategoryPanel.this, e);
                    setPaginationEnabled(true);
                }
            }
        }
        .execute();
    }

    int pageCount() { return Math.max(1, (rows.size() + PAGE_SIZE - 1) / PAGE_SIZE); }
    void render()
    {
        page = Math.max(0, Math.min(page, pageCount() - 1)); m.setRowCount(0);
        int from = page * PAGE_SIZE, to = Math.min(from + PAGE_SIZE, rows.size());
        for(int i = from; i < to; i++) { Category a = rows.get(i); m.addRow(new Object[] { a.categoryId(), a.categoryName(), a.description() }); }
        pageLabel.setText("Page " + (page + 1) + " of " + pageCount()); setPaginationEnabled(true);
    }
    void setPaginationEnabled(boolean enabled) { back.setEnabled(enabled && page > 0); next.setEnabled(enabled && page + 1 < pageCount()); }
}
