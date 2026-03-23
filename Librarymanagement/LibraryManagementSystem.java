package Librarymanagement;

import java.util.*;
import java.text.SimpleDateFormat;
import java.util.concurrent.TimeUnit;

public class LibraryManagementSystem {
    private static Scanner scanner = new Scanner(System.in);
    private static List<Book> books = new ArrayList<>();
    private static List<User> users = new ArrayList<>();
    private static User currentUser = null;
    private static SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

    public static void main(String[] args) {
        seedData();
        while (true) {
            if (currentUser == null) loginMenu();
            else if (currentUser.isAdmin) adminMenu();
            else borrowerMenu();
        }
    }

    private static void seedData() {
        users.add(new User("admin@lib.com", "admin123", true, "Admin"));
        users.add(new User("user@lib.com", "user123", false, "John Doe"));
        books.add(new Book("Java Programming", "101", 10, 800));
        books.add(new Book("Data Structures", "102", 5, 1200));
    }

    private static String nextLine() {
        if (scanner.hasNextLine()) return scanner.nextLine();
        return "";
    }

    private static void loginMenu() {
        System.out.println("\n--- Library Login ---");
        System.out.print("Email: "); String email = nextLine();
        System.out.print("Password: "); String password = nextLine();
        
        for (User u : users) {
            if (u.email.equalsIgnoreCase(email) && u.password.equals(password)) {
                currentUser = u;
                System.out.println("Welcome, " + u.name);
                return;
            }
        }
        System.out.println("Invalid login.");
    }

    // Module B: Inventory & Admin
    private static void adminMenu() {
        System.out.println("\n--- Admin Menu ---");
        System.out.println("1. Add Book | 2. Modify Book | 3. Delete Book | 4. Search | 5. Sort");
        System.out.println("6. Manage Users | 7. Reports | 8. Logout");
        int choice = Integer.parseInt(nextLine());

        switch (choice) {
            case 1 -> addBook();
            case 2 -> modifyBook();
            case 3 -> deleteBook();
            case 4 -> searchBooks();
            case 5 -> sortBooks();
            case 6 -> manageUsers();
            case 7 -> adminReports();
            case 8 -> currentUser = null;
        }
    }

    private static void addBook() {
        System.out.print("Name: "); String name = nextLine();
        System.out.print("ISBN: "); String isbn = nextLine();
        System.out.print("Quantity: "); int qty = Integer.parseInt(nextLine());
        System.out.print("Cost: "); double cost = Double.parseDouble(nextLine());
        books.add(new Book(name, isbn, qty, cost));
    }

    private static void modifyBook() {
        System.out.print("ISBN to modify: "); String isbn = nextLine();
        for (Book b : books) {
            if (b.isbn.equals(isbn)) {
                System.out.print("New Name: "); b.name = nextLine();
                System.out.print("New Qty: "); b.quantity = Integer.parseInt(nextLine());
                System.out.print("New Cost: "); b.cost = Double.parseDouble(nextLine());
                return;
            }
        }
    }

    private static void deleteBook() {
        System.out.print("ISBN to delete: "); String isbn = nextLine();
        books.removeIf(b -> b.isbn.equals(isbn));
    }

    private static void searchBooks() {
        System.out.print("Search (Name/ISBN): "); String q = nextLine().toLowerCase();
        books.stream().filter(b -> b.name.toLowerCase().contains(q) || b.isbn.contains(q)).forEach(System.out::println);
    }

    private static void sortBooks() {
        System.out.println("1. By Name | 2. By Quantity");
        int s = Integer.parseInt(nextLine());
        if (s == 1) books.sort(Comparator.comparing(b -> b.name));
        else books.sort(Comparator.comparingInt(b -> b.quantity));
        books.forEach(System.out::println);
    }

    private static void manageUsers() {
        System.out.println("1. Add User | 2. List Users");
        int choice = Integer.parseInt(nextLine());
        if (choice == 1) {
            System.out.print("Email: "); String e = nextLine();
            System.out.print("Password: "); String p = nextLine();
            System.out.print("Name: "); String n = nextLine();
            users.add(new User(e, p, false, n));
        } else {
            users.forEach(u -> System.out.println(u.name + " (" + u.email + ") Balance: ₹" + u.balance));
        }
    }

    // Module E: Admin Reports
    private static void adminReports() {
        System.out.println("\n--- Reports ---");
        System.out.println("1. Low Stock | 2. Never Borrowed | 3. Popular | 4. Outstanding | 5. Status by ISBN");
        int r = Integer.parseInt(nextLine());
        switch (r) {
            case 1 -> books.stream().filter(b -> b.quantity < 3).forEach(System.out::println);
            case 2 -> books.stream().filter(b -> b.borrowCount == 0).forEach(System.out::println);
            case 3 -> books.stream().filter(b -> b.borrowCount > 5).forEach(System.out::println);
            case 4 -> users.forEach(u -> u.records.stream().filter(rec -> rec.retDate == null)
                    .forEach(rec -> System.out.println(u.name + " has " + rec.book.name)));
            case 5 -> {
                System.out.print("ISBN: "); String isbn = nextLine();
                users.forEach(u -> u.records.stream().filter(rec -> rec.book.isbn.equals(isbn) && rec.retDate == null)
                        .forEach(rec -> System.out.println("User: " + u.name + " | Due: " + dateFormat.format(rec.dueDate))));
            }
        }
    }

    // Module C & D: Borrower & Fines
    private static void borrowerMenu() {
        System.out.println("\n--- Borrower Menu (Balance: ₹" + currentUser.balance + ") ---");
        System.out.println("1. Borrow | 2. Return | 3. Extend | 4. Lost Book | 5. Lost Card | 6. History | 7. Logout");
        int choice = Integer.parseInt(nextLine());
        switch (choice) {
            case 1 -> borrowBook();
            case 2 -> returnBook();
            case 3 -> extendBook();
            case 4 -> reportLost(1);
            case 5 -> reportLost(2);
            case 6 -> viewHistory();
            case 7 -> currentUser = null;
        }
    }

    private static void borrowBook() {
        if (currentUser.records.stream().filter(r -> r.retDate == null).count() >= 3) {
            System.out.println("Max 3 books."); return;
        }
        if (currentUser.balance < 500) {
            System.out.println("Security deposit (₹500) required."); return;
        }
        System.out.print("ISBN to borrow: "); String isbn = nextLine();
        for (Book b : books) {
            if (b.isbn.equals(isbn) && b.quantity > 0) {
                b.quantity--; b.borrowCount++;
                Calendar cal = Calendar.getInstance(); Date issue = cal.getTime();
                cal.add(Calendar.DAY_OF_YEAR, 15);
                currentUser.records.add(new Record(b, issue, cal.getTime()));
                System.out.println("Borrowed! Due: " + dateFormat.format(cal.getTime()));
                return;
            }
        }
    }

    private static void returnBook() {
        System.out.print("ISBN to return: "); String isbn = nextLine();
        System.out.print("Return Date (DD/MM/YYYY): ");
        try {
            Date retDate = dateFormat.parse(nextLine());
            for (Record r : currentUser.records) {
                if (r.book.isbn.equals(isbn) && r.retDate == null) {
                    r.retDate = retDate; r.book.quantity++;
                    double fine = calculateFine(r);
                    currentUser.balance -= fine;
                    System.out.println("Returned. Fine: ₹" + fine);
                    return;
                }
            }
        } catch (Exception e) { System.out.println("Error."); }
    }

    private static double calculateFine(Record r) {
        long diff = r.retDate.getTime() - r.dueDate.getTime();
        long days = TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
        if (days <= 0) return 0;
        double fine = days * 2;
        if (days > 10) fine *= Math.pow(2, (int)(days / 10));
        return Math.min(fine, r.book.cost * 0.8);
    }

    private static void extendBook() {
        System.out.print("ISBN to extend: "); String isbn = nextLine();
        for (Record r : currentUser.records) {
            if (r.book.isbn.equals(isbn) && r.retDate == null) {
                if (r.extensions >= 2) { System.out.println("Max extensions reached."); return; }
                Calendar cal = Calendar.getInstance(); cal.setTime(r.dueDate);
                cal.add(Calendar.DAY_OF_YEAR, 15);
                r.dueDate = cal.getTime(); r.extensions++;
                System.out.println("Extended to: " + dateFormat.format(r.dueDate));
                return;
            }
        }
    }

    private static void reportLost(int type) {
        if (type == 1) {
            System.out.print("ISBN of lost book: "); String isbn = nextLine();
            for (Record r : currentUser.records) {
                if (r.book.isbn.equals(isbn) && r.retDate == null) {
                    double fee = r.book.cost * 0.5;
                    currentUser.balance -= fee; r.retDate = new Date();
                    System.out.println("Fine charged: ₹" + fee); return;
                }
            }
        } else {
            currentUser.balance -= 10;
            System.out.println("Card loss recorded. Fee: ₹10");
        }
    }

    private static void viewHistory() {
        currentUser.records.forEach(r -> System.out.println(r.book.name + " | Returned: " + (r.retDate != null ? "Yes" : "No")));
    }

    // Data Models
    static class Book {
        String name, isbn; int quantity, borrowCount = 0; double cost;
        Book(String n, String i, int q, double c) { name = n; isbn = i; quantity = q; cost = c; }
        public String toString() { return name + " [" + isbn + "] Qty: " + quantity + " Cost: ₹" + cost; }
    }

    static class User {
        String email, password, name; boolean isAdmin;
        double balance = 1500; // Initial Caution Deposit
        List<Record> records = new ArrayList<>();
        User(String e, String p, boolean a, String n) { email = e; password = p; isAdmin = a; name = n; }
    }

    static class Record {
        Book book; Date issueDate, dueDate, retDate; int extensions = 0;
        Record(Book b, Date i, Date d) { book = b; issueDate = i; dueDate = d; }
    }
}
