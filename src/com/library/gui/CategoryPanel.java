package com.library.gui;

import com.library.exception.BusinessException;
import com.library.model.Category;
import com.library.service.CategoryService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CategoryPanel extends JPanel
{
    final CategoryService s = new CategoryService();
    final JTextField id = new JTextField(), name = new JTextField(), desc = new JTextField();
    final JTextField pageSizeField = new JTextField("10", 4);
    final DefaultTableModel m = new DefaultTableModel(new Object[] { "ID", "Name", "Description" }, 0)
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
    List<Category> rows = List.of();
    int page;
    int pageSize = 10;
    int totalCount;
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
        for(String z : new String[] { "New", "Add", "Update", "Delete", "Refresh", "Find by ID" })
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
        id.setEditable(false);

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
        id.setText("" + x.categoryId());
        name.setText(x.categoryName());
        desc.setText(x.description() == null ? "" : x.description());
    }

    int readPageSize()
    {
        int size = GuiValidation.parseInt(pageSizeField.getText(), "Page size");
        if(size < 1) throw new BusinessException("Page size must be at least 1.");
        return size;
    }

    void act(String z)
    {
        try
        {
            if(z.equals("New"))
            {
                x = null;
                t.clearSelection();
                id.setText("");
                name.setText("");
                desc.setText("");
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
                String categoryName = GuiValidation.requireNonBlank(name.getText(), "Category name");
                work(() -> s.add(new Category(null, categoryName, desc.getText())));
            }
            else if(z.equals("Update") && x != null)
            {
                String categoryName = GuiValidation.requireNonBlank(name.getText(), "Category name");
                work(() -> s.update(new Category(x.categoryId(), categoryName, desc.getText())));
            }
            else if(z.equals("Delete") && x != null) work(() -> s.delete(x.categoryId()));
            else if(z.equals("Find by ID"))
            {
                String input = JOptionPane.showInputDialog(this, "Category ID");
                if(input == null) return;
                long searchId = GuiValidation.parseLong(input, "Category ID");
                setPaginationEnabled(false);
                new SwingWorker<Category, Void>()
                {
                    protected Category doInBackground() { return s.findById(searchId); }
                    protected void done()
                    {
                        try
                        {
                            x = get();
                            fill();
                        }
                        catch(Exception e)
                        {
                            GuiErrors.show(CategoryPanel.this, e);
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
                    GuiErrors.show(CategoryPanel.this, e);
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
                    GuiErrors.show(CategoryPanel.this, e);
                    setPaginationEnabled(true);
                }
            }
        }.execute();
    }

    int pageCount() { return Math.max(1, (totalCount + pageSize - 1) / pageSize); }

    void render()
    {
        m.setRowCount(0);
        for(Category a : rows)
        {
            m.addRow(new Object[] { a.categoryId(), a.categoryName(), a.description() });
        }
        pageLabel.setText("Page " + (page + 1) + " of " + pageCount());
        setPaginationEnabled(true);
    }

    void setPaginationEnabled(boolean enabled)
    {
        back.setEnabled(enabled && page > 0);
        next.setEnabled(enabled && page + 1 < pageCount());
    }

    record PageData(List<Category> rows, int totalCount) {}
}
