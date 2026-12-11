package com.library.gui;

import com.library.service.ReportService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Independent window for displaying paginated read-only library reports.
 */
public class ReportFrame extends JFrame
{
    public enum ReportType
    {
        BOOK_DETAILS("Report 1 - Book Details", new Object[] {
            "ISBN", "Title", "Author", "Category", "Publish Date", "Price", "Available Copies"
        }),
        MEMBER_LOANS("Report 2 - Member Loans", new Object[] {
            "Loan ID", "Member ID", "Member Name", "Book Title", "Borrow Date", "Due Date", "Return Date", "Status"
        });

        final String title;
        final Object[] columns;

        ReportType(String title, Object[] columns)
        {
            this.title = title;
            this.columns = columns;
        }
    }

    private static final int PAGE_SIZE = 10;

    private final ReportType type;
    private final ReportService service = new ReportService();
    private final DefaultTableModel model;
    private final JTable table;
    private final JButton back = new JButton("Back");
    private final JButton next = new JButton("Next");
    private final JLabel pageLabel = new JLabel("Page 1 of 1");

    private int page;
    private int totalCount;

    public ReportFrame(ReportType type)
    {
        super(type.title);
        this.type = type;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        model = new DefaultTableModel(type.columns, 0)
        {
            @Override
            public boolean isCellEditable(int row, int column)
            {
                return false;
            }
        };
        table = new JTable(model);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);

        JPanel pagination = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pagination.add(back);
        pagination.add(pageLabel);
        pagination.add(next);

        back.addActionListener(e -> { if(page > 0) { page--; loadPage(); } });
        next.addActionListener(e -> { if(page + 1 < pageCount()) { page++; loadPage(); } });

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(pagination, BorderLayout.SOUTH);

        loadPage();
    }

    private void loadPage()
    {
        final int offset = page * PAGE_SIZE;
        setPaginationEnabled(false);
        new SwingWorker<ReportPage, Void>()
        {
            @Override
            protected ReportPage doInBackground()
            {
                if(type == ReportType.BOOK_DETAILS)
                {
                    return new ReportPage(service.getBookDetails(PAGE_SIZE, offset), service.countBookDetails());
                }
                return new ReportPage(service.getMemberLoans(PAGE_SIZE, offset), service.countMemberLoans());
            }

            @Override
            protected void done()
            {
                try
                {
                    ReportPage data = get();
                    totalCount = data.totalCount();
                    if(page >= pageCount())
                    {
                        page = Math.max(0, pageCount() - 1);
                        loadPage();
                        return;
                    }
                    model.setRowCount(0);
                    for(Object[] row : data.rows())
                    {
                        model.addRow(row);
                    }
                    pageLabel.setText("Page " + (page + 1) + " of " + pageCount());
                    setPaginationEnabled(true);
                }
                catch(Exception e)
                {
                    GuiErrors.show(ReportFrame.this, e);
                    setPaginationEnabled(true);
                }
            }
        }.execute();
    }

    private int pageCount()
    {
        return Math.max(1, (totalCount + PAGE_SIZE - 1) / PAGE_SIZE);
    }

    private void setPaginationEnabled(boolean enabled)
    {
        back.setEnabled(enabled && page > 0);
        next.setEnabled(enabled && page + 1 < pageCount());
    }

    private record ReportPage(List<Object[]> rows, int totalCount) {}
}
