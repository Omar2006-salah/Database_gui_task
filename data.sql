--CREATE TABLES--
--TABLE 1:AUTHORS
create table authors (
   author_id   number primary key,
   author_name varchar2(100) not null,
   country     varchar2(50),
   birht_date  date
);
--TABLE2:CATEGORIES
create table categories (
   category_id   number primary key,
   category_name varchar2(100) not null,
   description   varchar2(250)
);
--TABLE3:BOOKS
create table books (
   book_id          number primary key,
   book_title       varchar2(150) not null,
   author_id        number not null,
   category_id      number not null,
   isbn             varchar2(20) unique,
   publish_date     date,
   price            number(8,2) check ( price >= 0 ),
   total_copies     number default 1 check ( total_copies >= 0 ),
   available_copies number default 1 check ( available_copies >= 0 ),
   constraint fk_book_author foreign key ( author_id )
      references authors ( author_id ),
   constraint fk_book_category foreign key ( category_id )
      references categories ( category_id ),
   constraint chk_available_copies check ( available_copies <= total_copies )
);
--TABLE4:MEMBERS
create table members (
   member_id   number primary key,
   member_name varchar2(100) not null,
   email       varchar2(100) unique,
   phone       varchar2(20),
   address     varchar2(200),
   join_date   date default sysdate,
   status      varchar2(20) default 'ACTIVE' check ( status in ( 'ACTIVE',
                                                            'INACTIVE' ) )
);
--TABLE5:LOANS
create table loans (
   loan_id     number primary key,
   book_id     number not null,
   member_id   number not null,
   borrow_date date default sysdate,
   due_date    date not null,
   return_date date,
   loan_status varchar2(20) default 'BORROWED' check ( loan_status in ( 'BORROWED',
                                                                        'RETURNED',
                                                                        'OVERDUE' ) ),
   constraint fk_loan_book foreign key ( book_id )
      references books ( book_id ),
   constraint fk_loan_member foreign key ( member_id )
      references members ( member_id ),
   constraint chk_loan_dates check ( due_date >= borrow_date ),
   constraint chk_return_date
      check ( return_date is null
          or return_date >= borrow_date )
);
--INSERT VALUES--
--INSERT IN CATEGORIES
insert into categories values
   ( 1,
     'Programming',
     'Programming and Technology' );
insert into categories values
   ( 2,
     'Science',
     'Scientific Books' );
insert into categories values
   ( 3,
     'History',
     'Historical Books' );
insert into categories values
   ( 4,
     'Fiction',
     'Fiction and Novels' );
insert into categories values
   ( 5,
     'Business',
     'Business and Management' );
commit;
--INSERT IN AUTHORS
insert into authors values
   ( 1,
     'Robert C. Martin',
     'USA',
     date '1952-12-05' );
insert into authors values
   ( 2,
     'J.K. Rowling',
     'United Kingdom',
     date '1965-07-31' );
insert into authors values
   ( 3,
     'George Orwell',
     'United Kingdom',
     date '1903-06-25' );
insert into authors values
   ( 4,
     'Agatha Christie',
     'United Kingdom',
     date '1890-09-15' );
insert into authors values
   ( 5,
     'Paulo Coelho',
     'Brazil',
     date '1947-08-24' );
commit;
--INSERT IN BOOKS
insert into books values
   ( 1,
     'Clean Code',
     1,
     1,
     '9780132350884',
     date '2008-08-01',
     45,
     10,
     10 );
insert into books values
   ( 2,
     'Harry Potter',
     2,
     4,
     '9780747532699',
     date '1997-06-26',
     35,
     8,
     8 );
insert into books values
   ( 3,
     '1984',
     3,
     3,
     '9780451524935',
     date '1949-06-08',
     25,
     6,
     6 );
insert into books values
   ( 4,
     'Murder on the Orient Express',
     4,
     4,
     '9780062693662',
     date '1934-01-01',
     30,
     5,
     5 );
insert into books values
   ( 5,
     'The Alchemist',
     5,
     5,
     '9780061122415',
     date '1988-01-01',
     28,
     7,
     7 );
commit;
--INSERT IN MEMBERS
insert into members values
   ( 1,
     'Ahmed Hassan',
     'ahmed@gmail.com',
     '01012345678',
     'Cairo',
     default,
     default );
insert into members values
   ( 2,
     'Mariam Ali',
     'mariam@gmail.com',
     '01023456789',
     'Giza',
     default,
     default );
insert into members values
   ( 3,
     'Omar Mohamed',
     'omar@gmail.com',
     '01034567890',
     'Alexandria',
     default,
     default );
insert into members values
   ( 4,
     'Sara Ibrahim',
     'sara@gmail.com',
     '01045678901',
     'Tanta',
     default,
     default );
insert into members values
   ( 5,
     'Youssef Adel',
     'youssef@gmail.com',
     '01056789012',
     'Mansoura',
     default,
     default );
commit;
--INSERT IN LOANS
insert into loans values
   ( 1,
     1,
     1,
     date '2026-12-01',
     date '2026-12-15',
     null,
     'BORROWED' );
insert into loans values
   ( 2,
     2,
     2,
     date '2026-12-02',
     date '2026-12-16',
     date '2026-12-10',
     'RETURNED' );
insert into loans values
   ( 3,
     3,
     3,
     date '2026-12-03',
     date '2026-12-17',
     null,
     'BORROWED' );
insert into loans values
   ( 4,
     4,
     4,
     date '2026-11-01',
     date '2026-11-15',
     null,
     'OVERDUE' );
insert into loans values
   ( 5,
     5,
     5,
     date '2026-12-04',
     date '2026-12-18',
     null,
     'BORROWED' );
commit;
--VIEWS--
-- View 1: Book Details
create or replace view book_details as
   select b.book_id,
          b.book_title,
          a.author_name,
          c.category_name,
          b.isbn,
          b.publish_date,
          b.price,
          b.total_copies,
          b.available_copies
     from books b
     join authors a
   on b.author_id = a.author_id
     join categories c
   on b.category_id = c.category_id;
-- Test View
select *
  from book_details;
-- View 2: Member Loans
create or replace view member_loans as
   select l.loan_id,
          m.member_id,
          m.member_name,
          m.phone,
          b.book_title,
          l.borrow_date,
          l.due_date,
          l.return_date,
          l.loan_status
     from loans l
     join members m
   on l.member_id = m.member_id
     join books b
   on l.book_id = b.book_id;
-- Test View
select *
  from member_loans;
-- View 3: Loan Summary
create or replace view loan_summary as
   select b.book_id,
          b.book_title,
          count(l.loan_id) as total_loans,
          sum(
             case
                when l.loan_status = 'BORROWED' then
                   1
                else
                   0
             end
          ) as active_loans,
          sum(
             case
                when l.loan_status = 'RETURNED' then
                   1
                else
                   0
             end
          ) as returned_loans,
          sum(
             case
                when l.loan_status = 'OVERDUE' then
                   1
                else
                   0
             end
          ) as overdue_loans
     from books b
     left join loans l
   on b.book_id = l.book_id
    group by b.book_id,
             b.book_title;
-- Test View
select *
  from loan_summary;
-- View 4: Available Books
create or replace view available_books as
   select b.book_id,
          b.book_title,
          a.author_name,
          c.category_name,
          b.price,
          b.total_copies,
          b.available_copies
     from books b
     join authors a
   on b.author_id = a.author_id
     join categories c
   on b.category_id = c.category_id
    where b.available_copies > 0;
-- Test View
select *
  from available_books;
--PROCEDURES
--PROCEDURE1:ADD MEMBER
create or replace procedure add_member (
   p_member_id   in number,
   p_member_name in varchar2,
   p_email       in varchar2,
   p_phone       in varchar2,
   p_address     in varchar2
) as
begin
   insert into members (
      member_id,
      member_name,
      email,
      phone,
      address
   ) values
      ( p_member_id,
        p_member_name,
        p_email,
        p_phone,
        p_address );
end;
/
-- Test Procedure
begin
   add_member(
      6,
      'Khaled Samir',
      'khaled@gmail.com',
      '01067890123',
      'Cairo'
   );
end;
/
commit;
select *
  from members;
-- Procedure 2: Delete Member
create or replace procedure delete_member (
   p_member_id in number
) as
begin
   delete from members
    where member_id = p_member_id;

   if sql%rowcount = 0 then
      raise_application_error(
         -20002,
         'Member not found'
      );
   end if;
end;
/
-- Test Procedure
begin
   delete_member(6);
end;
/
commit;
select *
  from members;
--PROCEDURE3:UPDATE BOOK PRICE
create or replace procedure update_book_price (
   p_book_id   in number,
   p_new_price in number
) as
begin
   update books
      set
      price = p_new_price
    where book_id = p_book_id;

   if sql%rowcount = 0 then
      raise_application_error(
         -20001,
         'Book not found'
      );
   end if;
end;
/
-- Test Procedure
begin
   update_book_price(
      1,
      50
   );
end;
/
commit;
select book_id,
       book_title,
       price
  from books
 where book_id = 1;
--FUNCTIONS
-- Function 1: Get Book Price
create or replace function get_book_price (
   p_book_id in number
) return number as
   v_price number(
      8,
      2
   );
begin
   select price
     into v_price
     from books
    where book_id = p_book_id;

   return v_price;
end;
/
-- Test Function
select get_book_price(1) as book_price
  from dual;
--FUNCTION2: GET AVAILABLE BOOKS COUNT
create or replace function get_available_books_count return number as
   v_count number;
begin
   select count(*)
     into v_count
     from books
    where available_copies > 0;

   return v_count;
end;
/
--TEST FUNCTION
select get_available_books_count() as available_books
  from dual;
--FUNCTION3:GET MEMBER LOANS COUNT
create or replace function get_member_loans_count (
   p_member_id in number
) return number as
   v_count number;
begin
   select count(*)
     into v_count
     from loans
    where member_id = p_member_id;

   return v_count;
end;
/
--TEST FUNCTION
select get_member_loans_count(2) as total_loans
  from dual;
--TRIGGERS
--TRIGGER1: AUTHORS
create or replace trigger check_author_name before
   insert or update on authors
   for each row
begin
   if trim(:new.author_name) is null then
      raise_application_error(
         -20011,
         'Author name cannot be empty'
      );
   end if;
end;
/
--TEST TRIGGER
insert into authors (
   author_id,
   author_name
) values
   ( 100,
     '   ' );
--TRIGGER2:CATEGORIES
create or replace trigger check_category_name before
   insert or update on categories
   for each row
begin
   if trim(:new.category_name) is null then
      raise_application_error(
         -20012,
         'Category name cannot be empty'
      );
   end if;
end;
/
--TEST TRIGGER
insert into categories (
   category_id,
   category_name
) values
   ( 100,
     '   ' );
--TRIGGER3:BOOKS
create or replace trigger check_book_copies before
   insert or update on books
   for each row
begin
   if :new.available_copies > :new.total_copies then
      raise_application_error(
         -20013,
         'Available copies cannot exceed total copies'
      );
   end if;
end;
/
--TEST TRIGGER
update books
   set available_copies = 20,
       total_copies = 10
 where book_id = 1;
--TRIGGER4:MEMBERS
create or replace trigger check_member_email before
   insert or update on members
   for each row
begin
   if
      :new.email is not null
      and instr(
         :new.email,
         '@'
      ) = 0
   then
      raise_application_error(
         -20014,
         'Invalid email address'
      );
   end if;
end;
/
--TEST TRIGGER
insert into members (
   member_id,
   member_name,
   email
) values
   ( 100,
     'Test Member',
     'invalidemail.com' );
--TRIGGER5:LOANS
create or replace trigger check_loan_dates before
   insert or update on loans
   for each row
begin
   if
      :new.return_date is not null
      and :new.return_date < :new.borrow_date
   then
      raise_application_error(
         -20015,
         'Return date cannot be before borrow date'
      );
   end if;
end;
/
--TEST TRIGGER
update loans
   set
   return_date = borrow_date - 1
 where loan_id = 1;
--REPORTS
--REPORT 1:BOOKS REPORT
select book_id,
       book_title,
       author_name,
       category_name,
       isbn,
       publish_date,
       price,
       total_copies,
       available_copies
  from book_details
 order by book_id;
--REPORT 2:LOANS REPORT
select loan_id,
       member_id,
       member_name,
       book_title,
       borrow_date,
       due_date,
       return_date,
       loan_status
  from member_loans
 order by loan_id;