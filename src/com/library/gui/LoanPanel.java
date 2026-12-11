package com.library.gui;

import com.library.exception.BusinessException;
import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.service.BookService;
import com.library.service.LoanService;
import com.library.service.MemberService;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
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
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class LoanPanel extends JPanel
{
    private static final int PAGE_SIZE = 10;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
    final LoanService s = new LoanService();
    final BookService bs = new BookService();
    final MemberService ms = new MemberService();
    final JTextField loanId = new JTextField(), borrowDate = new JTextField(), days = new JTextField("14"), dueDate = new JTextField(), returnDate = new JTextField();
    final JComboBox<String> book = new JComboBox<>(), member = new JComboBox<>();
    final DefaultTableModel m = new DefaultTableModel(new Object[] { "Loan ID", "Book ISBN", "Member ID", "Borrow Date", "Due Date", "Return Date", "Status" }, 0)
    { @Override public boolean isCellEditable(int row, int column) { return false; } };
    final JTable t = new JTable(m);
    final BookPanel books;
    final JLabel pageLabel = new JLabel("Page 1 of 1");
    final Map<String, JButton> buttons = new HashMap<>();
    final List<SwingWorker<?, ?>> workers = new ArrayList<>();
    List<Loan> loans = new ArrayList<>();
    Loan selected;
    int page;
    boolean busy, newMode;

    public LoanPanel(BookPanel b)
    {
        books = b; setLayout(new BorderLayout());
        JPanel f = new JPanel(new GridBagLayout());
        Object[][] fields = { { "Loan ID", loanId }, { "Book", book }, { "Member", member }, { "Borrow date", borrowDate }, { "Loan days", days }, { "Due date", dueDate }, { "Return date", returnDate } };
        for (int i = 0; i < fields.length; i++) { JLabel label = new JLabel((String) fields[i][0]); label.setHorizontalAlignment(SwingConstants.LEFT); f.add(label, formConstraints(i, 0, false)); f.add((Component) fields[i][1], formConstraints(i, 1, true)); }
        loanId.setEditable(false); dueDate.setEditable(false);
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER));
        for (String z : new String[] { "New", "Add", "Update", "Delete", "Refresh", "Find by ID", "Borrow", "Return", "Back", "Next" }) { JButton q = new JButton(z); buttons.put(z, q); p.add(q); q.addActionListener(e -> act(z)); }
        p.add(pageLabel);
        add(f, BorderLayout.NORTH); t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS); t.setAutoCreateRowSorter(false); add(new JScrollPane(t), BorderLayout.CENTER); add(p, BorderLayout.SOUTH);
        t.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) { int row = t.getSelectedRow(); selected = row < 0 ? null : loans.get(page * PAGE_SIZE + t.convertRowIndexToModel(row)); if (selected != null) fill(selected); updateButtonState(); } });
        DocumentListener dueListener = new DocumentListener() { public void insertUpdate(DocumentEvent e) { computeDue(); } public void removeUpdate(DocumentEvent e) { computeDue(); } public void changedUpdate(DocumentEvent e) { computeDue(); } };
        borrowDate.getDocument().addDocumentListener(dueListener); days.getDocument().addDocumentListener(dueListener);
        book.addActionListener(e -> updateButtonState()); member.addActionListener(e -> updateButtonState());
        startNew(); refresh();
    }

    GridBagConstraints formConstraints(int row, int column, boolean field)
    { GridBagConstraints c = new GridBagConstraints(); c.gridx = column; c.gridy = row; c.insets = new Insets(4, 6, 4, 6); c.anchor = GridBagConstraints.WEST; if (field) { c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1.0; } return c; }

    String val(JComboBox<String> c) { String v = (String) c.getSelectedItem(); return v == null ? "" : v.split(" - ", 2)[0].trim(); }

    void act(String z)
    {
        if (busy && !z.equals("New")) return;
        try
        {
            if (z.equals("New")) startNew();
            else if (z.equals("Refresh")) { setBusy(true); refresh(() -> setBusy(false)); }
            else if (z.equals("Add")) addLoan(); else if (z.equals("Update")) updateLoan(); else if (z.equals("Delete")) deleteLoan(); else if (z.equals("Borrow")) borrowLoan(); else if (z.equals("Return")) returnLoan(); else if (z.equals("Find by ID")) findLoan();
            else if (z.equals("Back") && page > 0) { page--; render(); } else if (z.equals("Next") && page + 1 < pageCount()) { page++; render(); }
        }
        catch (Exception e) { GuiErrors.show(this, e); }
    }

    void startNew()
    { selected = null; newMode = true; t.clearSelection(); loanId.setText(""); book.setSelectedIndex(-1); member.setSelectedIndex(-1); borrowDate.setText(format(LocalDate.now())); days.setText("14"); returnDate.setText(""); dueDate.setEditable(false); computeDue(); updateButtonState(); }

    void fill(Loan l)
    { newMode = false; loanId.setText(String.valueOf(l.loanId())); select(book, l.bookIsbn()); select(member, String.valueOf(l.memberId())); borrowDate.setText(format(l.borrowDate())); dueDate.setText(format(l.dueDate())); returnDate.setText(format(l.returnDate())); days.setText(l.borrowDate() == null || l.dueDate() == null ? "" : String.valueOf(java.time.temporal.ChronoUnit.DAYS.between(l.borrowDate(), l.dueDate()))); dueDate.setEditable(true); updateButtonState(); }

    void select(JComboBox<String> c, String value)
    { for (int i = 0; i < c.getItemCount(); i++) if (c.getItemAt(i).startsWith(value + " -") || c.getItemAt(i).equals(value)) { c.setSelectedIndex(i); return; } c.setSelectedIndex(-1); }

    void computeDue()
    { if (!newMode || !dueDate.isEditable()) try { dueDate.setText(format(parseDate(borrowDate.getText()).plusDays(parseDays(days.getText())))); } catch (RuntimeException e) { dueDate.setText(""); } }

    ParsedLoan validateForm(boolean add)
    {
        String isbn = val(book), memberText = val(member); if (isbn.isBlank()) throw new BusinessException("Choose a book."); if (memberText.isBlank()) throw new BusinessException("Choose a member.");
        int loanDays = parseDays(days.getText()); LocalDate borrow = parseDate(borrowDate.getText()), due = parseDate(dueDate.getText());
        if (borrow.isAfter(LocalDate.now())) throw new BusinessException("Borrow date cannot be in the future."); if (due.isBefore(borrow)) throw new BusinessException("Due date cannot be before borrow date.");
        LocalDate returned = returnDate.getText().trim().isEmpty() ? null : parseDate(returnDate.getText()); if (returned != null && returned.isBefore(borrow)) throw new BusinessException("Return date cannot be before borrow date."); if (returned != null && returned.isAfter(LocalDate.now())) throw new BusinessException("Return date cannot be in the future.");
        if (add && returned != null) throw new BusinessException("Adding an already returned loan is not supported by the loan service."); return new ParsedLoan(isbn, Long.parseLong(memberText), borrow, due, returned, loanDays);
    }

    int parseDays(String value)
    { if (value == null || value.trim().isEmpty()) throw new BusinessException("Enter the number of loan days."); try { int n = Integer.parseInt(value.trim()); if (n < 1 || n > 365) throw new BusinessException("Loan days must be between 1 and 365."); return n; } catch (NumberFormatException e) { throw new BusinessException("Enter a whole number of loan days."); } }

    LocalDate parseDate(String value)
    { try { if (value == null || !value.matches("\\d{4}-\\d{2}-\\d{2}")) throw new DateTimeParseException("format", value, 0); return LocalDate.parse(value, DATE_FORMAT); } catch (DateTimeParseException e) { throw new BusinessException("Dates must use yyyy-MM-dd format."); } }
    String format(LocalDate value) { return value == null ? "" : DATE_FORMAT.format(value); }

    void addLoan()
    {
        ParsedLoan p = validateForm(true); runWorker(() -> { long id = s.borrow(p.isbn(), p.memberId()); if (!p.borrow().equals(LocalDate.now()) || !p.due().equals(LocalDate.now().plusDays(14))) s.update(new Loan(id, p.isbn(), p.memberId(), p.borrow(), p.due(), null)); return null; }, ignored -> selected = null, true);
    }

    void updateLoan()
    {
        if (selected == null) { JOptionPane.showMessageDialog(this, "Select a loan first."); return; }
        ParsedLoan p = validateForm(false); Loan old = selected;
        if (old.returnDate() == null && (!old.bookIsbn().equals(p.isbn()) || !old.memberId().equals(p.memberId()))) throw new BusinessException("Return the loan before changing its book or member.");
        if (old.returnDate() != null && p.returned() == null) throw new BusinessException("Cannot reopen a returned loan.");
        runWorker(() -> { s.update(new Loan(old.loanId(), p.isbn(), p.memberId(), p.borrow(), p.due(), p.returned())); return null; }, ignored -> {}, false);
    }

    void deleteLoan()
    {
        if (selected == null) { JOptionPane.showMessageDialog(this, "Select a loan first."); return; } if (selected.returnDate() == null) { JOptionPane.showMessageDialog(this, "Return the book before deleting this loan."); return; }
        if (JOptionPane.showConfirmDialog(this, "Delete this loan?", "Confirm delete", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return; final long id = selected.loanId();
        runWorker(() -> { Loan current; try { current = s.findById(id); } catch (BusinessException e) { throw new BusinessException("This loan no longer exists."); } if (current.returnDate() == null) throw new BusinessException("Return the book before deleting this loan."); s.delete(id); return null; }, ignored -> selected = null, false);
    }

    void borrowLoan()
    {
        if (book.getSelectedItem() == null) throw new BusinessException("No books available."); if (member.getSelectedItem() == null) throw new BusinessException("No members available.");
        borrowDate.setText(format(LocalDate.now())); dueDate.setText(format(LocalDate.now().plusDays(parseDays(days.getText())))); returnDate.setText(""); ParsedLoan p = validateForm(false);
        runWorker(() -> { long id = s.borrow(p.isbn(), p.memberId()); if (p.loanDays() != 14) s.update(new Loan(id, p.isbn(), p.memberId(), LocalDate.now(), p.due(), null)); return null; }, ignored -> {}, true);
    }

    void returnLoan()
    {
        if (selected == null) { JOptionPane.showMessageDialog(this, "Select a loan first."); return; } if (selected.returnDate() != null) { JOptionPane.showMessageDialog(this, "This loan is already returned."); return; } final long id = selected.loanId();
        runWorker(() -> { s.returnLoan(id); return null; }, ignored -> {}, true);
    }

    void findLoan()
    {
        String text = JOptionPane.showInputDialog(this, "Loan ID"); if (text == null) return; final long id; try { id = Long.parseLong(text.trim()); } catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "Enter a valid loan ID number."); return; }
        runWorker(() -> { if (id <= 0) throw new BusinessException("Loan not found."); return s.findById(id); }, found -> { selected = found; page = loans.stream().filter(l -> l.loanId().equals(found.loanId())).findFirst().map(loans::indexOf).orElse(0) / PAGE_SIZE; }, false);
    }

    <T> void runWorker(Callable<T> task, Consumer<T> success, boolean refreshBooks)
    {
        setBusy(true); SwingWorker<T, Void> worker = new SwingWorker<>()
        {
            protected T doInBackground() throws Exception { return task.call(); }
            protected void done()
            { workers.remove(this); try { T result = get(); success.accept(result); if (refreshBooks) books.refresh(); refresh(() -> setBusy(false)); } catch (ExecutionException e) { GuiErrors.show(LoanPanel.this, e.getCause() == null ? e : e.getCause()); setBusy(false); } catch (Exception e) { GuiErrors.show(LoanPanel.this, e); setBusy(false); } }
        }; workers.add(worker); worker.execute();
    }

    void refresh() { setBusy(true); refresh(() -> setBusy(false)); }
    void refresh(Runnable finished)
    {
        SwingWorker<RefreshData, Void> worker = new SwingWorker<>()
        {
            protected RefreshData doInBackground() { return new RefreshData(s.findAll(), bs.findAll(), ms.findAll()); }
            protected void done()
            { workers.remove(this); try { RefreshData data = get(); loans = data.loans; render(); String oldBook = val(book), oldMember = val(member); book.removeAllItems(); for (Book b : data.books) book.addItem(b.isbn() + " - " + b.bookTitle()); select(book, oldBook); member.removeAllItems(); for (Member x : data.members) member.addItem(x.memberId() + " - " + x.memberName()); select(member, oldMember); updateButtonState(); if (finished != null) finished.run(); } catch (ExecutionException e) { GuiErrors.show(LoanPanel.this, e.getCause() == null ? e : e.getCause()); if (finished != null) finished.run(); } catch (Exception e) { GuiErrors.show(LoanPanel.this, e); if (finished != null) finished.run(); } }
        }; workers.add(worker); worker.execute();
    }

    void render()
    {
        if (selected != null && loans.stream().noneMatch(l -> l.loanId().equals(selected.loanId()))) selected = null;
        int pages = pageCount(); page = Math.max(0, Math.min(page, pages - 1)); m.setRowCount(0); int from = page * PAGE_SIZE, to = Math.min(from + PAGE_SIZE, loans.size());
        for (int i = from; i < to; i++) { Loan l = loans.get(i); m.addRow(new Object[] { l.loanId(), l.bookIsbn(), l.memberId(), format(l.borrowDate()), format(l.dueDate()), format(l.returnDate()), status(l) }); }
        if (selected != null) for (int i = from; i < to; i++) if (loans.get(i).loanId().equals(selected.loanId())) { t.setRowSelectionInterval(i - from, i - from); break; }
        updatePageLabel(pages); updateButtonState();
    }

    String status(Loan l) { return l.returnDate() != null ? "RETURNED" : l.dueDate().isBefore(LocalDate.now()) ? "OVERDUE" : "BORROWED"; }
    int pageCount() { return Math.max(1, (loans.size() + PAGE_SIZE - 1) / PAGE_SIZE); }
    void updatePageLabel(int pages) { pageLabel.setText("Page " + (page + 1) + " of " + pages); }
    void selectLoan(long id) { for (int i = 0; i < loans.size(); i++) if (loans.get(i).loanId() == id) { page = i / PAGE_SIZE; render(); t.setRowSelectionInterval(i % PAGE_SIZE, i % PAGE_SIZE); return; } throw new BusinessException("Loan not found."); }
    void setBusy(boolean value) { busy = value; updateButtonState(); }
    void updateButtonState()
    { for (JButton b : buttons.values()) b.setEnabled(!busy); if (busy) return; buttons.get("Add").setEnabled(book.getSelectedItem() != null && member.getSelectedItem() != null); buttons.get("Borrow").setEnabled(book.getSelectedItem() != null && member.getSelectedItem() != null); buttons.get("Update").setEnabled(selected != null); buttons.get("Delete").setEnabled(selected != null); buttons.get("Return").setEnabled(selected != null && selected.returnDate() == null); buttons.get("Back").setEnabled(page > 0); buttons.get("Next").setEnabled(page + 1 < pageCount()); }

    record ParsedLoan(String isbn, long memberId, LocalDate borrow, LocalDate due, LocalDate returned, int loanDays) {}
    record RefreshData(List<Loan> loans, List<Book> books, List<Member> members) {}
}
