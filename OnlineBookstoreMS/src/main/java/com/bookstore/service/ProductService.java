package com.bookstore.service;

import com.bookstore.model.Product;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * ProductService — manages the book catalogue (CRUD, search, pricing).
 *
 * Fan-in  (Ca) : InventoryService, CartService = 2
 * Fan-out (Ce) : 0   (no dependency on other services)
 * Instability  : 0 / (2 + 0) = 0.00  →  Fully Stable
 */
public class ProductService {

    private Map<Integer, Product> catalogue = new HashMap<>();
    private int nextId = 1;

    // ── CRUD ───────────────────────────────────────────────────────────────────

    public Product addProduct(String title, String author, String isbn,
                              String category, BigDecimal price, int stock) {
        if (title == null || title.trim().isEmpty())
            throw new IllegalArgumentException("Title is required.");
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Price must be non-negative.");

        Product p = new Product(nextId++, title, author, isbn, category, price, stock);
        catalogue.put(p.getProductId(), p);
        System.out.println("[ProductService] Added: " + p);
        return p;
    }

    public Product getProductById(int productId) {
        Product p = catalogue.get(productId);
        if (p == null) throw new IllegalArgumentException("Product not found: " + productId);
        return p;
    }

    public Product updatePrice(int productId, BigDecimal newPrice) {
        Product p = getProductById(productId);
        if (newPrice == null || newPrice.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Invalid price.");
        p.setPrice(newPrice);
        System.out.println("[ProductService] Price updated for productId=" + productId);
        return p;
    }

    public boolean removeProduct(int productId) {
        if (!catalogue.containsKey(productId))
            throw new IllegalArgumentException("Product not found: " + productId);
        catalogue.remove(productId);
        System.out.println("[ProductService] Removed productId=" + productId);
        return true;
    }

    // ── Search & Filter ────────────────────────────────────────────────────────

    public List<Product> getAllProducts() {
        return new ArrayList<>(catalogue.values());
    }

    public List<Product> searchByTitle(String keyword) {
        if (keyword == null || keyword.trim().isEmpty())
            return getAllProducts();
        String lower = keyword.toLowerCase();
        return catalogue.values().stream()
                .filter(p -> p.getTitle().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public List<Product> searchByAuthor(String author) {
        String lower = author.toLowerCase();
        return catalogue.values().stream()
                .filter(p -> p.getAuthor().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public List<Product> getByCategory(String category) {
        return catalogue.values().stream()
                .filter(p -> p.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    public List<Product> getAvailableProducts() {
        return catalogue.values().stream()
                .filter(Product::isAvailable)
                .collect(Collectors.toList());
    }

    public List<Product> getProductsByPriceRange(BigDecimal min, BigDecimal max) {
        return catalogue.values().stream()
                .filter(p -> p.getPrice().compareTo(min) >= 0
                          && p.getPrice().compareTo(max) <= 0)
                .collect(Collectors.toList());
    }
}
