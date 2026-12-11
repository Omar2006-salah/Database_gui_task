package com.library.gui;

import javax.swing.*;
import java.awt.*;
import java.util.function.Supplier;

public class MainFrame extends JFrame
{
    public MainFrame()
    {
        super("Library Management");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 420);
        setLocationRelativeTo(null);

        JPanel dashboard = new JPanel(new GridLayout(0, 1, 10, 10));
        dashboard.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        addButton(dashboard, "Authors", AuthorFrame::new);
        addButton(dashboard, "Books", BookFrame::new);
        addButton(dashboard, "Categories", CategoryFrame::new);
        addButton(dashboard, "Members", MemberFrame::new);
        addButton(dashboard, "Loans", LoanFrame::new);
        addButton(dashboard, "Report 1", () -> new ReportFrame(ReportFrame.ReportType.BOOK_DETAILS));
        addButton(dashboard, "Report 2", () -> new ReportFrame(ReportFrame.ReportType.MEMBER_LOANS));

        add(dashboard, BorderLayout.CENTER);
    }

    private void addButton(JPanel panel, String label, Supplier<JFrame> frameFactory)
    {
        JButton button = new JButton(label);
        button.addActionListener(e -> frameFactory.get().setVisible(true));
        panel.add(button);
    }
}
