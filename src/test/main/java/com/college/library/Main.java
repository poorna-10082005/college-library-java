package com.college.library;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {
    static final String ADMIN_PIN = "1234";
    static final String DATA_DIR = "data";

    static Scanner sc = new Scanner(System.in);
    static Library library = new Library();

    public static void main(String[] args) {
        if (!DataStore.load(library, DATA_DIR)) {
            library = new Library();
            addSampleData();
            System.out.println("No saved data found. Loaded sample books.");
        }

        System.out.println("=== College Library Management System ===");

        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("1. View all books");
            System.out.println("2. Search books");
            System.out.println("3. Borrow a book");
            System.out.println("4. Return a book");
            System.out.println("5. My borrowed books");
            System.out.println("6. Most popular books");
            System.out.println("7. Register new member");
            System.out.println("8. Admin menu");
            System.out.println("0. Save and exit");
            String choice = ask("Enter choice: ");
4
            try {
                switch (choice) {
                    case "1": showBooks(library.getBooks()); break;
                    case "2": searchBooks(); break;
                    case "3": borrow(); break;
                    case "4": giveBack(); break;
              1      case "5": myBooks(); break;
                    case "6": popular(); break;
                    case "7": register(); break;
                    case "8": adminMenu(); break;
                    case "0": running = false; break;
                    default: System.out.println("Please enter a number from the menu.");
                }
            } catch (LibraryException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        DataStore.save(library, DATA_DIR);
        System.out.println("Data saved. Bye!");
    }

    static void showBooks(Iterable<Book> books) {
        boolean any = false;
        for (Book b : books) {
            System.out.println(b);
            any = true;
        }
        if (!any) System.out.println("No books found.");
    }

    static void searchBooks() {
        String keyword = ask("Search (title or author): ");
        showBooks(library.search(keyword));
    }

    static void borrow() {
        int id = askNumber("Your member ID: ");
        String isbn = ask("ISBN of the book: ");
        Loan loan = library.borrowBook(id, isbn, LocalDate.now());
        System.out.println("Done. Please return it by " + loan.getDueDate() + ".");
    }

    static void giveBack() {
        int id = askNumber("Your member ID: ");
        String isbn = ask("ISBN of the book: ");
        int fine = library.returnBook(id, isbn, LocalDate.now());
        if (fine > 0) {
            System.out.println("Book returned late. Fine to pay: Rs. " + fine);
        } else {
            System.out.println("Book returned. No fine.");
        }
    }

    static void myBooks() {
        int id = askNumber("Your member ID: ");
        Member m = library.findMember(id);
        List<Loan> loans = library.loansOf(id);
        System.out.println(m.getName() + " has " + loans.size() + " book(s):");
        for (Loan l : loans) {
            String late = l.isOverdue(LocalDate.now()) ? "  (OVERDUE)" : "";
            System.out.println("  " + library.findBook(l.getIsbn()).getTitle() + " - due " + l.getDueDate() + late);
        }
    }

    static void popular() {
        List<Book> top = library.popularBooks(3);
        if (top.isEmpty()) {
            System.out.println("Nobody has borrowed anything yet.");
            return;
        }
        int rank = 1;
        for (Book b : top) {
            System.out.println(rank + ". " + b.getTitle() + " (borrowed " + b.getTimesBorrowed() + " times)");
            rank++;
        }
    }

    static void register() {
        String name = ask("Your name: ");
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }
        Member m = library.registerMember(clean(name));
        System.out.println("Welcome " + m.getName() + "! Your member ID is " + m.getId() + ". Remember it.");
    }

    static void adminMenu() {
        if (!ask("Admin PIN: ").equals(ADMIN_PIN)) {
            System.out.println("Wrong PIN.");
            return;
        }
        boolean back = false;
        while (!back) {
            System.out.println("\n-- Admin --");
            System.out.println("1. Add book  2. Remove book  3. Overdue list  0. Back");
            String c = ask("Choice: ");
            try {
                if (c.equals("1")) {
                    String isbn = clean(ask("ISBN: "));
                    String title = clean(ask("Title: "));
                    String author = clean(ask("Author: "));
                    library.addBook(new Book(isbn, title, author));
                    System.out.println("Book added.");
                } else if (c.equals("2")) {
                    library.removeBook(ask("ISBN to remove: "));
                    System.out.println("Book removed.");
                } else if (c.equals("3")) {
                    List<Loan> late = library.overdueLoans(LocalDate.now());
                    if (late.isEmpty()) System.out.println("No overdue books.");
                    for (Loan l : late) {
                        System.out.println("Member " + l.getMemberId() + " - " + library.findBook(l.getIsbn()).getTitle() + " (due " + l.getDueDate() + ")");
                    }
                } else if (c.equals("0")) {
                    back = true;
                }
            } catch (LibraryException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // the | character is used as a separator in the data files, so don't allow it in text
    static String clean(String s) {
        return s.replace("|", "-").trim();
    }

    static String ask(String prompt) {
        System.out.print(prompt);
        if (!sc.hasNextLine()) return "0";
        return sc.nextLine().trim();
    }

    static int askNumber(String prompt) {
        try {
            return Integer.parseInt(ask(prompt));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    static void addSampleData() {
        library.addBook(new Book("101", "Let Us C", "Yashavant Kanetkar"));
        library.addBook(new Book("102", "Java: The Complete Reference", "Herbert Schildt"));
        library.addBook(new Book("103", "Wings of Fire", "A.P.J. Abdul Kalam"));
        library.addBook(new Book("104", "Veyipadagalu", "Viswanatha Satyanarayana"));
        library.addBook(new Book("105", "Database System Concepts", "Silberschatz"));
        library.registerMember("Student One");
    }
}
