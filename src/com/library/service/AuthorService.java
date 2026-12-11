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

    public void update(Author a)
    {
        s.updateAuthor(a);
    }

    public void delete(long id)
    {
        s.deleteAuthor(id);
    }
}
