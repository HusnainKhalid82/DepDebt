package com.bookstore.service;

import com.bookstore.model.Product;
import java.util.HashMap;
import java.util.Map;

/**
 * InventoryService — tracks stock levels and manages reservations.
 *
 * Fan-in  (Ca) : CartService, OrderService = 2
 * Fan-out (Ce) : ProductService = 1
 * Instability  : 1 / (2 + 1) = 0.33  →  Relatively Stable
 */
public class InventoryService {

    private final ProductService productService;

    // productId → reserved quantity
    private Map<Integer, Integer> reservations = new HashMap<>();

    public InventoryService(ProductService productService) {
        this.productService = productService;
    }

    // ── Stock Queries ──────────────────────────────────────────────────────────

    public int getAvailableStock(int productId) {
        Product p   = productService.getProductById(productId);
        int reserved = reservations.getOrDefault(productId, 0);
        return p.getStockQuantity() - reserved;
    }

    public boolean isInStock(int productId, int requiredQty) {
        return getAvailableStock(productId) >= requiredQty;
    }

    // ── Reservation (soft lock during checkout) ────────────────────────────────

    public boolean reserveStock(int productId, int qty) {
        if (!isInStock(productId, qty)) {
            System.out.println("[InventoryService] Insufficient stock for productId=" + productId);
            return false;
        }
        reservations.merge(productId, qty, Integer::sum);
        System.out.println("[InventoryService] Reserved " + qty +
                           " units of productId=" + productId);
        return true;
    }

    public void releaseReservation(int productId, int qty) {
        int current = reservations.getOrDefault(productId, 0);
        reservations.put(productId, Math.max(0, current - qty));
        System.out.println("[InventoryService] Released " + qty +
                           " units of productId=" + productId);
    }

    // ── Consumption (after confirmed order) ───────────────────────────────────

    public boolean deductStock(int productId, int qty) {
        Product p = productService.getProductById(productId);
        if (p.getStockQuantity() < qty) {
            System.out.println("[InventoryService] Cannot deduct — not enough stock.");
            return false;
        }
        p.setStockQuantity(p.getStockQuantity() - qty);
        if (p.getStockQuantity() == 0) p.setAvailable(false);
        releaseReservation(productId, qty);
        System.out.println("[InventoryService] Deducted " + qty +
                           " units from productId=" + productId +
                           ". Remaining: " + p.getStockQuantity());
        return true;
    }

    public void restoreStock(int productId, int qty) {
        Product p = productService.getProductById(productId);
        p.setStockQuantity(p.getStockQuantity() + qty);
        p.setAvailable(true);
        System.out.println("[InventoryService] Restored " + qty +
                           " units to productId=" + productId);
    }
}
