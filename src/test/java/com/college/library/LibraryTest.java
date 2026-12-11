package com.college.library;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

// Simple tests without any framework. Run: java -cp out com.college.library.LibraryTest
public class LibraryTest {
    static int passed = 0;
    static int failed = 0;
    static final LocalDate DAY = LocalDate.of(2025, 1, 1);

    public static void main(String[] args) {
        test("borrow sets due date 14 days ahead", () -> {
            Library lib = setup();
            Loan loan = lib.borrowBook(1, "A1", DAY);
            check(loan.getDueDate().equals(DAY.plusDays(14)));
            check(!lib.findBook("A1").isAvailable());
        });

        test("same book cannot be borrowed twice", () -> {
            Library lib = setup();
            lib.borrowBook(1, "A1", DAY);
            expectError(() -> lib.borrowBook(1, "A1", DAY));
        });

        test("member limit of 3 books", () -> {
            Library lib = setup();
            lib.addBook(new Book("A3", "C", "x"));
            lib.addBook(new Book("A4", "D", "x"));
            lib.borrowBook(1, "A1", DAY);
            lib.borrowBook(1, "A2", DAY);
            lib.borrowBook(1, "A3", DAY);
            expectError(() -> lib.borrowBook(1, "A4", DAY));
        });

        test("no fine when returned on time", () -> {
            Library lib = setup();
            lib.borrowBook(1, "A1", DAY);
            check(lib.returnBook(1, "A1", DAY.plusDays(14)) == 0);
            check(lib.findBook("A1").isAvailable());
        });

        test("fine is Rs 2 per late day", () -> {
            Library lib = setup();
            lib.borrowBook(1, "A1", DAY);
            check(lib.returnBook(1, "A1", DAY.plusDays(19)) == 10); // 5 days late
        });

        test("cannot return a book you did not borrow", () -> {
            Library lib = setup();
            expectError(() -> lib.returnBook(1, "A1", DAY));
        });

        test("cannot remove an issued book", () -> {
            Library lib = setup();
            lib.borrowBook(1, "A1", DAY);
            expectError(() -> lib.removeBook("A1"));
            lib.removeBook("A2");
            check(lib.getBooks().size() == 1);
        });

        test("popular books are sorted by borrow count", () -> {
            Library lib = setup();
            lib.registerMember("Second");
            lib.borrowBook(1, "A2", DAY);
            lib.returnBook(1, "A2", DAY);
            lib.borrowBook(2, "A2", DAY);
            lib.returnBook(2, "A2", DAY);
            lib.borrowBook(1, "A1", DAY);
            check(lib.popularBooks(3).get(0).getIsbn().equals("A2"));
        });

        test("overdue list works", () -> {
            Library lib = setup();
            lib.borrowBook(1, "A1", DAY);
            check(lib.overdueLoans(DAY.plusDays(14)).isEmpty());
            check(lib.overdueLoans(DAY.plusDays(15)).size() == 1);
        });

        test("save and load gives the same data", () -> {
            Library lib = setup();
            lib.borrowBook(1, "A1", DAY);
            String dir = tempDir();
            DataStore.save(lib, dir);

            Library loaded = new Library();
            check(DataStore.load(loaded, dir));
            check(loaded.getBooks().size() == 2);
            check(loaded.getMembers().size() == 1);
            check(!loaded.findBook("A1").isAvailable());
            check(loaded.findBook("A1").getTimesBorrowed() == 1);
            check(loaded.loansOf(1).get(0).getDueDate().equals(DAY.plusDays(14)));
            check(loaded.registerMember("New").getId() == 2);
        });

        System.out.println("\nPassed: " + passed + "  Failed: " + failed);
        if (failed > 0) System.exit(1);
    }

    static Library setup() {
        Library lib = new Library();
        lib.addBook(new Book("A1", "Java Basics", "Author One"));
        lib.addBook(new Book("A2", "SQL Guide", "Author Two"));
        lib.registerMember("Tester");
        return lib;
    }

    static String tempDir() {
        try {
            Path p = Files.createTempDirectory("library-test");
            return p.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    static void test(String name, Runnable body) {
        try {
            body.run();
            passed++;
            System.out.println("PASS  " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("FAIL  " + name + "  -> " + t);
        }
    }

    static void check(boolean condition) {
        if (!condition) throw new AssertionError("check failed");
    }

    static void expectError(Runnable r) {
        try {
            r.run();
        } catch (LibraryException e) {
            return;
        }
        throw new AssertionError("expected a LibraryException");
    }
}
