package com.library.service;
import com.library.model.Member;
import java.util.List;

public class MemberService
{
    private final LibraryService s = new LibraryService();
    public long add(Member m)
    {
        return s.createMember(m);
    }

    public Member findById(long id)
    {
        return s.getMember(id);
    }

    public List < Member > findAll()
    {
        return s.listMembers();
    }

    public List < Member > findAll(int limit, int offset)
    {
        return s.listMembers(limit, offset);
    }

    public int countAll()
    {
        return s.countMembers();
    }

    public void update(Member m)
    {
        s.updateMember(m);
    }

    public void delete(long id)
    {
        s.deleteMember(id);
    }
}
