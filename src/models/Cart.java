package models;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Cart {

    private String userId;
    private List<CartItem> items;

    public Cart(String userId) {
        this.userId = userId;
        this.items = new ArrayList<>();
    }

    public String getUserId() { return userId; }

    public List<CartItem> getItems() { return items; }

    public void addItem(Product product, int quantity) {
        Optional<CartItem> found = items.stream()
                .filter(i -> i.getProduct().getId().equals(product.getId()))
                .findFirst();

        if (found.isPresent()) {
            found.get().setQuantity(found.get().getQuantity() + quantity);
        } else {
            items.add(new CartItem(product, quantity));
        }
    }

    public boolean removeItem(String productId) {
        return items.removeIf(i -> i.getProduct().getId().equals(productId));
    }

    public boolean updateQuantity(String productId, int newQty) {
        for (CartItem item : items) {
            if (item.getProduct().getId().equals(productId)) {
                item.setQuantity(newQty);
                return true;
            }
        }
        return false;
    }

    public double getTotal() {
        return items.stream().mapToDouble(CartItem::getSubtotal).sum();
    }

    public void clear() {
        items.clear();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}
