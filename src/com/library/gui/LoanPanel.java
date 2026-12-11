package com.library.gui;

import com.library.exception.BusinessException;
import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.service.BookService;
import com.library.service.LoanService;
import com.library.service.MemberService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class LoanPanel extends JPanel
{
    private static final int LOAN_DAYS = 14;
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    final LoanService s = new LoanService();
    final BookService bs = new BookService();
    final MemberService ms = new MemberService();

    final JTextField loanId = new JTextField();
    final JTextField borrowDate = new JTextField();
    final JTextField dueDate = new JTextField();
    final JTextField returnDate = new JTextField();
    final JTextField pageSizeField = new JTextField("10", 4);
    final JComboBox<String> book = new JComboBox<>();
    final JComboBox<String> member = new JComboBox<>();

    final DefaultTableModel m = new DefaultTableModel(
            new Object[] { "Loan ID", "Book ISBN", "Member ID", "Borrow Date", "Due Date", "Return Date", "Status" }, 0)
    {
        @Override
        public boolean isCellEditable(int row, int column)
        {
            return false;
        }
    };
    final JTable t = new JTable(m);
    final BookPanel books;
    final JLabel pageLabel = new JLabel("Page 1 of 1");
    final Map<String, JButton> buttons = new HashMap<>();
    final List<SwingWorker<?, ?>> workers = new ArrayList<>();

    List<Loan> loans = new ArrayList<>();
    Loan selected;
    int page;
    int pageSize = 10;
    int totalCount;
    boolean busy;
    boolean rendering;

    public LoanPanel()
    {
        this(null);
    }

    public LoanPanel(BookPanel b)
    {
        books = b;
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        String[] labels = { "Loan ID", "Book", "Member", "Borrow date", "Due date", "Return date" };
        Component[] fields = { loanId, book, member, borrowDate, dueDate, returnDate };
        for (int i = 0; i < fields.length; i++)
        {
            JLabel label = new JLabel(labels[i]);
            label.setHorizontalAlignment(SwingConstants.LEFT);
            form.add(label, formConstraints(i, 0, false));
            form.add(fields[i], formConstraints(i, 1, true));
        }
        loanId.setEditable(false);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER));
        String[] actions = { "New", "Add", "Update", "Delete", "Refresh", "Find by ID", "Borrow", "Back", "Next" };
        for (String z : actions)
        {
            JButton q = new JButton(z);
            buttons.put(z, q);
            if (z.equals("Back"))
            {
                bar.add(new JLabel("Page Size:"));
                bar.add(pageSizeField);
                pageSizeField.addActionListener(e -> act("Refresh"));
            }
            bar.add(q);
            q.addActionListener(e -> act(z));
        }
        bar.add(pageLabel);

        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        t.setAutoCreateRowSorter(false);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(t), BorderLayout.CENTER);
        add(bar, BorderLayout.SOUTH);

        t.getSelectionModel().addListSelectionListener(e ->
        {
            if (e.getValueIsAdjusting() || rendering) return;
            int row = t.getSelectedRow();
            selected = row < 0 ? null : loans.get(t.convertRowIndexToModel(row));
            if (selected != null) fill(selected);
            updateButtonState();
        });

        startNew();
        refresh(null);
    }

    GridBagConstraints formConstraints(int row, int column, boolean field)
    {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = column;
        c.gridy = row;
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        if (field)
        {
            c.fill = GridBagConstraints.HORIZONTAL;
            c.weightx = 1.0;
        }
        return c;
    }

    String val(JComboBox<String> c)
    {
        String v = (String) c.getSelectedItem();
        return v == null ? "" : v.split(" - ", 2)[0].trim();
    }

    // ---------- actions ----------

    int readPageSize()
    {
        try
        {
            int size = Integer.parseInt(pageSizeField.getText().trim());
            if (size < 1) throw new BusinessException("Page size must be at least 1.");
            return size;
        }
        catch (NumberFormatException e)
        {
            throw new BusinessException("Page size must be a valid integer >= 1.");
        }
    }

    void act(String z)
    {
        if (busy && !z.equals("New")) return;
        try
        {
            switch (z)
            {
                case "New" -> startNew();
                case "Refresh" ->
                {
                    int newSize = readPageSize();
                    if (newSize != pageSize) page = 0;
                    pageSize = newSize;
                    setBusy(true);
                    refresh(() -> setBusy(false));
                }
                case "Add", "Borrow" -> borrowLoan();
                case "Update" -> updateLoan();
                case "Delete" -> deleteLoan();
                case "Return" -> returnLoan();
                case "Find by ID" -> findLoan();
                case "Back" ->
                {
                    if (page > 0)
                    {
                        page--;
                        setBusy(true);
                        refresh(() -> setBusy(false));
                    }
                }
                case "Next" ->
                {
                    if (page + 1 < pageCount())
                    {
                        page++;
                        setBusy(true);
                        refresh(() -> setBusy(false));
                    }
                }
                default -> { }
            }
        }
        catch (Exception e)
        {
            GuiErrors.show(this, e);
        }
    }

    void startNew()
    {
        selected = null;
        t.clearSelection();
        loanId.setText("");
        borrowDate.setText(format(LocalDate.now()));
        dueDate.setText(format(LocalDate.now().plusDays(LOAN_DAYS)));
        returnDate.setText("");
        setFormEditable(true);
        updateButtonState();
    }

    void fill(Loan l)
    {
        loanId.setText(String.valueOf(l.loanId()));
        select(book, l.bookIsbn());
        select(member, String.valueOf(l.memberId()));
        borrowDate.setText(format(l.borrowDate()));
        dueDate.setText(format(l.dueDate()));
        returnDate.setText(format(l.returnDate()));
        setFormEditable(true);
        updateButtonState();
    }

    void setFormEditable(boolean editable)
    {
        book.setEnabled(editable);
        member.setEnabled(editable);
        borrowDate.setEditable(editable);
        dueDate.setEditable(editable);
        returnDate.setEditable(editable);
    }

    void select(JComboBox<String> c, String value)
    {
        for (int i = 0; i < c.getItemCount(); i++)
        {
            String item = c.getItemAt(i);
            if (item.equals(value) || item.startsWith(value + " -"))
            {
                c.setSelectedIndex(i);
                return;
            }
        }
        c.setSelectedIndex(-1);
    }

    // ---------- validation ----------

    String requireBook()
    {
        String isbn = val(book);
        if (isbn.isBlank())
        {
            throw new BusinessException(book.getItemCount() == 0 ? "No books available." : "Choose a book.");
        }
        return isbn;
    }

    long requireMember()
    {
        String text = val(member);
        if (text.isBlank())
        {
            throw new BusinessException(member.getItemCount() == 0 ? "No members available." : "Choose a member.");
        }
        return Long.parseLong(text);
    }

    LocalDate parseDate(String value, String label)
    {
        try
        {
            return LocalDate.parse(value == null ? "" : value.trim(), DATE_FORMAT);
        }
        catch (DateTimeParseException e)
        {
            throw new BusinessException(label + " must use yyyy-MM-dd format.");
        }
    }

    void checkDates(LocalDate borrow, LocalDate due, LocalDate returned)
    {
        if (borrow.isAfter(due))
        {
            throw new BusinessException("Due date must be after borrow date.");
        }
        if (returned != null)
        {
            if (returned.isBefore(borrow))
            {
                throw new BusinessException("Return date cannot be before borrow.");
            }
        }
    }

    String format(LocalDate value)
    {
        return value == null ? "" : DATE_FORMAT.format(value);
    }

    // ---------- Borrow / Update / Delete / Return ----------

    void borrowLoan()
    {
        final String isbn = requireBook();
        final long memberId = requireMember();
        runWorker(() ->
        {
            s.borrow(isbn, memberId);
            return null;
        }, ignored -> startNew(), true);
    }

    void updateLoan()
    {
        if (selected == null)
        {
            info("Select a loan first.");
            return;
        }
        final long loanIdValue = selected.loanId();
        final String isbn = requireBook();
        final long memberId = requireMember();
        LocalDate borrow = parseDate(borrowDate.getText(), "Borrow date");
        LocalDate due = parseDate(dueDate.getText(), "Due date");
        String returnText = returnDate.getText().trim();
        LocalDate returned = returnText.isEmpty() ? null : parseDate(returnText, "Return date");

        checkDates(borrow, due, returned);

        if (selected.returnDate() != null && returned == null)
        {
            throw new BusinessException("Cannot reopen a returned loan.");
        }

        final Loan updated = new Loan(loanIdValue, isbn, memberId, borrow, due, returned);
        boolean returnedNow = selected.returnDate() == null && returned != null;
        runWorker(() ->
        {
            s.update(updated);
            return null;
        }, ignored -> { }, returnedNow);
    }

    void deleteLoan()
    {
        if (selected == null)
        {
            info("Select a loan first.");
            return;
        }
        if (selected.returnDate() == null)
        {
            info("Return the book before deleting this loan.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete this loan?", "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;

        final long id = selected.loanId();
        runWorker(() ->
        {
            s.delete(id);
            return null;
        }, ignored -> selected = null, false);
    }

    void returnLoan()
    {
        if (selected == null)
        {
            info("Select a loan first.");
            return;
        }
        if (selected.returnDate() != null)
        {
            info("This loan is already returned.");
            return;
        }
        final long id = selected.loanId();
        runWorker(() ->
        {
            s.returnLoan(id);
            return null;
        }, ignored -> { }, true);
    }

    // ---------- Find ----------

    void findLoan()
    {
        String text = JOptionPane.showInputDialog(this, "Loan ID");
        if (text == null) return;

        final long id;
        try
        {
            id = Long.parseLong(text.trim());
        }
        catch (NumberFormatException e)
        {
            info("Enter a valid loan ID number.");
            return;
        }
        if (id <= 0)
        {
            info("Loan not found.");
            return;
        }
        runWorker(() -> s.findById(id), this::focusLoan, false);
    }

    void focusLoan(Loan target)
    {
        for (int i = 0; i < loans.size(); i++)
        {
            if (Objects.equals(loans.get(i).loanId(), target.loanId()))
            {
                selected = loans.get(i);
                render();
                fill(selected);
                return;
            }
        }
        selected = target;
        fill(selected);
    }

    // ---------- workers ----------

    <T> void runWorker(Callable<T> task, Consumer<T> success, boolean refreshBooks)
    {
        setBusy(true);
        SwingWorker<T, Void> worker = new SwingWorker<T, Void>()
        {
            @Override
            protected T doInBackground() throws Exception
            {
                return task.call();
            }

            @Override
            protected void done()
            {
                workers.remove(this);
                try
                {
                    T result = get();
                    success.accept(result);
                    if (refreshBooks && books != null) books.refresh();
                    refresh(() -> setBusy(false));
                }
                catch (ExecutionException e)
                {
                    GuiErrors.show(LoanPanel.this, unwrap(e));
                    setBusy(false);
                }
                catch (Exception e)
                {
                    GuiErrors.show(LoanPanel.this, e);
                    setBusy(false);
                }
            }
        };
        workers.add(worker);
        worker.execute();
    }

    void refresh(Runnable finished)
    {
        final int limit;
        try
        {
            limit = readPageSize();
            if (limit != pageSize) page = 0;
            pageSize = limit;
        }
        catch (BusinessException e)
        {
            GuiErrors.show(this, e);
            if (finished != null) finished.run();
            return;
        }
        final int offset = page * limit;
        SwingWorker<RefreshData, Void> worker = new SwingWorker<RefreshData, Void>()
        {
            @Override
            protected RefreshData doInBackground()
            {
                return new RefreshData(s.findAll(limit, offset), s.countAll(), bs.findAll(), ms.findAll());
            }

            @Override
            protected void done()
            {
                workers.remove(this);
                try
                {
                    RefreshData data = get();
                    totalCount = data.totalCount();
                    if (page >= pageCount())
                    {
                        page = Math.max(0, pageCount() - 1);
                        refresh(finished);
                        return;
                    }
                    loans = data.loans();
                    fillCombos(data);
                    render();
                }
                catch (ExecutionException e)
                {
                    GuiErrors.show(LoanPanel.this, unwrap(e));
                }
                catch (Exception e)
                {
                    GuiErrors.show(LoanPanel.this, e);
                }
                finally
                {
                    if (finished != null) finished.run();
                }
            }
        };
        workers.add(worker);
        worker.execute();
    }

    public void refresh()
    {
        refresh(null);
    }

    void fillCombos(RefreshData data)
    {
        String oldBook = val(book);
        String oldMember = val(member);

        book.removeAllItems();
        for (Book b : data.books())
        {
            book.addItem(b.isbn() + " - " + b.bookTitle());
        }
        select(book, oldBook);

        member.removeAllItems();
        for (Member x : data.members())
        {
            member.addItem(x.memberId() + " - " + x.memberName());
        }
        select(member, oldMember);
    }

    // ---------- table and paging ----------

    void render()
    {
        Object keep = selected == null ? null : selected.loanId();
        int pages = pageCount();
        page = Math.max(0, Math.min(page, pages - 1));

        rendering = true;
        try
        {
            m.setRowCount(0);
            selected = null;
            for (int i = 0; i < loans.size(); i++)
            {
                Loan l = loans.get(i);
                m.addRow(new Object[] {
                        l.loanId(), l.bookIsbn(), l.memberId(),
                        format(l.borrowDate()), format(l.dueDate()), format(l.returnDate()), status(l)
                });
            }
            if (keep != null)
            {
                for (int i = 0; i < loans.size(); i++)
                {
                    if (Objects.equals(loans.get(i).loanId(), keep))
                    {
                        selected = loans.get(i);
                        t.setRowSelectionInterval(i, i);
                        break;
                    }
                }
            }
        }
        finally
        {
            rendering = false;
        }

        pageLabel.setText("Page " + (page + 1) + " of " + pages);
        updateButtonState();
    }

    String status(Loan l)
    {
        if (l.returnDate() != null) return "RETURNED";
        if (l.dueDate().isBefore(LocalDate.now())) return "OVERDUE";
        return "BORROWED";
    }

    int pageCount()
    {
        return Math.max(1, (totalCount + pageSize - 1) / pageSize);
    }

    // ---------- state ----------

    void setBusy(boolean value)
    {
        busy = value;
        updateButtonState();
    }

    void updateButtonState()
    {
        for (JButton b : buttons.values())
        {
            b.setEnabled(!busy);
        }
        if (busy) return;

        boolean isNew = selected == null;
        boolean canPick = book.getItemCount() > 0 && member.getItemCount() > 0;
        buttons.get("Borrow").setEnabled(isNew && canPick);
        buttons.get("Add").setEnabled(isNew && canPick);
        buttons.get("Update").setEnabled(selected != null);
        buttons.get("Delete").setEnabled(selected != null);
        buttons.get("Back").setEnabled(page > 0);
        buttons.get("Next").setEnabled(page + 1 < pageCount());
    }

    // ---------- helpers ----------

    void info(String message)
    {
        JOptionPane.showMessageDialog(this, message);
    }

    static Exception unwrap(ExecutionException e)
    {
        return e.getCause() instanceof Exception cause ? cause : e;
    }

    record RefreshData(List<Loan> loans, int totalCount, List<Book> books, List<Member> members) {}
}