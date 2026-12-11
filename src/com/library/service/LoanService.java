package com.library.service;
import com.library.model.Loan;
import java.util.List;

public class LoanService
{
    private final LibraryService service = new LibraryService();
    public long borrow(String isbn, long memberId)
    {
        return service.borrow(isbn, memberId);
    }

    public void returnLoan(long loanId)
    {
        service.returnLoan(loanId);
    }

    public Loan findById(long id)
    {
        return service.findLoan(id);
    }

    public List < Loan > findAll()
    {
        return service.listLoans();
    }

    public List < Loan > findAll(int limit, int offset)
    {
        return service.listLoans(limit, offset);
    }

    public int countAll()
    {
        return service.countLoans();
    }

    public void update(Loan loan)
    {
        service.updateLoan(loan);
    }

    public void delete(long id)
    {
        service.deleteLoan(id);
    }

    public String computeStatus(Loan loan)
    {
        return service.computeLoanStatus(loan);
    }
}
