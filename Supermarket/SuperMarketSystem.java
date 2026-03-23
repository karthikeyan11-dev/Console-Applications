package Supermarket;

import java.util.*;
import java.text.SimpleDateFormat;

public class SuperMarketSystem {
    static class Item {
        String id, name;
        int qty, salesCount = 0;
        double price;
        Item(String i, String n, int q, double p) { id = i; name = n; qty = q; price = p; }
    }

    static class User {
        String email, password, name;
        boolean isAdmin;
        double wallet = 1000;
        int loyaltyPoints = 0;
        User(String e, String p, String n, boolean a) { email = e; password = p; name = n; isAdmin = a; }
    }

    static class Bill {
        String billNo, customerEmail, date;
        List<String> details = new ArrayList<>();
        double total, discount;
        Bill(String no, String e, String d, double t, double disc) { billNo = no; customerEmail = e; date = d; total = t; discount = disc; }
    }

    private static Scanner sc = new Scanner(System.in);
    private static List<Item> inventory = new ArrayList<>();
    private static List<User> users = new ArrayList<>();
    private static List<Bill> bills = new ArrayList<>();
    private static User currentUser = null;
    private static SimpleDateFormat df = new SimpleDateFormat("dd-MM-yyyy");

    public static void main(String[] args) {
        users.add(new User("admin@shop.com", "admin123", "Super Admin", true));
        users.add(new User("user@shop.com", "user123", "John Doe", false));
        inventory.add(new Item("P001", "Milk", 50, 40));
        inventory.add(new Item("P002", "Bread", 30, 25));

        while (true) {
            if (currentUser == null) login();
            else if (currentUser.isAdmin) adminMenu();
            else customerMenu();
        }
    }

    private static String input() { return sc.hasNextLine() ? sc.nextLine().trim() : ""; }

    private static void login() {
        System.out.println("\n=== Supermarket Login ===");
        System.out.print("Email: "); String e = input();
        System.out.print("Password: "); String p = input();
        for (User u : users) {
            if (u.email.equalsIgnoreCase(e) && u.password.equals(p)) {
                currentUser = u;
                System.out.println("Welcome, " + u.name);
                return;
            }
        }
        System.out.println("Invalid credentials.");
    }

    private static void adminMenu() {
        System.out.println("\n--- Admin Menu ---");
        System.out.println("1. Inventory | 2. Manage Users | 3. Search | 4. Sort | 5. Credit Customer | 6. Reports | 7. Logout");
        String ch = input();
        switch (ch) {
            case "1" -> manageInventory();
            case "2" -> manageUsers();
            case "3" -> searchItems();
            case "4" -> sortItems();
            case "5" -> creditCustomer();
            case "6" -> reports();
            case "7" -> currentUser = null;
        }
    }

    private static void manageInventory() {
        System.out.println("1. Add | 2. Modify | 3. Delete");
        String opt = input();
        if (opt.equals("1")) {
            System.out.print("ID: "); String id = input();
            System.out.print("Name: "); String n = input();
            System.out.print("Qty: "); int q = Integer.parseInt(input());
            System.out.print("Price: "); double p = Double.parseDouble(input());
            inventory.add(new Item(id, n, q, p));
        } else {
            System.out.print("Enter Item ID: "); String id = input();
            if (opt.equals("2")) {
                inventory.stream().filter(i -> i.id.equals(id)).findFirst().ifPresent(i -> {
                    System.out.print("New Name (" + i.name + "): "); i.name = input();
                    System.out.print("New Qty: "); i.qty = Integer.parseInt(input());
                    System.out.print("New Price: "); i.price = Double.parseDouble(input());
                });
            } else inventory.removeIf(i -> i.id.equals(id));
        }
    }

    private static void manageUsers() {
        System.out.println("1. Add User | 2. View All");
        if (input().equals("1")) {
            System.out.print("Email: "); String e = input();
            System.out.print("Pass: "); String p = input();
            System.out.print("Name: "); String n = input();
            System.out.print("Is Admin (y/n): "); boolean a = input().equalsIgnoreCase("y");
            users.add(new User(e, p, n, a));
        } else users.forEach(u -> System.out.println(u.email + " | " + u.name + (u.isAdmin ? " [Admin]" : "")));
    }

    private static void searchItems() {
        System.out.print("Search Name: "); String q = input().toLowerCase();
        inventory.stream().filter(i -> i.name.toLowerCase().contains(q)).forEach(i -> System.out.println(i.id + ": " + i.name + " @ " + i.price));
    }

    private static void sortItems() {
        System.out.println("1. Name | 2. Price");
        if (input().equals("1")) inventory.sort(Comparator.comparing(i -> i.name));
        else inventory.sort(Comparator.comparingDouble(i -> i.price));
        inventory.forEach(i -> System.out.println(i.name + " - " + i.price));
    }

    private static void creditCustomer() {
        System.out.print("Customer Email: "); String e = input();
        System.out.print("Amount: "); double amt = Double.parseDouble(input());
        users.stream().filter(u -> u.email.equalsIgnoreCase(e)).findFirst().ifPresent(u -> u.wallet += amt);
    }

    private static void customerMenu() {
        System.out.println("\n--- Customer Menu (Wallet: ₹" + currentUser.wallet + " | Pts: " + currentUser.loyaltyPoints + ") ---");
        System.out.println("1. Purchase | 2. History | 3. Logout");
        String ch = input();
        switch (ch) {
            case "1" -> purchase();
            case "2" -> viewHistory();
            case "3" -> currentUser = null;
        }
    }

    private static void purchase() {
        Map<Item, Integer> cart = new HashMap<>();
        while (true) {
            System.out.println("\n1. Add Item | 2. Edit Cart | 3. Delete Item | 4. Checkout | 5. Cancel");
            String op = input();
            if (op.equals("4")) { checkout(cart); return; }
            if (op.equals("5")) return;
            if (op.equals("1")) {
                inventory.forEach(i -> System.out.println(i.id + " | " + i.name + " | ₹" + i.price + " (Avail: " + i.qty + ")"));
                System.out.print("ID: "); String id = input();
                System.out.print("Qty: "); int q = Integer.parseInt(input());
                inventory.stream().filter(i -> i.id.equals(id) && i.qty >= q).findFirst().ifPresentOrElse(i -> cart.put(i, cart.getOrDefault(i, 0) + q), () -> System.out.println("Invalid ID or Qty."));
            } else {
                System.out.print("Item ID in cart: "); String id = input();
                cart.keySet().stream().filter(i -> i.id.equals(id)).findFirst().ifPresent(i -> {
                    if (op.equals("2")) { System.out.print("New Qty: "); cart.put(i, Integer.parseInt(input())); }
                    else cart.remove(i);
                });
            }
        }
    }

    private static void checkout(Map<Item, Integer> cart) {
        if (cart.isEmpty()) return;
        double total = cart.entrySet().stream().mapToDouble(e -> e.getKey().price * e.getValue()).sum();
        double discount = 0;
        if (total > 5000) { currentUser.wallet += 100; discount += 100; System.out.println("Rule 1 applied: ₹100 added to wallet."); }
        if (currentUser.loyaltyPoints >= 50) { discount += 100; currentUser.loyaltyPoints -= 50; System.out.println("Rule 2 applied: ₹100 loyalty discount."); }
        
        double payable = total - discount;
        if (currentUser.wallet < payable) { System.out.println("Insufficient funds. Need ₹" + payable); return; }
        
        currentUser.wallet -= payable;
        currentUser.loyaltyPoints += (int)(payable / 100);
        String billNo = "B" + (bills.size() + 1001);
        String date = df.format(new java.util.Date());
        Bill b = new Bill(billNo, currentUser.email, date, total, discount);
        cart.forEach((i, q) -> {
            i.qty -= q; i.salesCount += q;
            b.details.add(i.name + " x " + q + " = ₹" + (i.price * q));
        });
        bills.add(b);
        System.out.println("Purchase Successful! Bill No: " + billNo + " | Total: ₹" + payable);
    }

    private static void viewHistory() {
        System.out.println("1. Search by Bill No | 2. Search by Date");
        String opt = input();
        System.out.print("Enter value: "); String val = input();
        bills.stream().filter(b -> b.customerEmail.equals(currentUser.email))
            .filter(b -> opt.equals("1") ? b.billNo.equalsIgnoreCase(val) : b.date.equals(val))
            .forEach(b -> {
                System.out.println("\nBill: " + b.billNo + " | Date: " + b.date);
                b.details.forEach(System.out::println);
                System.out.println("Total: ₹" + b.total + " | Disc: ₹" + b.discount);
            });
    }

    private static void reports() {
        System.out.println("\n--- Reports ---");
        System.out.println("1. Low Stock | 2. Never Bought | 3. High Value Customers | 4. Sales Summary");
        switch (input()) {
            case "1" -> inventory.stream().filter(i -> i.qty < 5).forEach(i -> System.out.println(i.name + " (" + i.qty + ")"));
            case "2" -> inventory.stream().filter(i -> i.salesCount == 0).forEach(i -> System.out.println(i.name));
            case "3" -> users.stream().filter(u -> !u.isAdmin).sorted((u1, u2) -> Double.compare(u2.wallet, u1.wallet)).limit(5).forEach(u -> System.out.println(u.name + " (Wallet: " + u.wallet + ")"));
            case "4" -> {
                double totalSales = bills.stream().mapToDouble(b -> b.total - b.discount).sum();
                System.out.println("Total Sales: ₹" + totalSales + " | Total Bills: " + bills.size());
            }
        }
    }
}
