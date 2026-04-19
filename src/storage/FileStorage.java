package storage;

import models.*;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/** Loads and saves products/users to plain text files. */
public class FileStorage {

    private static final String PRODUCTS_FILE = "data/products.txt";
    private static final String USERS_FILE    = "data/users.txt";

    public void saveProducts(List<Product> products) {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(PRODUCTS_FILE))) {
            for (Product p : products) { w.write(p.toFileLine()); w.newLine(); }
        } catch (IOException e) {
            System.out.println("  Error saving products: " + e.getMessage());
        }
    }

    public List<Product> loadProducts() {
        List<Product> products = new ArrayList<>();
        File file = new File(PRODUCTS_FILE);
        if (!file.exists()) return products;

        try (BufferedReader r = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.isBlank()) continue;
                Product p = parseLine(line.trim());
                if (p != null) products.add(p);
            }
        } catch (IOException e) {
            System.out.println("  Error loading products: " + e.getMessage());
        }
        return products;
    }

    /** Parses a pipe-delimited product line. Handles both '.' and ',' as decimal separator. */
    private Product parseLine(String line) {
        // Normalize: replace comma-decimals like "43,00" → "43.00"
        // Only replace commas that are between digits (decimal separator, not field separator)
        String normalized = line.replaceAll("(?<=\\d),(?=\\d)", ".");
        String[] parts = normalized.split("\\|");
        try {
            if (parts[0].equals("PHYSICAL") && parts.length >= 7) {
                return new PhysicalProduct(parts[1], parts[2],
                        Double.parseDouble(parts[3]), Integer.parseInt(parts[4]),
                        Double.parseDouble(parts[5]), parts[6]);
            } else if (parts[0].equals("DIGITAL") && parts.length >= 7) {
                return new DigitalProduct(parts[1], parts[2],
                        Double.parseDouble(parts[3]), Integer.parseInt(parts[4]),
                        parts[5], Double.parseDouble(parts[6]));
            }
        } catch (Exception e) {
            System.out.println("  Skipping corrupted line: " + line);
        }
        return null;
    }

    public void saveUsers(List<models.User> users) {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(USERS_FILE))) {
            for (models.User u : users) { w.write(u.toFileLine()); w.newLine(); }
        } catch (IOException e) {
            System.out.println("  Error saving users: " + e.getMessage());
        }
    }

    public List<models.User> loadUsers() {
        List<models.User> users = new ArrayList<>();
        File file = new File(USERS_FILE);
        if (!file.exists()) return users;

        try (BufferedReader r = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.trim().split("\\|");
                if (parts.length >= 4) {
                    String role = parts.length >= 5 ? parts[4] : "USER";
                    users.add(new models.User(parts[0], parts[1], parts[2], parts[3], role));
                }
            }
        } catch (IOException e) {
            System.out.println("  Error loading users: " + e.getMessage());
        }
        return users;
    }
}
