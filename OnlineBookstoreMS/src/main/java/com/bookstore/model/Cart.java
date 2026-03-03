package com.bookstore.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Represents a user's active shopping cart.
 */
public class Cart {

    private int cartId;
    private int userId;
    private List<CartItem> items;
    private Date lastUpdated;

    public Cart() {
        this.items       = new ArrayList<>();
        this.lastUpdated = new Date();
    }

    public Cart(int cartId, int userId) {
        this();
        this.cartId = cartId;
        this.userId = userId;
    }

    public int getCartId()               { return cartId; }
    public void setCartId(int id)        { this.cartId = id; }

    public int getUserId()               { return userId; }
    public void setUserId(int uid)       { this.userId = uid; }

    public List<CartItem> getItems()     { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }

    public Date getLastUpdated()         { return lastUpdated; }
    public void setLastUpdated(Date d)   { this.lastUpdated = d; }

    public void addItem(CartItem item) {
        this.items.add(item);
        this.lastUpdated = new Date();
    }

    public BigDecimal getCartTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : items) {
            total = total.add(item.getLineTotal());
        }
        return total;
    }

    // ── Inner class ────────────────────────────────────────────────────────────

    public static class CartItem {
        private int productId;
        private String title;
        private int quantity;
        private BigDecimal unitPrice;

        public CartItem(int productId, String title, int quantity, BigDecimal price) {
            this.productId = productId;
            this.title     = title;
            this.quantity  = quantity;
            this.unitPrice = price;
        }

        public int getProductId()           { return productId; }
        public String getTitle()            { return title; }
        public int getQuantity()            { return quantity; }
        public BigDecimal getUnitPrice()    { return unitPrice; }
        public BigDecimal getLineTotal()    {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }
}
