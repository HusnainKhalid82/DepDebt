package com.bookstore.service;

import com.bookstore.model.Cart;
import com.bookstore.model.Product;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * CartService — manages user shopping carts (add, remove, update, clear).
 *
 * Fan-in  (Ca) : 0  (entry-point service; not called by other services)
 * Fan-out (Ce) : ProductService, InventoryService = 2
 * Instability  : 2 / (0 + 2) = 1.00  →  Maximally Unstable
 */
public class CartService {

    private final ProductService   productService;
    private final InventoryService inventoryService;

    // userId → Cart
    private Map<Integer, Cart> cartStore = new HashMap<>();
    private int nextCartId = 1;

    public CartService(ProductService productService,
                       InventoryService inventoryService) {
        this.productService   = productService;
        this.inventoryService = inventoryService;
    }

    // ── Cart Lifecycle ─────────────────────────────────────────────────────────

    public Cart getOrCreateCart(int userId) {
        return cartStore.computeIfAbsent(userId,
               uid -> new Cart(nextCartId++, uid));
    }

    public void clearCart(int userId) {
        cartStore.remove(userId);
        System.out.println("[CartService] Cart cleared for userId=" + userId);
    }

    // ── Item Management ────────────────────────────────────────────────────────

    public Cart addItem(int userId, int productId, int qty) {
        if (qty <= 0) throw new IllegalArgumentException("Quantity must be positive.");

        Product p = productService.getProductById(productId);
        if (!p.isAvailable())
            throw new IllegalStateException("Product is not available: " + productId);

        if (!inventoryService.isInStock(productId, qty))
            throw new IllegalStateException("Insufficient stock for product: " + productId);

        Cart cart = getOrCreateCart(userId);

        // Merge if item already in cart
        for (Cart.CartItem item : cart.getItems()) {
            if (item.getProductId() == productId) {
                int newQty = item.getQuantity() + qty;
                if (!inventoryService.isInStock(productId, newQty))
                    throw new IllegalStateException("Cannot add " + qty +
                            " more; insufficient stock.");
                Cart.CartItem updated = new Cart.CartItem(
                        productId, p.getTitle(), newQty, p.getPrice());
                cart.getItems().remove(item);
                cart.addItem(updated);
                System.out.println("[CartService] Updated qty for productId=" +
                        productId + " → " + newQty);
                return cart;
            }
        }

        cart.addItem(new Cart.CartItem(productId, p.getTitle(), qty, p.getPrice()));
        System.out.println("[CartService] Added productId=" + productId +
                " (qty=" + qty + ") to cart of userId=" + userId);
        return cart;
    }

    public Cart removeItem(int userId, int productId) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().removeIf(i -> i.getProductId() == productId);
        System.out.println("[CartService] Removed productId=" + productId +
                " from cart of userId=" + userId);
        return cart;
    }

    // ── Summary ────────────────────────────────────────────────────────────────

    public BigDecimal getCartTotal(int userId) {
        return getOrCreateCart(userId).getCartTotal();
    }

    public int getItemCount(int userId) {
        return getOrCreateCart(userId).getItems().size();
    }

    public Cart getCart(int userId) {
        return getOrCreateCart(userId);
    }
}
