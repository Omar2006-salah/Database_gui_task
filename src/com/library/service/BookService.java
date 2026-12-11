package com.library.service;
import com.library.model.Book;
import java.util.List;

public class BookService
{
    private final LibraryService service = new LibraryService();
    public void add(Book book)
    {
        service.addBook(book);
    }

    public Book findByIsbn(String isbn)
    {
        return service.findByIsbn(isbn);
    }

    public List < Book > findAll()
    {
        return service.listBooks();
    }

    public List < Book > findAll(int limit, int offset)
    {
        return service.listBooks(limit, offset);
    }

    public int countAll()
    {
        return service.countBooks();
    }

    public void update(Book book)
    {
        service.updateBook(book);
    }

    public void deleteByIsbn(String isbn)
    {
        service.deleteByIsbn(isbn);
    }

    public int addCopies(String isbn, int amount)
    {
        return service.addCopies(isbn, amount);
    }
}
