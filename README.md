# YSL Beauty – Online Shopping Cart

## Student Information
- **Name:** Azema Kutmanova
- **Group:** COMFCI-25
- **Project Title:** YSL Beauty – Online Shopping Cart System
- **Language:** Java
- **Presentation: https://canva.link/xkq8p041gukhupl

---

## Description

YSL Beauty is a command-line application for managing an online shopping cart. Users can browse products, add them to their personal cart, and manage quantities. Admins can create and manage both physical and digital products, as well as user accounts. All data is saved to files between sessions, and products can be exported or imported in CSV and JSON formats.

---

## Objectives

- Build a fully functional CLI shopping cart with user accounts
- Demonstrate core OOP principles: encapsulation, inheritance, and polymorphism
- Implement persistent file-based data storage
- Support data export and import in multiple formats
- Provide clear input validation and error handling throughout

---

## Project Requirements

1. **Add products to cart** – users can search for products and add them by ID
2. **Update cart items** – quantity can be changed or set to 0 to remove
3. **Remove items from cart** – individual items can be deleted
4. **View cart with total** – displays all cart items with subtotals and grand total
5. **CRUD for products** – admin can create, read, update, and delete products
6. **CRUD for users** – admin can view, edit, and delete user accounts
7. **User registration and login** – accounts are saved and validated against email and password
8. **Input validation** – email format, non-empty fields, positive numbers enforced
9. **File persistence** – products and users saved to `.txt` files automatically
10. **CSV export/import** – products can be exported to or imported from CSV
11. **JSON export** – products can be exported to JSON format
12. **Product search** – search products by name keyword
13. **Two product types** – Physical (with weight, category) and Digital (with URL, file size)

---

## OOP Principles

### Encapsulation
All model fields are private with public getters and setters. Example:

```java
public class Product {
    private String id;
    private double price;

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
}
```

### Inheritance
`Product` is an abstract parent class. `PhysicalProduct` and `DigitalProduct` both extend it and override abstract methods `getType()` and `toFileLine()`.

```
Product  (abstract)
├── PhysicalProduct
└── DigitalProduct
```

### Polymorphism
The `ProductManager` stores all products as `List<Product>`, and calls `p.getType()`, `p.toFileLine()`, and `p.toString()` polymorphically — each subclass provides its own implementation.

---

## Project Structure

```
ShoppingCart/
├── src/
│   ├── Main.java
│   ├── models/
│   │   ├── Product.java          # abstract base class
│   │   ├── PhysicalProduct.java  # extends Product
│   │   ├── DigitalProduct.java   # extends Product
│   │   ├── CartItem.java
│   │   ├── Cart.java
│   │   └── User.java
│   ├── managers/
│   │   ├── ProductManager.java   # CRUD for products
│   │   ├── CartManager.java      # cart operations
│   │   └── UserManager.java      # CRUD for users
│   ├── storage/
│   │   ├── FileStorage.java      # load/save products and users
│   │   └── DataExporter.java     # CSV and JSON export/import
│   └── utils/
│       ├── Validator.java        # input validation helpers
│       └── ConsoleHelper.java    # prompts and formatting
└── data/
    ├── products.txt
    └── users.txt
```

---

## How to Run

### In IntelliJ IDEA

1. Open IntelliJ IDEA → **File → Open** → select the `ShoppingCart` folder
2. Mark `src` as **Sources Root** (right-click → Mark Directory as → Sources Root)
3. Open `Main.java`
4. Click the green ▶ Run button

> Make sure a `data/` folder exists in the project root before running (or the app creates it on first save).

### From terminal (Java 17+)
```bash
cd ShoppingCart
javac -d out $(find src -name "*.java")
cd out
java Main
```

---

## Data Files

| File | Contents |
|------|----------|
| `data/products.txt` | Products stored as pipe-delimited lines |
| `data/users.txt` | Users stored as pipe-delimited lines |

Example `products.txt`:
```
PHYSICAL|P001|Laptop|999.99|10|2.10|Electronics
DIGITAL|D001|Photoshop|29.99|999|https://example.com/dl|450.00
```

---

## Import / Export

- **CSV Export:** saves all products with headers to a `.csv` file
- **JSON Export:** saves all products as a JSON array
- **CSV Import:** reads products from a `.csv` file, skips duplicate IDs

---

## Test Cases

| Action | Input | Expected Output |
|--------|-------|-----------------|
| Register | name=Alex, email=alex@mail.com, pass=1234 | "Registered! Your ID: U001" |
| Login wrong pass | email=alex@mail.com, pass=wrong | "Wrong email or password." |
| Add product | ID=P001, qty=2 | "Added to cart: Laptop x2" |
| Add to cart (no stock) | ID=P001, qty=999 | "Not enough stock. Available: 10" |
| Invalid email | email=notanemail | "Invalid email format." |
| Delete product | ID=P001, confirm=yes | "Deleted." |
| Export CSV | path=data/export.csv | "Exported N products to data/export.csv" |

---

## Algorithms and Data Structures

- **`List<Product>`** – main collection for the product catalog, supports O(n) search
- **`Map<String, Cart>`** – maps each userId to their cart for O(1) lookup
- **`Optional<T>`** – used for safe lookups without null checks
- **Stream API** – used for filtering (search, findById, removeIf)

---

## Challenges

- Designing the file format to support two different product types in one file required a type prefix (`PHYSICAL|` / `DIGITAL|`) so parsing can reconstruct the correct subclass.
- Keeping the cart in memory (not persisted) was a conscious tradeoff — cart state is session-based like most real shopping carts.
