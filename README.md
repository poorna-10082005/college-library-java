# College Library Management System (Java)

A console project I made to practice core Java. It works like a small college
library: students can search books, borrow them, return them, and pay a fine
if they are late. Everything is saved to text files so the data is still there
the next time you run it.

## What it can do
- View and search books (by title or author)
- Register as a member and get a member ID
- Borrow a book (due in 14 days, maximum 3 books per member)
- Return a book, with a fine of Rs. 2 per late day
- See my borrowed books and which ones are overdue
- See the most popular books
- Admin menu (PIN protected) to add books, remove books and see the overdue list
- Data is saved to the `data/` folder when you exit and loaded again on start

## Concepts used
Classes and objects, encapsulation, `ArrayList`, `HashMap`, `LinkedHashMap`,
`LocalDate`, custom exceptions, file handling with `java.nio.file`, and
simple unit tests.

## Folder structure
```
src/main/java/com/college/library/
    Book.java            book details and availability
    Member.java          library member
    Loan.java            one borrowed book with its due date
    Library.java         main logic (borrow, return, fine, search)
    DataStore.java       saving and loading files
    LibraryException.java
    Main.java            the menu
src/test/java/com/college/library/
    LibraryTest.java     tests
```

## How to run
You need JDK 17 or above.

```
mkdir out
javac -d out src/main/java/com/college/library/*.java src/test/java/com/college/library/*.java
java -cp out com.college.library.Main
```

To run the tests:
```
java -cp out com.college.library.LibraryTest
```

Sample member ID is `1`, sample ISBNs are `101` to `105`, admin PIN is `1234`.

## Screenshot
(add your own screenshot of the program running here)

## Things I want to add later
- Connect to a MySQL database using JDBC
- Login for members
- A simple GUI
