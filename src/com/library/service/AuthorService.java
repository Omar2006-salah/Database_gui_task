package com.library.service;
import com.library.model.Author;
import java.util.List;

public class AuthorService
{
    private final LibraryService s = new LibraryService();
    public long add(Author a)
    {
        return s.createAuthor(a);
    }

    public Author findById(long id)
    {
        return s.getAuthor(id);
    }

    public List < Author > findAll()
    {
        return s.listAuthors();
    }

    public List < Author > findAll(int limit, int offset)
    {
        return s.listAuthors(limit, offset);
    }

    public int countAll()
    {
        return s.countAuthors();
    }

    public void update(Author a)
    {
        s.updateAuthor(a);
    }

    public void delete(long id)
    {
        s.deleteAuthor(id);
    }
}
