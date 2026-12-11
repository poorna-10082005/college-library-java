package com.college.library;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Saves and loads the library as plain text files, one line per record, fields separated by |
public class DataStore {

    public static void save(Library lib, String dir) {
        try {
            Files.createDirectories(Paths.get(dir));

            List<String> bookLines = new ArrayList<>();
            for (Book b : lib.getBooks()) {
                bookLines.add(b.getIsbn() + "|" + b.getTitle() + "|" + b.getAuthor() + "|" + b.getTimesBorrowed());
            }
            Files.write(Paths.get(dir, "books.txt"), bookLines);

            List<String> memberLines = new ArrayList<>();
            for (Member m : lib.getMembers()) {
                memberLines.add(m.getId() + "|" + m.getName());
            }
            Files.write(Paths.get(dir, "members.txt"), memberLines);

            List<String> loanLines = new ArrayList<>();
            for (Loan l : lib.getLoans()) {
                loanLines.add(l.getMemberId() + "|" + l.getIsbn() + "|" + l.getDueDate());
            }
            Files.write(Paths.get(dir, "loans.txt"), loanLines);
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }

    // returns false if there is no saved data (or it is unreadable)
    public static boolean load(Library lib, String dir) {
        Path booksFile = Paths.get(dir, "books.txt");
        if (!Files.exists(booksFile)) return false;

        try {
            for (String line : Files.readAllLines(booksFile)) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split("\\|");
                Book b = new Book(p[0], p[1], p[2]);
                b.setTimesBorrowed(Integer.parseInt(p[3]));
                lib.addBook(b);
            }
            for (String line : readIfExists(Paths.get(dir, "members.txt"))) {
                String[] p = line.split("\\|");
                lib.restoreMember(new Member(Integer.parseInt(p[0]), p[1]));
            }
            for (String line : readIfExists(Paths.get(dir, "loans.txt"))) {
                String[] p = line.split("\\|");
                lib.restoreLoan(new Loan(Integer.parseInt(p[0]), p[1], LocalDate.parse(p[2])));
            }
            return true;
        } catch (Exception e) {
            System.out.println("Saved data looks damaged (" + e.getMessage() + ")");
            return false;
        }
    }

    private static List<String> readIfExists(Path file) throws IOException {
        List<String> result = new ArrayList<>();
        if (Files.exists(file)) {
            for (String line : Files.readAllLines(file)) {
                if (!line.trim().isEmpty()) result.add(line);
            }
        }
        return result;
    }
}
