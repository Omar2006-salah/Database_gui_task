package com.library.service;
import com.library.model.Category;
import java.util.List;

public class CategoryService
{
    private final LibraryService s = new LibraryService();
    public long add(Category c)
    {
        return s.createCategory(c);
    }

    public Category findById(long id)
    {
        return s.getCategory(id);
    }

    public List < Category > findAll()
    {
        return s.listCategories();
    }

    public List < Category > findAll(int limit, int offset)
    {
        return s.listCategories(limit, offset);
    }

    public int countAll()
    {
        return s.countCategories();
    }

    public void update(Category c)
    {
        s.updateCategory(c);
    }

    public void delete(long id)
    {
        s.deleteCategory(id);
    }
}
