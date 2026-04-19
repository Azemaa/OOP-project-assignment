import managers.CartManager;
import managers.ProductManager;
import managers.UserManager;
import models.*;
import storage.DataExporter;
import storage.DatabaseStorage;
import storage.FileStorage;
import utils.ConsoleHelper;
import utils.Validator;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    static ProductManager productManager = new ProductManager();
    static UserManager userManager = new UserManager();
    static CartManager cartManager = new CartManager();
    static DatabaseStorage storage = new DatabaseStorage();
    static DataExporter exporter = new DataExporter();
    static Scanner sc = new Scanner(System.in);

    static String currentUserId = null;

    public static void main(String[] args) {
        loadData();
        System.out.println("\n  Welcome to YSL Beauty - Online Shopping Cart");

        while (true) {
            if (currentUserId == null) {
                showAuthMenu();
            } else {
                showMainMenu();
            }
        }
    }

    static void showAuthMenu() {
        ConsoleHelper.printHeader("Account");
        System.out.println("  1. Log in");
        System.out.println("  2. Register");
        System.out.println("  3. Continue as Guest");
        System.out.println("  0. Exit");
        ConsoleHelper.printLine();

        String choice = ConsoleHelper.prompt("Choose");
        switch (choice) {
            case "1" -> login();
            case "2" -> register();
            case "3" -> currentUserId = "guest";
            case "0" -> {
                saveData();
                System.out.println("\n  Goodbye!\n");
                System.exit(0);
            }
            default -> System.out.println("  Invalid option.");
        }
    }

    static void login() {
        String email = ConsoleHelper.prompt("Email");
        String pass = ConsoleHelper.prompt("Password");

        Optional<User> found = userManager.findByEmail(email);
        if (found.isEmpty() || !found.get().getPassword().equals(pass)) {
            System.out.println("  Wrong email or password.");
            return;
        }
        currentUserId = found.get().getId();
        System.out.println("  Logged in as " + found.get().getName());
    }

    static void register() {
        String name = ConsoleHelper.prompt("Your name");
        if (!Validator.isNotBlank(name)) {
            System.out.println("  Name cannot be empty.");
            return;
        }

        String email = ConsoleHelper.prompt("Email");
        if (!Validator.isValidEmail(email)) {
            System.out.println("  Invalid email format.");
            return;
        }

        if (userManager.emailTaken(email)) {
            System.out.println("  Email already registered.");
            return;
        }

        String pass = ConsoleHelper.prompt("Password");
        if (pass.length() < 4) {
            System.out.println("  Password must be at least 4 characters.");
            return;
        }

        String id = userManager.generateId();
        userManager.addUser(new User(id, name, email, pass));
        System.out.println("  Registered! Your ID: " + id);
        currentUserId = id;
    }

    static void showMainMenu() {
        boolean isAdmin = isCurrentUserAdmin();
        ConsoleHelper.printHeader("Main Menu  [User: " + currentUserId + (isAdmin ? " | ADMIN" : "") + "]");
        System.out.println("  1. Browse Products");
        System.out.println("  2. My Cart");
        if (isAdmin) {
            System.out.println("  3. Manage Products  (admin)");
            System.out.println("  4. Manage Users     (admin)");
        }
        System.out.println("  5. Import / Export");
        System.out.println("  6. Log out");
        System.out.println("  0. Exit");
        ConsoleHelper.printLine();

        String choice = ConsoleHelper.prompt("Choose");
        switch (choice) {
            case "1" -> productsMenu();
            case "2" -> cartMenu();
            case "3" -> { if (isAdmin) adminProductsMenu(); else System.out.println("  Access denied."); }
            case "4" -> { if (isAdmin) adminUsersMenu(); else System.out.println("  Access denied."); }
            case "5" -> importExportMenu();
            case "6" -> { currentUserId = null; System.out.println("  Logged out."); }
            case "0" -> {
                saveData();
                System.out.println("\n  Goodbye!\n");
                System.exit(0);
            }
            default -> System.out.println("  Invalid option.");
        }
    }

    static boolean isCurrentUserAdmin() {
        if (currentUserId == null || currentUserId.equals("guest")) return false;
        return userManager.findById(currentUserId)
                .map(u -> u.isAdmin())
                .orElse(false);
    }

    // ─── Products ────────────────────────────────────────────────

    static void productsMenu() {
        ConsoleHelper.printHeader("Products");
        System.out.println("  1. View all products");
        System.out.println("  2. Search by name");
        System.out.println("  3. Add product to cart");
        System.out.println("  0. Back");
        ConsoleHelper.printLine();

        String choice = ConsoleHelper.prompt("Choose");
        switch (choice) {
            case "1" -> { listProducts(); ConsoleHelper.pause(); }
            case "2" -> { searchProducts(); ConsoleHelper.pause(); }
            case "3" -> addToCartFlow();
            case "0" -> {}
            default -> System.out.println("  Invalid option.");
        }
    }

    static void listProducts() {
        List<Product> all = productManager.getAllProducts();
        if (all.isEmpty()) {
            System.out.println("  No products found.");
            return;
        }
        System.out.println();
        all.forEach(p -> System.out.println("  " + p));
    }

    static void searchProducts() {
        String kw = ConsoleHelper.prompt("Search keyword");
        List<Product> results = productManager.searchByName(kw);
        if (results.isEmpty()) {
            System.out.println("  No matches found.");
        } else {
            results.forEach(p -> System.out.println("  " + p));
        }
    }

    static void addToCartFlow() {
        listProducts();
        String id = ConsoleHelper.prompt("Product ID to add");
        Optional<Product> found = productManager.findById(id);

        if (found.isEmpty()) {
            System.out.println("  Product not found.");
            return;
        }

        int qty = ConsoleHelper.promptInt("Quantity");
        cartManager.addToCart(currentUserId, found.get(), qty);
    }

    // ─── Cart ─────────────────────────────────────────────────────

    static void cartMenu() {
        ConsoleHelper.printHeader("My Cart");
        System.out.println("  1. View cart");
        System.out.println("  2. Update quantity");
        System.out.println("  3. Remove item");
        System.out.println("  4. Clear cart");
        System.out.println("  0. Back");
        ConsoleHelper.printLine();

        String choice = ConsoleHelper.prompt("Choose");
        switch (choice) {
            case "1" -> cartManager.printCart(currentUserId);
            case "2" -> {
                String pid = ConsoleHelper.prompt("Product ID");
                int qty = ConsoleHelper.promptInt("New quantity (0 to remove)");
                cartManager.updateCartItem(currentUserId, pid, qty);
            }
            case "3" -> {
                String pid = ConsoleHelper.prompt("Product ID to remove");
                cartManager.removeFromCart(currentUserId, pid);
            }
            case "4" -> cartManager.clearCart(currentUserId);
            case "0" -> {}
            default -> System.out.println("  Invalid option.");
        }
    }

    // ─── Admin: Products ─────────────────────────────────────────

    static void adminProductsMenu() {
        ConsoleHelper.printHeader("Admin – Products");
        System.out.println("  1. Add Physical Product");
        System.out.println("  2. Add Digital Product");
        System.out.println("  3. Edit Product");
        System.out.println("  4. Delete Product");
        System.out.println("  5. View all");
        System.out.println("  0. Back");
        ConsoleHelper.printLine();

        String choice = ConsoleHelper.prompt("Choose");
        switch (choice) {
            case "1" -> addPhysicalProduct();
            case "2" -> addDigitalProduct();
            case "3" -> editProduct();
            case "4" -> deleteProduct();
            case "5" -> listProducts();
            case "0" -> {}
            default -> System.out.println("  Invalid option.");
        }
    }

    static void addPhysicalProduct() {
        String id = ConsoleHelper.prompt("Product ID (e.g. 1, 2, 3)");
        if (!Validator.isValidId(id)) { System.out.println("  Invalid ID format."); return; }
        if (productManager.exists(id)) { System.out.println("  ID already taken."); return; }

        String name = ConsoleHelper.prompt("Name");
        if (!Validator.isNotBlank(name)) { System.out.println("  Name required."); return; }

        double price = ConsoleHelper.promptDouble("Price");
        int stock = ConsoleHelper.promptInt("Stock");
        double weight = ConsoleHelper.promptDouble("Weight (kg)");
        String category = ConsoleHelper.prompt("Category");

        productManager.addProduct(new PhysicalProduct(id, name, price, stock, weight, category));
        System.out.println("  Product added.");
        saveData();
    }

    static void addDigitalProduct() {
        String id = ConsoleHelper.prompt("Product ID (e.g. 1, 2, 3)");
        if (!Validator.isValidId(id)) { System.out.println("  Invalid ID format."); return; }
        if (productManager.exists(id)) { System.out.println("  ID already taken."); return; }

        String name = ConsoleHelper.prompt("Name");
        if (!Validator.isNotBlank(name)) { System.out.println("  Name required."); return; }

        double price = ConsoleHelper.promptDouble("Price");
        int stock = ConsoleHelper.promptInt("Stock (licenses)");
        String url = ConsoleHelper.prompt("Download URL");
        double size = ConsoleHelper.promptDouble("File size (MB)");

        productManager.addProduct(new DigitalProduct(id, name, price, stock, url, size));
        System.out.println("  Digital product added.");
        saveData();
    }

    static void editProduct() {
        listProducts();
        String id = ConsoleHelper.prompt("Product ID to edit");
        Optional<Product> found = productManager.findById(id);

        if (found.isEmpty()) { System.out.println("  Not found."); return; }

        System.out.println("  Leave blank to keep current value.");
        String name = ConsoleHelper.prompt("New name");
        String priceStr = ConsoleHelper.prompt("New price");
        String stockStr = ConsoleHelper.prompt("New stock");

        double price = priceStr.isBlank() ? -1 : Double.parseDouble(priceStr);
        int stock = stockStr.isBlank() ? -1 : Integer.parseInt(stockStr);

        productManager.updateProduct(id, name, price, stock);
        System.out.println("  Product updated.");
        saveData();
    }

    static void deleteProduct() {
        listProducts();
        String id = ConsoleHelper.prompt("Product ID to delete");
        String confirm = ConsoleHelper.prompt("Are you sure? (yes/no)");

        if (!confirm.equalsIgnoreCase("yes")) { System.out.println("  Cancelled."); return; }

        boolean deleted = productManager.deleteProduct(id);
        System.out.println(deleted ? "  Deleted." : "  Product not found.");
        if (deleted) saveData();
    }

    // ─── Admin: Users ─────────────────────────────────────────────

    static void adminUsersMenu() {
        ConsoleHelper.printHeader("Admin – Users");
        System.out.println("  1. View all users");
        System.out.println("  2. Edit user");
        System.out.println("  3. Delete user");
        System.out.println("  0. Back");
        ConsoleHelper.printLine();

        String choice = ConsoleHelper.prompt("Choose");
        switch (choice) {
            case "1" -> userManager.getAllUsers().forEach(u -> System.out.println("  " + u));
            case "2" -> {
                String id = ConsoleHelper.prompt("User ID");
                String name = ConsoleHelper.prompt("New name");
                String email = ConsoleHelper.prompt("New email");
                if (!email.isBlank() && !Validator.isValidEmail(email)) {
                    System.out.println("  Invalid email.");
                    return;
                }
                boolean ok = userManager.updateUser(id, name, email);
                System.out.println(ok ? "  Updated." : "  User not found.");
                if (ok) saveData();
            }
            case "3" -> {
                String id = ConsoleHelper.prompt("User ID to delete");
                boolean ok = userManager.deleteUser(id);
                System.out.println(ok ? "  Deleted." : "  User not found.");
                if (ok) saveData();
            }
            case "0" -> {}
            default -> System.out.println("  Invalid option.");
        }
    }

    // ─── Import / Export ─────────────────────────────────────────

    static void importExportMenu() {
        ConsoleHelper.printHeader("Import / Export");
        System.out.println("  1. Export products to CSV");
        System.out.println("  2. Export products to JSON");
        System.out.println("  3. Import products from CSV");
        System.out.println("  0. Back");
        ConsoleHelper.printLine();

        String choice = ConsoleHelper.prompt("Choose");
        switch (choice) {
            case "1" -> {
                String path = ConsoleHelper.prompt("File path (e.g. data/export.csv)");
                exporter.exportProductsCsv(productManager.getAllProducts(), path);
            }
            case "2" -> {
                String path = ConsoleHelper.prompt("File path (e.g. data/export.json)");
                exporter.exportProductsJson(productManager.getAllProducts(), path);
            }
            case "3" -> {
                String path = ConsoleHelper.prompt("CSV file path to import");
                List<Product> imported = exporter.importProductsCsv(path);
                for (Product p : imported) {
                    if (!productManager.exists(p.getId())) {
                        productManager.addProduct(p);
                    } else {
                        System.out.println("  Skipped (duplicate ID): " + p.getId());
                    }
                }
                saveData();
            }
            case "0" -> {}
            default -> System.out.println("  Invalid option.");
        }
    }

    // ─── Persistence ─────────────────────────────────────────────

    static void loadData() {
        productManager.setProducts(storage.loadProducts());
        userManager.setUsers(storage.loadUsers());
    }

    static void saveData() {
        storage.saveProducts(productManager.getAllProducts());
        storage.saveUsers(userManager.getAllUsers());
    }
}
