package ATM;

import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ATMSystem {
    static class Transaction {
        String type; double amount; String date;
        Transaction(String t, double a) {
            this.type = t; this.amount = a;
            this.date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
        }
        public String toString() { return String.format("%s: ₹%.2f on %s", type, amount, date); }
    }

    static class User {
        String accNo, pin, name;
        double balance = 5000;
        int attempts = 0;
        boolean isAdmin, isLocked = false;
        List<Transaction> history = new ArrayList<>();
        User(String a, String p, String n, boolean ad) { accNo = a; pin = p; name = n; isAdmin = ad; }
        
        void addTransaction(String type, double amt) {
            history.add(new Transaction(type, amt));
            if (history.size() > 5) history.remove(0);
        }
    }

    private static Scanner sc = new Scanner(System.in);
    private static List<User> users = new ArrayList<>();
    private static double atmCash = 100000;
    private static User currentUser = null;

    public static void main(String[] args) {
        users.add(new User("100100", "1234", "Admin User", true));
        users.add(new User("200200", "4321", "John Doe", false));
        users.add(new User("300300", "0000", "Jane Smith", false));

        while (true) {
            if (currentUser == null) login();
            else if (currentUser.isAdmin) adminMenu();
            else userMenu();
        }
    }

    private static String input() { return sc.hasNextLine() ? sc.nextLine().trim() : ""; }

    private static void login() {
        System.out.println("\n=== ATM Login ===");
        System.out.print("Account Number (6 digits): "); String acc = input();
        
        User foundUser = null;
        for (User u : users) if (u.accNo.equals(acc)) { foundUser = u; break; }

        if (foundUser == null) { System.out.println("Account not found."); return; }
        if (foundUser.isLocked) { System.out.println("Account is locked due to multiple failed attempts."); return; }

        System.out.print("PIN (4 digits): "); String p = input();
        if (foundUser.pin.equals(p)) {
            foundUser.attempts = 0;
            currentUser = foundUser;
            System.out.println("Welcome, " + currentUser.name);
        } else {
            foundUser.attempts++;
            if (foundUser.attempts >= 3) {
                foundUser.isLocked = true;
                System.out.println("Incorrect PIN. Account has been LOCKED.");
            } else {
                System.out.println("Incorrect PIN. Attempts left: " + (3 - foundUser.attempts));
            }
        }
    }

    private static void userMenu() {
        System.out.println("\n--- User Menu ---");
        System.out.println("1. Balance Inquiry | 2. Withdrawal | 3. Deposit | 4. Fund Transfer | 5. Mini-Statement | 6. Logout");
        switch (input()) {
            case "1" -> System.out.println("Available Balance: Rs" + currentUser.balance);
            case "2" -> withdraw();
            case "3" -> deposit();
            case "4" -> transfer();
            case "5" -> {
                System.out.println("--- Mini-Statement ---");
                currentUser.history.forEach(System.out::println);
            }
            case "6" -> currentUser = null;
        }
    }

    private static void withdraw() {
        System.out.print("Enter amount (Max ₹10,000): ");
        double amt = Double.parseDouble(input());
        if (amt > 10000) System.out.println("Transaction limit exceeded (Max ₹10,000).");
        else if (amt > currentUser.balance) System.out.println("Insufficient balance.");
        else if (amt > atmCash) System.out.println("ATM out of cash.");
        else {
            currentUser.balance -= amt;
            atmCash -= amt;
            currentUser.addTransaction("Withdrawal", amt);
            System.out.println("Withdrawal successful! New balance: ₹" + currentUser.balance);
        }
    }

    private static void deposit() {
        System.out.print("Enter amount to deposit: ");
        double amt = Double.parseDouble(input());
        currentUser.balance += amt;
        currentUser.addTransaction("Deposit", amt);
        System.out.println("Deposit successful! New balance: ₹" + currentUser.balance);
    }

    private static void transfer() {
        System.out.print("Enter Recipient Account Number: ");
        String rAcc = input();
        User recipient = null;
        for (User u : users) if (u.accNo.equals(rAcc)) { recipient = u; break; }

        if (recipient == null || recipient == currentUser) {
            System.out.println("Invalid recipient account.");
            return;
        }

        System.out.print("Enter transfer amount: ");
        double amt = Double.parseDouble(input());
        if (amt > currentUser.balance) System.out.println("Insufficient funds.");
        else {
            currentUser.balance -= amt;
            recipient.balance += amt;
            currentUser.addTransaction("Transfer to " + rAcc, amt);
            recipient.addTransaction("Received from " + currentUser.accNo, amt);
            System.out.println("Transfer successful!");
        }
    }

    private static void adminMenu() {
        System.out.println("\n--- Admin Menu ---");
        System.out.println("1. View ATM Cash | 2. Refill ATM | 3. View All Users | 4. Unlock Account | 5. Logout");
        switch (input()) {
            case "1" -> System.out.println("Total Cash in ATM: ₹" + atmCash);
            case "2" -> {
                System.out.print("Refill amount: ");
                atmCash += Double.parseDouble(input());
                System.out.println("ATM Refilled. Current Cash: ₹" + atmCash);
            }
            case "3" -> users.forEach(u -> System.out.printf("Acc: %s | Name: %s | Bal: ₹%.2f | Locked: %s\n", u.accNo, u.name, u.balance, u.isLocked));
            case "4" -> {
                System.out.print("Account No to unlock: ");
                String acc = input();
                users.stream().filter(u -> u.accNo.equals(acc)).findFirst().ifPresent(u -> {
                    u.isLocked = false; u.attempts = 0; System.out.println("Account unlocked.");
                });
            }
            case "5" -> currentUser = null;
        }
    }
}
