package com.library.gui;
import com.library.model.Member;
import com.library.service.MemberService;
import javax.swing. * ;
import javax.swing.table.DefaultTableModel;
import java.awt. * ;
import java.util.List;

public class MemberPanel extends JPanel
{
    final MemberService s = new MemberService();
    final JTextField id = new JTextField(), name = new JTextField(), email = new JTextField(), status = new JTextField("ACTIVE");
    final DefaultTableModel m = new DefaultTableModel(new Object[]
    {
        "ID", "Name", "Email", "Status"
    }
    , 0);
    final JTable t = new JTable(m);
    Member x;
    public MemberPanel()
    {
        setLayout(new BorderLayout());
        JPanel f = new JPanel(new GridLayout(1, 8));
        for(Object z : new Object[]
        {
            "ID", id, "Name", name, "Email", email, "Status", status
        }
        )
        {
            if(z instanceof String) f.add(new JLabel((String) z));
            else f.add((JTextField) z);
        }
        JPanel b = new JPanel();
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
        add(f, BorderLayout.NORTH);
        add(new JScrollPane(t), BorderLayout.CENTER);
        add(b, BorderLayout.SOUTH);
        id.setEditable(false);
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
        id.setText("" + x.memberId());
        name.setText(x.memberName());
        email.setText(x.email() == null ? "" : x.email());
        status.setText(x.status());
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
                email.setText("");
                status.setText("ACTIVE");
            }
            else if(z.equals("Refresh")) refresh();
            else if(z.equals("Add")) work(() -> s.add(new Member(null, name.getText(), email.getText(), null, null, null, status.getText())));
            else if(z.equals("Update") && x != null) work(() -> s.update(new Member(x.memberId(), name.getText(), email.getText(), x.phone(), x.address(), x.joinDate(), status.getText())));
            else if(z.equals("Delete") && x != null) work(() -> s.delete(x.memberId()));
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
                    GuiErrors.show(MemberPanel.this, e);
                }
            }
        }
        .execute();
    }

    public void refresh()
    {
        new SwingWorker < List < Member >, Void > ()
        {
            protected List < Member > doInBackground()
            {
                return s.findAll();
            }
            protected void done()
            {
                try
                {
                    m.setRowCount(0);
                    for(Member a : get()) m.addRow(new Object[]
                    {
                        a.memberId(), a.memberName(), a.email(), a.status()
                    }
                    );
                }
                catch(Exception e)
                {
                    GuiErrors.show(MemberPanel.this, e);
                }
            }
        }
        .execute();
    }
}
