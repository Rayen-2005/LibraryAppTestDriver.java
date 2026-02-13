import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class LibraryAppTestDriver {

    // ======================== MAIN TEST DRIVER ========================
    public static void main(String[] args) {

        System.out.println("Unit Test for Abstract Book Hierarchy\n");

        Book testPrint = new PrintBook("Unmasking AI", "Joy Buolamwini", 2023);
        Book testEBook = new EBook("Hello World", "Hannah Fry", 2018);

        System.out.println(testPrint);
        System.out.println(testEBook);
        System.out.println("Late Fee (Print, 5 days late): $" + testPrint.calculateLateFee(5));
        System.out.println("Late Fee (EBook, 5 days late): $" + testEBook.calculateLateFee(5));
        System.out.println();

        Library library = new Library("Tech Library", 3, 4);
        library.addBook(testPrint);
        library.addBook(testEBook);
        library.addBook(new PrintBook("Race After Technology", "Ruha Benjamin", 2019));
        library.addBook(new EBook("Deep Learning", "Ian Goodfellow", 2016));
        library.addBook(new PrintBook("The Mythical Man-Month", "Fred Brooks", 1975));
        library.addBook(new EBook("Computer Lib / Dream Machines", "Ted Nelson", 1975));

        // Load from CSV file (optional)
        LibraryLoader.loadFromCsv(library, "library_books.csv");

        library.displayCountPerShelf();
        library.printAllBooks();
        library.displayOldest();
    }

    // ======================== ABSTRACT Book CLASS ========================
    abstract static class Book {
        private String title;
        private String author;
        private int year;

        // Constructor
        public Book(String title, String author, int year) {
            this.title = title;
            this.author = author;
            this.year = year;
        }

        // Getters
        public String getTitle() { return title; }
        public String getAuthor() { return author; }
        public int getYear() { return year; }

        // Shared behavior using polymorphism
        public final double calculateLateFee(int daysLate) {
            if (daysLate <= 0) return 0;
            return daysLate * getDailyLateFee();
        }

        // Abstract methods implemented by subclasses
        public abstract int getLoanDays();
        public abstract double getDailyLateFee();

        // Common toString format
        public String toString() {
            return "\"" + title + "\" by " + author + " (" + year + ")";
        }
    }

    // ======================== SUBCLASSES ========================
    static class PrintBook extends Book {
        public PrintBook(String title, String author, int year) {
            super(title, author, year);
        }

        @Override
        public int getLoanDays() { return 21; }

        @Override
        public double getDailyLateFee() { return 0.25; }

        @Override
        public String toString() {
            return super.toString() + " [Print, " + getLoanDays() + " days, $" + getDailyLateFee() + "/day]";
        }
    }

    static class EBook extends Book {
        public EBook(String title, String author, int year) {
            super(title, author, year);
        }

        @Override
        public int getLoanDays() { return 14; }

        @Override
        public double getDailyLateFee() { return 0.10; }

        @Override
        public String toString() {
            return super.toString() + " [EBook, " + getLoanDays() + " days, $" + getDailyLateFee() + "/day]";
        }
    }

    // ======================== LIBRARY CLASS ========================
    static class Library {
        private String name;
        private Book[][] shelves;
        private int rows;
        private int cols;

        // Constructor
        public Library(String name, int numberOfShelves, int shelfCapacity) {
            this.name = name;
            this.rows = numberOfShelves;
            this.cols = shelfCapacity;
            this.shelves = new Book[rows][cols];
        }

        // Add book method
        public boolean addBook(Book book) {
            if (book == null) {
                System.out.println("Invalid book.");
                return false;
            }
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    if (shelves[i][j] == null) {
                        shelves[i][j] = book;
                        System.out.println("Added " + book.toString() +
                                           " at shelf " + (i + 1) + ", slot " + (j + 1));
                        return true;
                    }
                }
            }
            System.out.println("Library is full. Could not add: " + book.toString());
            return false;
        }

        // Print all books
        public void printAllBooks() {
            System.out.println("------------------------------------------------------------");
            System.out.println("All books in " + name);
            System.out.println("Shelf   Slot   Book Details");
            System.out.println("------------------------------------------------------------");

            int total = rows * cols;
            int count = 0;

            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    if (shelves[i][j] != null) {
                        count++;
                        System.out.printf("   %d     %d  %s%n", (i + 1), (j + 1), shelves[i][j].toString());
                    }
                }
            }
            System.out.println("(" + count + " of " + total + " slots filled)");
        }

        // Display number of books per shelf
        public void displayCountPerShelf() {
            for (int i = 0; i < rows; i++) {
                int count = 0;
                for (int j = 0; j < cols; j++) {
                    if (shelves[i][j] != null) count++;
                }
                System.out.println("Shelf " + (i + 1) + " has " + count + " books");
            }
        }

        // Display oldest book(s)
        public void displayOldest() {
            Book oldest = null;
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    if (shelves[i][j] != null) {
                        if (oldest == null || shelves[i][j].getYear() < oldest.getYear()) {
                            oldest = shelves[i][j];
                        }
                    }
                }
            }

            if (oldest == null) {
                System.out.println("Display Oldest: Library is empty.");
            } else {
                int oldestYear = oldest.getYear();
                System.out.println("------------------------------------------------------------");
                System.out.println("Oldest books in " + name);
                System.out.println("Earliest publication year: " + oldestYear);
                for (int i = 0; i < rows; i++) {
                    for (int j = 0; j < cols; j++) {
                        if (shelves[i][j] != null && shelves[i][j].getYear() == oldestYear) {
                            System.out.println(shelves[i][j].toString());
                        }
                  }
             }
         }
     }
 }

    // ======================== LIBRARY LOADER CLASS ========================
    static class LibraryLoader {

        public static void loadFromCsv(Library library, String filename) {
            try (Scanner fileScan = new Scanner(new File(filename))) {
                int lineNumber = 0;
                while (fileScan.hasNextLine()) {
                    String line = fileScan.nextLine();
                    lineNumber++;
                    Book parsed = parseBookLine(line, lineNumber);
                    if (parsed != null) {
                        boolean added = library.addBook(parsed);
                        if (!added) {
                            System.out.println("Line " + lineNumber + ": library full or invalid book.");
                        }
                    }
                }
            } catch (FileNotFoundException ex) {
                System.out.println("Could not open file: " + filename);
            }
        }

        // Parses a single line of CSV data into a Book object
        private static Book parseBookLine(String line, int lineNumber) {
            if (line == null || line.trim().isEmpty()) {
                System.out.println("Line " + lineNumber + ": empty line.");
                return null;
            }

            String[] parts = line.split(",");
            if (parts.length != 4) {
                System.out.println("Line " + lineNumber + ": wrong number of fields → " + line);
                return null;
            }

            String title = parts[0].trim();
            String author = parts[1].trim();
            String yearText = parts[2].trim();
            String type = parts[3].trim();

            int year;
            try {
                year = Integer.parseInt(yearText);
            } catch (NumberFormatException ex) {
                System.out.println("Line " + lineNumber + ": invalid year \"" + yearText + "\" → skipping line.");
                return null;
            }

            if (type.equalsIgnoreCase("P")) {
                return new PrintBook(title, author, year);
            } else if (type.equalsIgnoreCase("E")) {
                return new EBook(title, author, year);
            } else {
                System.out.println("Line " + lineNumber + ": invalid type \"" + type + "\" (use P or E).");
                return null;
            }
        }
    }
}

