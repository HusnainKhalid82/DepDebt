package com.bookstore.model;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;

/**
 * Represents a customer order for one or more books.
 */
public class Order {

    public enum Status {
        PENDING, CONFIRMED, PAYMENT_DONE,
        SHIPPED, DELIVERED, CANCELLED, REFUNDED
    }

    private int orderId;
    private int userId;
    private List<OrderItem> items;
    private BigDecimal subTotal;
    private BigDecimal deliveryFee;
    private BigDecimal totalAmount;
    private Status status;
    private String shippingAddress;
    private Date orderDate;
    private Date deliveryDate;
    private String paymentMethod;   // "CARD", "COD", "WALLET"
    private String trackingNumber;
    private String notes;

    public Order() {
        this.items     = new ArrayList<>();
        this.status    = Status.PENDING;
        this.orderDate = new Date();
    }

    // ── Getters & Setters ──────────────────────────────────────────────────────

    public int getOrderId()                      { return orderId; }
    public void setOrderId(int id)               { this.orderId = id; }

    public int getUserId()                       { return userId; }
    public void setUserId(int uid)               { this.userId = uid; }

    public List<OrderItem> getItems()            { return items; }
    public void setItems(List<OrderItem> items)  { this.items = items; }
    public void addItem(OrderItem item)          { this.items.add(item); }

    public BigDecimal getSubTotal()              { return subTotal; }
    public void setSubTotal(BigDecimal s)        { this.subTotal = s; }

    public BigDecimal getDeliveryFee()           { return deliveryFee; }
    public void setDeliveryFee(BigDecimal fee)   { this.deliveryFee = fee; }

    public BigDecimal getTotalAmount()           { return totalAmount; }
    public void setTotalAmount(BigDecimal t)     { this.totalAmount = t; }

    public Status getStatus()                    { return status; }
    public void setStatus(Status s)              { this.status = s; }

    public String getShippingAddress()           { return shippingAddress; }
    public void setShippingAddress(String a)     { this.shippingAddress = a; }

    public Date getOrderDate()                   { return orderDate; }
    public void setOrderDate(Date d)             { this.orderDate = d; }

    public Date getDeliveryDate()                { return deliveryDate; }
    public void setDeliveryDate(Date d)          { this.deliveryDate = d; }

    public String getPaymentMethod()             { return paymentMethod; }
    public void setPaymentMethod(String m)       { this.paymentMethod = m; }

    public String getTrackingNumber()            { return trackingNumber; }
    public void setTrackingNumber(String tn)     { this.trackingNumber = tn; }

    public String getNotes()                     { return notes; }
    public void setNotes(String notes)           { this.notes = notes; }

    @Override
    public String toString() {
        return "Order{orderId=" + orderId + ", userId=" + userId +
               ", total=" + totalAmount + ", status=" + status + "}";
    }

    // ── Inner class ────────────────────────────────────────────────────────────

    public static class OrderItem {
        private int productId;
        private int quantity;
        private BigDecimal unitPrice;

        public OrderItem(int productId, int quantity, BigDecimal unitPrice) {
            this.productId = productId;
            this.quantity  = quantity;
            this.unitPrice = unitPrice;
        }

        public int getProductId()             { return productId; }
        public int getQuantity()              { return quantity; }
        public BigDecimal getUnitPrice()      { return unitPrice; }
        public BigDecimal getLineTotal() {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }
}
