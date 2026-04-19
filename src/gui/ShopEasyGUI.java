package gui;

import managers.CartManager;
import managers.ProductManager;
import managers.UserManager;
import models.*;
import storage.FileStorage;
import utils.Validator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Optional;

/** Swing GUI for YSL Beauty Shopping Cart. */
public class ShopEasyGUI extends JFrame {

    // Colors — soft pink palette
    private static final Color BG        = new Color(255, 245, 248);
    private static final Color ACCENT    = new Color(198, 84, 120);
    private static final Color ACCENT2   = new Color(222, 120, 150);
    private static final Color DANGER    = new Color(200, 50, 50);
    private static final Color SUCCESS   = new Color(40, 150, 80);
    private static final Color TEXT_DARK = new Color(30, 30, 30);
    private static final Color TEXT_MID  = new Color(110, 80, 90);
    private static final Font  TITLE     = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font  LABEL     = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font  BTN_FONT  = new Font("Segoe UI", Font.BOLD, 13);

    // Managers
    private final ProductManager productManager = new ProductManager();
    private final UserManager    userManager    = new UserManager();
    private final CartManager    cartManager    = new CartManager();
    private final FileStorage    storage        = new FileStorage();

    private String currentUserId = null;

    // UI state
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel     cards      = new JPanel(cardLayout);

    private DefaultTableModel productTableModel;
    private DefaultTableModel cartTableModel;
    private JLabel            cartTotalLabel;
    private JTabbedPane       tabbedPane;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ShopEasyGUI().setVisible(true));
    }

    public ShopEasyGUI() {
        loadData();
        setupFrame();
        buildLoginPanel();
        buildMainPanel();
        cardLayout.show(cards, "login");
    }

    private void loadData() {
        productManager.setProducts(storage.loadProducts());
        userManager.setUsers(storage.loadUsers());
    }

    private void saveData() {
        storage.saveProducts(productManager.getAllProducts());
        storage.saveUsers(userManager.getAllUsers());
    }

    // Frame setup
    private void setupFrame() {
        setTitle("YSL Beauty – Online Shopping Cart");
        setSize(980, 650);
        setMinimumSize(new Dimension(800, 550));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setContentPane(cards);
    }

    // LOGIN PANEL
    private void buildLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(40, 50, 40, 50));
        card.setPreferredSize(new Dimension(380, 420));

        JLabel title = new JLabel("YSL Beauty");
        title.setFont(TITLE);
        title.setForeground(ACCENT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Online Shopping Cart");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(TEXT_MID);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField emailField    = styledField();
        JPasswordField passField = new JPasswordField();
        styleField(passField);
        JTextField nameField = styledField();
        nameField.setVisible(false);

        JLabel emailLbl = fieldLabel("Email");
        JLabel passLbl  = fieldLabel("Password");
        JLabel nameLbl  = fieldLabel("Full Name");
        nameLbl.setVisible(false);

        JLabel errLabel = new JLabel(" ");
        errLabel.setForeground(DANGER);
        errLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton loginBtn    = accentButton("Log In", ACCENT);
        JButton registerBtn = accentButton("Register", ACCENT2);
        JButton guestBtn    = accentButton("Continue as Guest", new Color(180, 140, 155));

        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        guestBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel toggleLink = new JLabel("<html><u>Don't have an account? Register</u></html>");
        toggleLink.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        toggleLink.setForeground(ACCENT);
        toggleLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggleLink.setAlignmentX(Component.CENTER_ALIGNMENT);

        final boolean[] showingLogin = {true};
        toggleLink.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                showingLogin[0] = !showingLogin[0];
                nameField.setVisible(!showingLogin[0]);
                nameLbl.setVisible(!showingLogin[0]);
                loginBtn.setVisible(showingLogin[0]);
                registerBtn.setVisible(!showingLogin[0]);
                toggleLink.setText(showingLogin[0]
                        ? "<html><u>Don't have an account? Register</u></html>"
                        : "<html><u>Already have an account? Log In</u></html>");
                errLabel.setText(" ");
                card.revalidate();
                card.repaint();
            }
        });

        registerBtn.setVisible(false);

        loginBtn.addActionListener(e -> {
            String email = emailField.getText().trim();
            String pass  = new String(passField.getPassword()).trim();
            Optional<User> found = userManager.findByEmail(email);
            if (found.isEmpty() || !found.get().getPassword().equals(pass)) {
                errLabel.setText("Wrong email or password.");
            } else {
                currentUserId = found.get().getId();
                errLabel.setText(" ");
                openMainPanel();
            }
        });

        registerBtn.addActionListener(e -> {
            String name  = nameField.getText().trim();
            String email = emailField.getText().trim();
            String pass  = new String(passField.getPassword()).trim();

            if (!Validator.isNotBlank(name))    { errLabel.setText("Name is required."); return; }
            if (!Validator.isValidEmail(email)) { errLabel.setText("Invalid email format."); return; }
            if (userManager.emailTaken(email))  { errLabel.setText("Email already in use."); return; }
            if (pass.length() < 4)              { errLabel.setText("Password min 4 characters."); return; }

            String id = userManager.generateId();
            userManager.addUser(new User(id, name, email, pass, "USER"));
            saveData();
            currentUserId = id;
            errLabel.setText(" ");
            openMainPanel();
        });

        guestBtn.addActionListener(e -> { currentUserId = "guest"; openMainPanel(); });

        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(sub);
        card.add(Box.createRigidArea(new Dimension(0, 28)));
        card.add(nameLbl);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(nameField);
        card.add(Box.createRigidArea(new Dimension(0, 12)));
        card.add(emailLbl);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(emailField);
        card.add(Box.createRigidArea(new Dimension(0, 12)));
        card.add(passLbl);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(passField);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(errLabel);
        card.add(Box.createRigidArea(new Dimension(0, 12)));
        card.add(loginBtn);
        card.add(registerBtn);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(guestBtn);
        card.add(Box.createRigidArea(new Dimension(0, 16)));
        card.add(toggleLink);

        panel.add(card);
        cards.add(panel, "login");
    }

    // MAIN PANEL (tabs)
    private void buildMainPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(ACCENT);
        topBar.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel appTitle = new JLabel("YSL Beauty");
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        appTitle.setForeground(Color.WHITE);

        JButton logoutBtn = new JButton("Log out");
        logoutBtn.setFont(BTN_FONT);
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setBackground(new Color(160, 50, 85));
        logoutBtn.setBorderPainted(false);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> { currentUserId = null; cardLayout.show(cards, "login"); });

        topBar.add(appTitle,  BorderLayout.WEST);
        topBar.add(logoutBtn, BorderLayout.EAST);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabbedPane.setBackground(BG);
        tabbedPane.add("🛍  Products", buildProductsTab());
        tabbedPane.add("🛒  My Cart",  buildCartTab());

        panel.add(topBar,     BorderLayout.NORTH);
        panel.add(tabbedPane, BorderLayout.CENTER);

        cards.add(panel, "main");
    }

    private void openMainPanel() {
        boolean isAdmin = isCurrentUserAdmin();
        if (tabbedPane.getTabCount() > 2) tabbedPane.removeTabAt(2);
        if (isAdmin) tabbedPane.add("⚙  Admin", buildAdminTab());
        refreshProductTable();
        refreshCartTable();
        cardLayout.show(cards, "main");
    }

    // PRODUCTS TAB
    private JPanel buildProductsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setBackground(BG);
        JTextField searchField = styledField();
        JButton searchBtn = accentButton("Search", ACCENT);
        JButton clearBtn  = accentButton("Show All", new Color(180, 140, 155));
        JPanel searchBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchBtns.setBackground(BG);
        searchBtns.add(searchBtn);
        searchBtns.add(clearBtn);
        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(searchBtns,  BorderLayout.EAST);

        String[] cols = {"ID", "Name", "Price ($)", "Stock", "Details"};
        productTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = styledTable(productTableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(280);
        table.getColumnModel().getColumn(2).setPreferredWidth(80);
        table.getColumnModel().getColumn(3).setPreferredWidth(60);
        table.getColumnModel().getColumn(4).setPreferredWidth(200);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(240, 200, 215)));

        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bottomRow.setBackground(BG);
        JTextField qtyField = styledField();
        qtyField.setPreferredSize(new Dimension(60, 32));
        JButton addBtn  = accentButton("Add to Cart", SUCCESS);
        JLabel feedback = new JLabel(" ");
        feedback.setFont(LABEL);

        bottomRow.add(new JLabel("Qty:"));
        bottomRow.add(qtyField);
        bottomRow.add(addBtn);
        bottomRow.add(feedback);

        addBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { feedback.setText("Select a product first."); feedback.setForeground(DANGER); return; }
            if ("guest".equals(currentUserId)) { feedback.setText("Please log in to add items."); feedback.setForeground(DANGER); return; }
            String id = (String) productTableModel.getValueAt(row, 0);
            String qtyText = qtyField.getText().trim();
            if (!Validator.isValidInt(qtyText) || Integer.parseInt(qtyText) <= 0) {
                feedback.setText("Enter a valid quantity."); feedback.setForeground(DANGER); return;
            }
            int qty = Integer.parseInt(qtyText);
            Optional<Product> found = productManager.findById(id);
            if (found.isEmpty()) { feedback.setText("Product not found."); feedback.setForeground(DANGER); return; }
            Product p = found.get();
            if (p.getStock() < qty) { feedback.setText("Not enough stock (" + p.getStock() + " left)."); feedback.setForeground(DANGER); return; }
            cartManager.addToCart(currentUserId, p, qty);
            refreshCartTable();
            feedback.setText("Added: " + p.getName() + " x" + qty);
            feedback.setForeground(SUCCESS);
        });

        searchBtn.addActionListener(e -> populateProductTable(productManager.searchByName(searchField.getText().trim())));
        clearBtn.addActionListener(e -> { searchField.setText(""); refreshProductTable(); });

        panel.add(searchRow, BorderLayout.NORTH);
        panel.add(scroll,    BorderLayout.CENTER);
        panel.add(bottomRow, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshProductTable() { populateProductTable(productManager.getAllProducts()); }

    private void populateProductTable(List<Product> list) {
        productTableModel.setRowCount(0);
        for (Product p : list) {
            String details = (p instanceof PhysicalProduct ph)
                    ? ph.getWeightKg() + " kg | " + ph.getCategory()
                    : (p instanceof DigitalProduct d)
                    ? d.getFileSizeMb() + " MB | " + d.getDownloadUrl()
                    : "";
            productTableModel.addRow(new Object[]{
                    p.getId(), p.getName(),
                    String.format("%.2f", p.getPrice()),
                    p.getStock(), details
            });
        }
    }

    // CART TAB
    private JPanel buildCartTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(14, 16, 14, 16));

        String[] cols = {"Product ID", "Name", "Price ($)", "Qty", "Subtotal ($)"};
        cartTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = styledTable(cartTableModel);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(240, 200, 215)));

        JPanel bottom = new JPanel(new BorderLayout(10, 0));
        bottom.setBackground(BG);

        cartTotalLabel = new JLabel("Total: $0.00");
        cartTotalLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        cartTotalLabel.setForeground(ACCENT);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setBackground(BG);
        JTextField newQtyField = styledField();
        newQtyField.setPreferredSize(new Dimension(60, 32));
        newQtyField.setToolTipText("New quantity (0 = remove)");

        JButton updateBtn = accentButton("Update Qty", ACCENT2);
        JButton removeBtn = accentButton("Remove", DANGER);
        JButton clearBtn  = accentButton("Clear Cart", new Color(160, 70, 90));

        btns.add(new JLabel("New qty:"));
        btns.add(newQtyField);
        btns.add(updateBtn);
        btns.add(removeBtn);
        btns.add(clearBtn);

        updateBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) return;
            String pid = (String) cartTableModel.getValueAt(row, 0);
            String txt = newQtyField.getText().trim();
            if (!Validator.isValidInt(txt)) return;
            cartManager.updateCartItem(currentUserId, pid, Integer.parseInt(txt));
            refreshCartTable();
        });
        removeBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) return;
            cartManager.removeFromCart(currentUserId, (String) cartTableModel.getValueAt(row, 0));
            refreshCartTable();
        });
        clearBtn.addActionListener(e -> { cartManager.clearCart(currentUserId); refreshCartTable(); });

        bottom.add(cartTotalLabel, BorderLayout.WEST);
        bottom.add(btns,           BorderLayout.EAST);

        panel.add(scroll,  BorderLayout.CENTER);
        panel.add(bottom,  BorderLayout.SOUTH);
        return panel;
    }

    private void refreshCartTable() {
        if (cartTableModel == null || currentUserId == null) return;
        cartTableModel.setRowCount(0);
        double total = 0;
        for (CartItem item : cartManager.getCart(currentUserId).getItems()) {
            double sub = item.getSubtotal();
            total += sub;
            cartTableModel.addRow(new Object[]{
                    item.getProduct().getId(),
                    item.getProduct().getName(),
                    String.format("%.2f", item.getProduct().getPrice()),
                    item.getQuantity(),
                    String.format("%.2f", sub)
            });
        }
        cartTotalLabel.setText(String.format("Total: $%.2f", total));
    }

    // ADMIN TAB
    private JPanel buildAdminTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel header = new JLabel("Product Management");
        header.setFont(new Font("Segoe UI", Font.BOLD, 15));
        header.setForeground(ACCENT);

        JTable table = styledTable(productTableModel);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(240, 200, 215)));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btns.setBackground(BG);
        JButton addPhysBtn = accentButton("+ Physical", SUCCESS);
        JButton addDigBtn  = accentButton("+ Digital",  new Color(30, 120, 170));
        JButton editBtn    = accentButton("Edit",        ACCENT2);
        JButton deleteBtn  = accentButton("Delete",      DANGER);
        btns.add(addPhysBtn);
        btns.add(addDigBtn);
        btns.add(editBtn);
        btns.add(deleteBtn);

        addPhysBtn.addActionListener(e -> showAddProductDialog(true));
        addDigBtn.addActionListener(e -> showAddProductDialog(false));
        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showMsg("Select a product to edit."); return; }
            productManager.findById((String) productTableModel.getValueAt(row, 0))
                          .ifPresent(this::showEditProductDialog);
        });
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showMsg("Select a product to delete."); return; }
            String id   = (String) productTableModel.getValueAt(row, 0);
            String name = (String) productTableModel.getValueAt(row, 1);
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete \"" + name + "\"?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                productManager.deleteProduct(id);
                saveData();
                refreshProductTable();
            }
        });

        panel.add(header, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btns,   BorderLayout.SOUTH);
        return panel;
    }

    private void showAddProductDialog(boolean physical) {
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        JTextField idF = new JTextField(), nameF = new JTextField(),
                   priceF = new JTextField(), stockF = new JTextField(),
                   extra1F = new JTextField(), extra2F = new JTextField();

        form.add(new JLabel("ID (number):")); form.add(idF);
        form.add(new JLabel("Name:"));        form.add(nameF);
        form.add(new JLabel("Price:"));       form.add(priceF);
        form.add(new JLabel("Stock:"));       form.add(stockF);
        if (physical) {
            form.add(new JLabel("Weight (kg):")); form.add(extra1F);
            form.add(new JLabel("Category:"));    form.add(extra2F);
        } else {
            form.add(new JLabel("Download URL:")); form.add(extra1F);
            form.add(new JLabel("File size (MB):")); form.add(extra2F);
        }

        int result = JOptionPane.showConfirmDialog(this, form,
                "Add " + (physical ? "Physical" : "Digital") + " Product", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        String id = idF.getText().trim();
        if (!Validator.isValidId(id))  { showMsg("Invalid ID (numbers only)."); return; }
        if (productManager.exists(id)) { showMsg("ID already taken."); return; }
        if (nameF.getText().isBlank()) { showMsg("Name required."); return; }

        try {
            double price = Double.parseDouble(priceF.getText().trim());
            int    stock = Integer.parseInt(stockF.getText().trim());
            if (physical) {
                productManager.addProduct(new PhysicalProduct(id, nameF.getText().trim(), price, stock,
                        Double.parseDouble(extra1F.getText().trim()), extra2F.getText().trim()));
            } else {
                productManager.addProduct(new DigitalProduct(id, nameF.getText().trim(), price, stock,
                        extra1F.getText().trim(), Double.parseDouble(extra2F.getText().trim())));
            }
            saveData();
            refreshProductTable();
        } catch (NumberFormatException ex) { showMsg("Invalid number format."); }
    }

    private void showEditProductDialog(Product p) {
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        JTextField nameF  = new JTextField(p.getName());
        JTextField priceF = new JTextField(String.valueOf(p.getPrice()));
        JTextField stockF = new JTextField(String.valueOf(p.getStock()));
        form.add(new JLabel("Name:"));  form.add(nameF);
        form.add(new JLabel("Price:")); form.add(priceF);
        form.add(new JLabel("Stock:")); form.add(stockF);

        int result = JOptionPane.showConfirmDialog(this, form,
                "Edit Product [" + p.getId() + "]", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;
        try {
            productManager.updateProduct(p.getId(), nameF.getText().trim(),
                    Double.parseDouble(priceF.getText().trim()),
                    Integer.parseInt(stockF.getText().trim()));
            saveData();
            refreshProductTable();
        } catch (NumberFormatException ex) { showMsg("Invalid number format."); }
    }

    // Helpers
    private boolean isCurrentUserAdmin() {
        if (currentUserId == null || "guest".equals(currentUserId)) return false;
        return userManager.findById(currentUserId).map(User::isAdmin).orElse(false);
    }

    private void showMsg(String msg) { JOptionPane.showMessageDialog(this, msg); }

    private JTextField styledField() { JTextField f = new JTextField(); styleField(f); return f; }

    private void styleField(JTextField f) {
        f.setFont(LABEL);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 190, 205)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
    }

    private JButton accentButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(BTN_FONT);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(7, 16, 7, 16));
        return b;
    }

    private JTable styledTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setFont(LABEL);
        t.setRowHeight(26);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        t.getTableHeader().setBackground(ACCENT);
        t.getTableHeader().setForeground(Color.WHITE);
        t.setSelectionBackground(new Color(255, 210, 225));
        t.setSelectionForeground(TEXT_DARK);
        t.setGridColor(new Color(245, 215, 225));
        t.setFillsViewportHeight(true);
        return t;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(TEXT_MID);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
}
