package com.college.library;

public class Book {
    private String isbn;
    private String title;
    private String author;
    private boolean available = true;
    private int timesBorrowed = 0;

    public Book(String isbn, String title, String author) {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("ISBN cannot be empty");
        }
        this.isbn = isbn.trim();
        this.title = title;
        this.author = author;
    }

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public boolean isAvailable() { return available; }
    public int getTimesBorrowed() { return timesBorrowed; }

    void setAvailable(boolean available) { this.available = available; }
    void setTimesBorrowed(int n) { this.timesBorrowed = n; }
    void countBorrow() { timesBorrowed++; }

    @Override
    public String toString() {
        String status = available ? "Available" : "Issued";
        return isbn + " | " + title + " | " + author + " | " + status;
    }
}
