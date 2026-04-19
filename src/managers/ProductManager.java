package managers;

import models.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductManager {

    private List<Product> products;

    public ProductManager() {
        this.products = new ArrayList<>();
    }

    public void setProducts(List<Product> products) {
        this.products = products;
    }

    public List<Product> getAllProducts() {
        return products;
    }

    public void addProduct(Product product) {
        products.add(product);
    }

    public Optional<Product> findById(String id) {
        return products.stream()
                .filter(p -> p.getId().equalsIgnoreCase(id))
                .findFirst();
    }

    public boolean updateProduct(String id, String newName, double newPrice, int newStock) {
        Optional<Product> found = findById(id);
        if (found.isEmpty()) return false;

        Product p = found.get();
        if (!newName.isBlank()) p.setName(newName);
        if (newPrice > 0) p.setPrice(newPrice);
        if (newStock >= 0) p.setStock(newStock);
        return true;
    }

    public boolean deleteProduct(String id) {
        return products.removeIf(p -> p.getId().equalsIgnoreCase(id));
    }

    public boolean exists(String id) {
        return products.stream().anyMatch(p -> p.getId().equalsIgnoreCase(id));
    }

    public List<Product> searchByName(String keyword) {
        List<Product> result = new ArrayList<>();
        for (Product p : products) {
            if (p.getName().toLowerCase().contains(keyword.toLowerCase())) {
                result.add(p);
            }
        }
        return result;
    }
}
