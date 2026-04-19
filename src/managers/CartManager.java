package managers;

import models.Cart;
import models.CartItem;
import models.Product;

import java.util.HashMap;
import java.util.Map;

public class CartManager {

    private Map<String, Cart> userCarts;

    public CartManager() {
        this.userCarts = new HashMap<>();
    }

    public Cart getCart(String userId) {
        userCarts.putIfAbsent(userId, new Cart(userId));
        return userCarts.get(userId);
    }

    public void addToCart(String userId, Product product, int quantity) {
        Cart cart = getCart(userId);

        if (product.getStock() < quantity) {
            System.out.println("  Not enough stock. Available: " + product.getStock());
            return;
        }

        cart.addItem(product, quantity);
        System.out.println("  Added to cart: " + product.getName() + " x" + quantity);
    }

    public boolean removeFromCart(String userId, String productId) {
        Cart cart = getCart(userId);
        boolean removed = cart.removeItem(productId);
        if (removed) System.out.println("  Item removed from cart.");
        else System.out.println("  Item not found in cart.");
        return removed;
    }

    public boolean updateCartItem(String userId, String productId, int newQty) {
        if (newQty <= 0) {
            return removeFromCart(userId, productId);
        }
        Cart cart = getCart(userId);
        boolean updated = cart.updateQuantity(productId, newQty);
        if (updated) System.out.println("  Quantity updated.");
        else System.out.println("  Item not found in cart.");
        return updated;
    }

    public void printCart(String userId) {
        Cart cart = getCart(userId);
        if (cart.isEmpty()) {
            System.out.println("  Cart is empty.");
            return;
        }

        System.out.println("  ─────────────────────────────────────────");
        System.out.printf("  %-26s %-6s %s%n", "Product", "Qty", "Subtotal");
        System.out.println("  ─────────────────────────────────────────");

        for (CartItem item : cart.getItems()) {
            System.out.println("  " + item);
        }

        System.out.println("  ─────────────────────────────────────────");
        System.out.printf("  Total: $%.2f%n", cart.getTotal());
    }

    public void clearCart(String userId) {
        getCart(userId).clear();
        System.out.println("  Cart cleared.");
    }
}
