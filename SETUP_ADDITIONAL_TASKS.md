# Additional Tasks — Setup Guide

## ✅ Task 3: User Roles (works immediately, no setup needed)

Default admin account:
- Email:    admin@shop.com
- Password: admin123

Regular users who register get role = USER automatically.
Admin sees "Manage Products" and "Manage Users" menus; regular users do not.

---

## ✅ Task 1: Swing GUI (works immediately, no setup needed)

To launch the GUI in IntelliJ IDEA:
1. Open `src/gui/ShopEasyGUI.java`
2. Click the green ▶ button next to `public static void main`
3. The window opens — login with admin@shop.com / admin123 or register

Features:
- Products tab: browse, search, add to cart
- My Cart tab: view, update qty, remove, clear
- Admin tab (admin only): add Physical/Digital, edit, delete

---

## ✅ Task 2: SQLite Database (requires one JAR download)

### Step 1 — Download the JAR
Go to: https://github.com/xerial/sqlite-jdbc/releases
Download: `sqlite-jdbc-3.x.x.jar` (latest version)

### Step 2 — Add to IntelliJ IDEA
1. File → Project Structure  (Ctrl+Alt+Shift+S)
2. Left panel → Libraries
3. Click "+" → Java
4. Select the downloaded sqlite-jdbc JAR
5. Click OK → Apply

### Step 3 — Switch storage in Main.java
Replace line:
    static FileStorage storage = new FileStorage();
With:
    static DatabaseStorage storage = new DatabaseStorage();

Also add the import at the top:
    import storage.DatabaseStorage;

### Step 4 — Switch storage in ShopEasyGUI.java (for GUI)
Replace line:
    private final FileStorage storage = new FileStorage();
With:
    private final DatabaseStorage storage = new DatabaseStorage();

The DB file will be created automatically at data/shopeasy.db on first run.
