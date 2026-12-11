package com.library.gui;

import com.library.exception.BusinessException;
import com.library.model.Member;
import com.library.service.MemberService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MemberPanel extends JPanel
{
    final MemberService s = new MemberService();
    final JTextField id = new JTextField(), name = new JTextField(), email = new JTextField(), status = new JTextField("ACTIVE");
    final JTextField pageSizeField = new JTextField("10", 4);
    final DefaultTableModel m = new DefaultTableModel(new Object[] { "ID", "Name", "Email", "Status" }, 0)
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
    List<Member> rows = List.of();
    int page;
    int pageSize = 10;
    int totalCount;
    Member x;

    public MemberPanel()
    {
        setLayout(new BorderLayout());
        JPanel f = new JPanel(new GridBagLayout());
        Object[][] fields = { { "ID", id }, { "Name", name }, { "Email", email }, { "Status", status } };
        for(int i = 0; i < fields.length; i++)
        {
            JLabel label = new JLabel((String) fields[i][0]);
            label.setHorizontalAlignment(SwingConstants.LEFT);
            f.add(label, formConstraints(i, 0, false));
            f.add((JTextField) fields[i][1], formConstraints(i, 1, true));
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
        id.setText("" + x.memberId());
        name.setText(x.memberName());
        email.setText(x.email() == null ? "" : x.email());
        status.setText(x.status());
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
                email.setText("");
                status.setText("ACTIVE");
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
                String memberName = GuiValidation.requireNonBlank(name.getText(), "Member name");
                String memberStatus = validateStatus(status.getText());
                work(() -> s.add(new Member(null, memberName, email.getText(), null, null, null, memberStatus)));
            }
            else if(z.equals("Update") && x != null)
            {
                String memberName = GuiValidation.requireNonBlank(name.getText(), "Member name");
                String memberStatus = validateStatus(status.getText());
                work(() -> s.update(new Member(x.memberId(), memberName, email.getText(), x.phone(), x.address(), x.joinDate(), memberStatus)));
            }
            else if(z.equals("Delete") && x != null) work(() -> s.delete(x.memberId()));
            else if(z.equals("Find by ID"))
            {
                String input = JOptionPane.showInputDialog(this, "Member ID");
                if(input == null) return;
                long searchId = GuiValidation.parseLong(input, "Member ID");
                setPaginationEnabled(false);
                new SwingWorker<Member, Void>()
                {
                    protected Member doInBackground() { return s.findById(searchId); }
                    protected void done()
                    {
                        try
                        {
                            x = get();
                            fill();
                        }
                        catch(Exception e)
                        {
                            GuiErrors.show(MemberPanel.this, e);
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

    String validateStatus(String raw)
    {
        String value = GuiValidation.requireNonBlank(raw, "Status").toUpperCase();
        if(!value.equals("ACTIVE") && !value.equals("INACTIVE"))
        {
            throw new BusinessException("Member status must be ACTIVE or INACTIVE.");
        }
        return value;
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
                    GuiErrors.show(MemberPanel.this, e);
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
                    GuiErrors.show(MemberPanel.this, e);
                    setPaginationEnabled(true);
                }
            }
        }.execute();
    }

    int pageCount() { return Math.max(1, (totalCount + pageSize - 1) / pageSize); }

    void render()
    {
        m.setRowCount(0);
        for(Member a : rows)
        {
            m.addRow(new Object[] { a.memberId(), a.memberName(), a.email(), a.status() });
        }
        pageLabel.setText("Page " + (page + 1) + " of " + pageCount());
        setPaginationEnabled(true);
    }

    void setPaginationEnabled(boolean enabled)
    {
        back.setEnabled(enabled && page > 0);
        next.setEnabled(enabled && page + 1 < pageCount());
    }

    record PageData(List<Member> rows, int totalCount) {}
}
