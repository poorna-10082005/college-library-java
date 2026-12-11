package com.college.library;

import java.time.LocalDate;

// One borrowed book: who has it and when it is due
public class Loan {
    private int memberId;
    private String isbn;
    private LocalDate dueDate;

    public Loan(int memberId, String isbn, LocalDate dueDate) {
        this.memberId = memberId;
        this.isbn = isbn;
        this.dueDate = dueDate;
    }

    public int getMemberId() { return memberId; }
    public String getIsbn() { return isbn; }
    public LocalDate getDueDate() { return dueDate; }

    public boolean isOverdue(LocalDate today) {
        return today.isAfter(dueDate);
    }
}
