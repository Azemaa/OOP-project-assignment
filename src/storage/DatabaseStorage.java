package storage;

import models.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SQLite-based storage — alternative to FileStorage.
 *
 * Setup in IntelliJ IDEA:
 * 1. Download sqlite-jdbc JAR from https://github.com/xerial/sqlite-jdbc/releases
 * 2. File → Project Structure → Libraries → "+" → Java → select the JAR
 * 3. In Main.java replace: static FileStorage storage = new FileStorage();
 *                    with: static DatabaseStorage storage = new DatabaseStorage();
 *    and update loadData() / saveData() calls accordingly.
 */
public class DatabaseStorage {

    private static final String DB_URL = "jdbc:sqlite:data/shopeasy.db";

    public DatabaseStorage() {
        initDatabase();
    }

    // ─── Init ─────────────────────────────────────────────────────

    private void initDatabase() {
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS products (
                    id      TEXT PRIMARY KEY,
                    type    TEXT NOT NULL,
                    name    TEXT NOT NULL,
                    price   REAL NOT NULL,
                    stock   INTEGER NOT NULL,
                    extra1  TEXT,
                    extra2  TEXT
                )
            """);
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id       TEXT PRIMARY KEY,
                    name     TEXT NOT NULL,
                    email    TEXT NOT NULL,
                    password TEXT NOT NULL,
                    role     TEXT NOT NULL DEFAULT 'USER'
                )
            """);
            // Seed default admin if table is empty
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users");
            if (rs.getInt(1) == 0) {
                stmt.execute("INSERT INTO users VALUES ('U000','Admin','admin@shop.com','admin123','ADMIN')");
            }
        } catch (SQLException e) {
            System.out.println("  DB init error: " + e.getMessage());
        }
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    // ─── Products ─────────────────────────────────────────────────

    public void saveProducts(List<Product> products) {
        String sql = "INSERT OR REPLACE INTO products VALUES (?,?,?,?,?,?,?)";
        try (Connection conn = connect()) {
            conn.createStatement().execute("DELETE FROM products");
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Product p : products) {
                    ps.setString(1, p.getId());
                    ps.setString(3, p.getName());
                    ps.setDouble(4, p.getPrice());
                    ps.setInt(5, p.getStock());
                    if (p instanceof PhysicalProduct ph) {
                        ps.setString(2, "PHYSICAL");
                        ps.setString(6, String.valueOf(ph.getWeightKg()));
                        ps.setString(7, ph.getCategory());
                    } else if (p instanceof DigitalProduct d) {
                        ps.setString(2, "DIGITAL");
                        ps.setString(6, d.getDownloadUrl());
                        ps.setString(7, String.valueOf(d.getFileSizeMb()));
                    }
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.out.println("  Error saving products: " + e.getMessage());
        }
    }

    public List<Product> loadProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products";
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Product p = parseProduct(rs);
                if (p != null) products.add(p);
            }
        } catch (SQLException e) {
            System.out.println("  Error loading products: " + e.getMessage());
        }
        return products;
    }

    private Product parseProduct(ResultSet rs) throws SQLException {
        String id    = rs.getString("id");
        String type  = rs.getString("type");
        String name  = rs.getString("name");
        double price = rs.getDouble("price");
        int stock    = rs.getInt("stock");
        String extra1 = rs.getString("extra1");
        String extra2 = rs.getString("extra2");

        return switch (type) {
            case "PHYSICAL" -> new PhysicalProduct(id, name, price, stock,
                    Double.parseDouble(extra1), extra2);
            case "DIGITAL"  -> new DigitalProduct(id, name, price, stock,
                    extra1, Double.parseDouble(extra2));
            default -> null;
        };
    }

    // ─── Users ────────────────────────────────────────────────────

    public void saveUsers(List<models.User> users) {
        String sql = "INSERT OR REPLACE INTO users VALUES (?,?,?,?,?)";
        try (Connection conn = connect()) {
            conn.createStatement().execute("DELETE FROM users");
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (models.User u : users) {
                    ps.setString(1, u.getId());
                    ps.setString(2, u.getName());
                    ps.setString(3, u.getEmail());
                    ps.setString(4, u.getPassword());
                    ps.setString(5, u.getRole());
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.out.println("  Error saving users: " + e.getMessage());
        }
    }

    public List<models.User> loadUsers() {
        List<models.User> users = new ArrayList<>();
        String sql = "SELECT * FROM users";
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                users.add(new models.User(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getString("role")
                ));
            }
        } catch (SQLException e) {
            System.out.println("  Error loading users: " + e.getMessage());
        }
        return users;
    }
}
