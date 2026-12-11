package com.library.service;

import com.library.dao.ReportDao;
import com.library.exception.BusinessException;
import java.sql.SQLException;
import java.util.List;

/**
 * Service layer for paginated read-only library reports.
 */
public class ReportService
{
    private final ReportDao reportDao = new ReportDao();

    public List<Object[]> getBookDetails(int limit, int offset)
    {
        validatePage(limit, offset);
        try
        {
            return reportDao.findBookDetails(limit, offset);
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public int countBookDetails()
    {
        try
        {
            return reportDao.countBookDetails();
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public List<Object[]> getMemberLoans(int limit, int offset)
    {
        validatePage(limit, offset);
        try
        {
            return reportDao.findMemberLoans(limit, offset);
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    public int countMemberLoans()
    {
        try
        {
            return reportDao.countMemberLoans();
        }
        catch(SQLException e)
        {
            throw SqlExceptionTranslator.translate(e);
        }
    }

    private void validatePage(int limit, int offset)
    {
        if(limit < 1) throw new BusinessException("Page size must be at least 1.");
        if(offset < 0) throw new BusinessException("Offset must be >= 0.");
    }
}
