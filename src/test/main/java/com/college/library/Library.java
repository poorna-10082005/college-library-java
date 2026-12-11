package com.college.library;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class Library {
    public static final int MAX_BOOKS = 3;
    public static final int LOAN_DAYS = 14;
    public static final int FINE_PER_DAY = 2; // rupees

    private Map<String, Book> books = new LinkedHashMap<>();
    private Map<Integer, Member> members = new HashMap<>();
    private List<Loan> loans = new ArrayList<>();
    private int nextMemberId = 1;

    // ---------- books ----------

    public void addBook(Book book) {
        if (books.containsKey(book.getIsbn())) {
            throw new LibraryException("A book with ISBN " + book.getIsbn() + " already exists");
        }
        books.put(book.getIsbn(), book);
    }

    public void removeBook(String isbn) {
        Book book = findBook(isbn);
        if (!book.isAvailable()) {
            throw new LibraryException("Cannot remove '" + book.getTitle() + "', it is currently issued");
        }
        books.remove(isbn);
    }

    public List<Book> search(String keyword) {
        String k = keyword.toLowerCase();
        List<Book> result = new ArrayList<>();
        for (Book b : books.values()) {
            if (b.getTitle().toLowerCase().contains(k) || b.getAuthor().toLowerCase().contains(k)) {
                result.add(b);
            }
        }
        return result;
    }

    // top n books by number of times they were borrowed
    public List<Book> popularBooks(int n) {
        List<Book> list = new ArrayList<>();
        for (Book b : books.values()) {
            if (b.getTimesBorrowed() > 0) list.add(b);
        }
        list.sort((a, b) -> b.getTimesBorrowed() - a.getTimesBorrowed());
        return list.size() > n ? list.subList(0, n) : list;
    }

    // ---------- members ----------

    public Member registerMember(String name) {
        Member m = new Member(nextMemberId, name);
        members.put(m.getId(), m);
        nextMemberId++;
        return m;
    }

    // used when loading from file
    void restoreMember(Member m) {
        members.put(m.getId(), m);
        if (m.getId() >= nextMemberId) nextMemberId = m.getId() + 1;
    }

    // ---------- borrow / return ----------

    public Loan borrowBook(int memberId, String isbn, LocalDate today) {
        findMember(memberId);
        Book book = findBook(isbn);

        if (!book.isAvailable()) {
            throw new LibraryException("'" + book.getTitle() + "' is already issued to someone");
        }
        if (loansOf(memberId).size() >= MAX_BOOKS) {
            throw new LibraryException("You can borrow only " + MAX_BOOKS + " books at a time");
        }

        book.setAvailable(false);
        book.countBorrow();
        Loan loan = new Loan(memberId, isbn, today.plusDays(LOAN_DAYS));
        loans.add(loan);
        return loan;
    }

    // returns the fine in rupees (0 if returned on time)
    public int returnBook(int memberId, String isbn, LocalDate today) {
        findMember(memberId);
        Book book = findBook(isbn);

        Loan loan = null;
        for (Loan l : loans) {
            if (l.getMemberId() == memberId && l.getIsbn().equals(isbn)) {
                loan = l;
                break;
            }
        }
        if (loan == null) {
            throw new LibraryException("Member " + memberId + " has not borrowed this book");
        }

        long daysLate = ChronoUnit.DAYS.between(loan.getDueDate(), today);
        int fine = daysLate > 0 ? (int) daysLate * FINE_PER_DAY : 0;

        loans.remove(loan);
        book.setAvailable(true);
        return fine;
    }

    // restores a loan read from file (does not change borrow counts)
    void restoreLoan(Loan loan) {
        Book b = books.get(loan.getIsbn());
        if (b != null) b.setAvailable(false);
        loans.add(loan);
    }

    public List<Loan> loansOf(int memberId) {
        List<Loan> result = new ArrayList<>();
        for (Loan l : loans) {
            if (l.getMemberId() == memberId) result.add(l);
        }
        return result;
    }

    public List<Loan> overdueLoans(LocalDate today) {
        List<Loan> result = new ArrayList<>();
        for (Loan l : loans) {
            if (l.isOverdue(today)) result.add(l);
        }
        return result;
    }

    // ---------- lookups ----------

    public Book findBook(String isbn) {
        Book b = books.get(isbn);
        if (b == null) throw new LibraryException("No book found with ISBN " + isbn);
        return b;
    }

    public Member findMember(int id) {
        Member m = members.get(id);
        if (m == null) throw new LibraryException("No member found with ID " + id);
        return m;
    }

    public Collection<Book> getBooks() { return books.values(); }
    public Collection<Member> getMembers() { return members.values(); }
    public List<Loan> getLoans() { return loans; }
}
