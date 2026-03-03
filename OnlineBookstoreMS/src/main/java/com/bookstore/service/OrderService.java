package com.bookstore.service;

import com.bookstore.model.Order;
import com.bookstore.model.Order.OrderItem;
import com.bookstore.model.Payment;
import com.bookstore.model.User;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * OrderService — core order lifecycle management.
 *
 * ⚠ TECHNICAL DEBT – Case B:
 *   Cyclomatic Complexity = 35 in placeOrder() and related methods.
 *   Monolithic decision tree; should be decomposed into strategy/factory patterns.
 *
 * Fan-in  (Ca) : 0  (top-level orchestrator; not called by other services)
 * Fan-out (Ce) : PaymentService, DeliveryService, InventoryService,
 *                NotificationService, UserService, ReportService = 6
 * Instability  : 6 / (0 + 6) = 1.00  →  Maximally Unstable (GOD SERVICE)
 */
public class OrderService {

    // ── Dependencies (Fan-out = 6) ─────────────────────────────────────────────
    private final PaymentService      paymentService;
    private final DeliveryService     deliveryService;
    private final InventoryService    inventoryService;
    private final NotificationService notificationService;
    private final UserService         userService;
    private final ReportService       reportService;

    private Map<Integer, Order> orderStore = new HashMap<>();
    private List<Order>         allOrders  = new ArrayList<>();
    private int nextOrderId = 1;

    // Constants
    private static final double FREE_SHIPPING_THRESHOLD  = 2000.0;
    private static final int    MAX_ITEMS_PER_ORDER      = 10;
    private static final double VIP_DISCOUNT_RATE        = 0.10;
    private static final double STUDENT_DISCOUNT_RATE    = 0.05;
    private static final double BULK_DISCOUNT_THRESHOLD  = 5;
    private static final double BULK_DISCOUNT_RATE       = 0.08;

    public OrderService(PaymentService paymentService,
                        DeliveryService deliveryService,
                        InventoryService inventoryService,
                        NotificationService notificationService,
                        UserService userService,
                        ReportService reportService) {
        this.paymentService      = paymentService;
        this.deliveryService     = deliveryService;
        this.inventoryService    = inventoryService;
        this.notificationService = notificationService;
        this.userService         = userService;
        this.reportService       = reportService;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // placeOrder — ⚠ HIGH CYCLOMATIC COMPLEXITY (CC ≈ 35)
    // This method contains deeply nested decision branches that should be
    // refactored into smaller focused methods / strategy objects.
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Primary order placement method.
     * ⚠ CC = 35: 34 independent decision paths identified by SonarQube.
     */
    public Order placeOrder(int userId,
                            List<OrderItem> items,
                            String paymentMethod,
                            String deliveryType,
                            String promoCode) {

        // ── Branch 1: Null / empty validation ─────────────────────────────────
        if (userId <= 0) {                                                    // D1
            throw new IllegalArgumentException("Invalid userId: " + userId);
        }
        if (items == null || items.isEmpty()) {                               // D2 + D3
            throw new IllegalArgumentException("Order must contain at least one item.");
        }
        if (items.size() > MAX_ITEMS_PER_ORDER) {                            // D4
            throw new IllegalArgumentException("Cannot order more than "
                    + MAX_ITEMS_PER_ORDER + " distinct items.");
        }
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {        // D5 + D6
            throw new IllegalArgumentException("Payment method is required.");
        }
        if (deliveryType == null || deliveryType.trim().isEmpty()) {          // D7 + D8
            deliveryType = "STANDARD";
        }

        // ── Branch 2: User validation ─────────────────────────────────────────
        User user = userService.getUserById(userId);
        if (!user.isActive()) {                                               // D9
            throw new IllegalStateException("User account is deactivated.");
        }
        if (user.getAddress() == null || user.getAddress().trim().isEmpty()) { // D10 + D11
            throw new IllegalStateException("User must have a delivery address.");
        }

        // ── Branch 3: Payment method validation ───────────────────────────────
        boolean isCOD  = "COD".equalsIgnoreCase(paymentMethod);
        boolean isCard = "CARD".equalsIgnoreCase(paymentMethod);
        boolean isWallet = "WALLET".equalsIgnoreCase(paymentMethod);

        if (!isCOD && !isCard && !isWallet) {                                 // D12
            throw new IllegalArgumentException("Unsupported payment method: "
                    + paymentMethod);
        }

        // ── Branch 4: Inventory validation per item ───────────────────────────
        for (OrderItem item : items) {                                        // D13 (loop)
            if (item.getQuantity() <= 0) {                                    // D14
                throw new IllegalArgumentException("Item quantity must be positive.");
            }
            if (!inventoryService.isInStock(item.getProductId(), item.getQuantity())) { // D15
                throw new IllegalStateException(
                        "Insufficient stock for productId=" + item.getProductId());
            }
        }

        // ── Branch 5: Sub-total calculation ───────────────────────────────────
        BigDecimal subTotal = BigDecimal.ZERO;
        for (OrderItem item : items) {                                        // D16 (loop)
            subTotal = subTotal.add(item.getLineTotal());
        }

        // ── Branch 6: Bulk discount ────────────────────────────────────────────
        BigDecimal discount = BigDecimal.ZERO;
        if (items.size() > BULK_DISCOUNT_THRESHOLD) {                        // D17
            discount = subTotal.multiply(BigDecimal.valueOf(BULK_DISCOUNT_RATE));
            System.out.println("[OrderService] Bulk discount applied: " + discount);
        }

        // ── Branch 7: VIP / Student discount ──────────────────────────────────
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {                      // D18
            // Admin users get VIP discount
            discount = discount.add(
                    subTotal.multiply(BigDecimal.valueOf(VIP_DISCOUNT_RATE)));
        } else if ("STUDENT".equalsIgnoreCase(user.getRole())) {             // D19
            discount = discount.add(
                    subTotal.multiply(BigDecimal.valueOf(STUDENT_DISCOUNT_RATE)));
        }

        // ── Branch 8: Promo code ───────────────────────────────────────────────
        if (promoCode != null && !promoCode.trim().isEmpty()) {              // D20 + D21
            if ("SAVE10".equalsIgnoreCase(promoCode)) {                      // D22
                discount = discount.add(
                        subTotal.multiply(BigDecimal.valueOf(0.10)));
                System.out.println("[OrderService] Promo SAVE10 applied.");
            } else if ("SAVE20".equalsIgnoreCase(promoCode)) {               // D23
                discount = discount.add(
                        subTotal.multiply(BigDecimal.valueOf(0.20)));
                System.out.println("[OrderService] Promo SAVE20 applied.");
            } else if ("FREESHIP".equalsIgnoreCase(promoCode)) {             // D24
                System.out.println("[OrderService] Free shipping promo applied.");
            } else {
                System.out.println("[OrderService] Unknown promo code: " + promoCode);
            }
        }

        BigDecimal discountedSubTotal = subTotal.subtract(discount);

        // ── Branch 9: Delivery fee determination ──────────────────────────────
        BigDecimal deliveryFee;
        if ("FREESHIP".equalsIgnoreCase(promoCode)) {                        // D25
            deliveryFee = BigDecimal.ZERO;
        } else if (discountedSubTotal.doubleValue() >= FREE_SHIPPING_THRESHOLD) { // D26
            deliveryFee = BigDecimal.ZERO;
            System.out.println("[OrderService] Free shipping — order over PKR "
                    + FREE_SHIPPING_THRESHOLD);
        } else if ("EXPRESS".equalsIgnoreCase(deliveryType)) {               // D27
            deliveryFee = BigDecimal.valueOf(
                    deliveryService.getStandardDeliveryFee() + 150.0);
        } else {
            deliveryFee = BigDecimal.valueOf(
                    deliveryService.getStandardDeliveryFee());
        }

        // ── Branch 10: COD surcharge ───────────────────────────────────────────
        if (isCOD) {                                                          // D28
            BigDecimal codSurcharge = BigDecimal.valueOf(50.0);
            deliveryFee = deliveryFee.add(codSurcharge);
            System.out.println("[OrderService] COD surcharge added: " + codSurcharge);
        }

        BigDecimal totalAmount = discountedSubTotal.add(deliveryFee);

        // ── Branch 11: COD limit check ─────────────────────────────────────────
        if (isCOD && totalAmount.doubleValue() > 5000.0) {                   // D29
            throw new IllegalStateException(
                    "COD not allowed for orders above PKR 5000. Use CARD or WALLET.");
        }

        // ── Branch 12: Reserve inventory ──────────────────────────────────────
        List<OrderItem> reserved = new ArrayList<>();
        for (OrderItem item : items) {                                        // D30 (loop)
            boolean ok = inventoryService.reserveStock(
                    item.getProductId(), item.getQuantity());
            if (!ok) {                                                        // D31
                // Rollback already reserved items
                for (OrderItem r : reserved) {                               // D32 (loop)
                    inventoryService.releaseReservation(
                            r.getProductId(), r.getQuantity());
                }
                throw new IllegalStateException(
                        "Reservation failed for productId=" + item.getProductId());
            }
            reserved.add(item);
        }

        // ── Build Order ────────────────────────────────────────────────────────
        Order order = new Order();
        order.setOrderId(nextOrderId++);
        order.setUserId(userId);
        order.setItems(items);
        order.setSubTotal(subTotal);
        order.setDeliveryFee(deliveryFee);
        order.setTotalAmount(totalAmount);
        order.setPaymentMethod(paymentMethod);
        order.setShippingAddress(user.getAddress());
        order.setStatus(Order.Status.CONFIRMED);
        order.setTrackingNumber(deliveryService.generateTrackingNumber(order.getOrderId()));

        // ── Branch 13: Payment processing ─────────────────────────────────────
        if (!isCOD) {                                                         // D33
            Payment payment = paymentService.processPayment(
                    order.getOrderId(), userId, discountedSubTotal, paymentMethod);
            if (payment.getStatus() != Payment.PaymentStatus.SUCCESS) {       // D34
                // Rollback inventory
                for (OrderItem item : items) {
                    inventoryService.releaseReservation(
                            item.getProductId(), item.getQuantity());
                }
                order.setStatus(Order.Status.CANCELLED);
                throw new IllegalStateException("Payment failed for order #"
                        + order.getOrderId());
            }
            order.setStatus(Order.Status.PAYMENT_DONE);
        }

        // ── Branch 14: Delivery scheduling ────────────────────────────────────
        if ("EXPRESS".equalsIgnoreCase(deliveryType)) {                       // D35
            deliveryService.scheduleExpressDelivery(order.getOrderId(), userId);
        } else {
            deliveryService.scheduleStandardDelivery(order.getOrderId(), userId);
        }

        // ── Deduct inventory & notify ──────────────────────────────────────────
        for (OrderItem item : items) {
            inventoryService.deductStock(item.getProductId(), item.getQuantity());
        }

        notificationService.sendOrderConfirmation(
                userId, order.getOrderId(), totalAmount.doubleValue());

        // ── Persist & return ───────────────────────────────────────────────────
        orderStore.put(order.getOrderId(), order);
        allOrders.add(order);
        System.out.println("[OrderService] Order placed successfully: " + order);
        return order;
    }

    // ── Order Lifecycle ────────────────────────────────────────────────────────

    public Order cancelOrder(int orderId, String reason) {
        Order order = getOrderById(orderId);
        if (order.getStatus() == Order.Status.DELIVERED) {
            throw new IllegalStateException("Cannot cancel a delivered order.");
        }
        if (order.getStatus() == Order.Status.CANCELLED) {
            throw new IllegalStateException("Order already cancelled.");
        }
        order.setStatus(Order.Status.CANCELLED);
        // Restore inventory
        for (OrderItem item : order.getItems()) {
            inventoryService.restoreStock(item.getProductId(), item.getQuantity());
        }
        notificationService.sendCancellationNotice(
                order.getUserId(), orderId, reason);
        System.out.println("[OrderService] Cancelled orderId=" + orderId);
        return order;
    }

    public Order markShipped(int orderId) {
        Order order = getOrderById(orderId);
        order.setStatus(Order.Status.SHIPPED);
        deliveryService.updateStatus(orderId, "SHIPPED");
        notificationService.sendShipmentAlert(
                order.getUserId(), orderId, order.getTrackingNumber());
        return order;
    }

    public Order markDelivered(int orderId) {
        Order order = getOrderById(orderId);
        order.setStatus(Order.Status.DELIVERED);
        order.setDeliveryDate(new Date());
        deliveryService.updateStatus(orderId, "DELIVERED");
        return order;
    }

    // ── Queries ────────────────────────────────────────────────────────────────

    public Order getOrderById(int orderId) {
        Order o = orderStore.get(orderId);
        if (o == null) throw new IllegalArgumentException("Order not found: " + orderId);
        return o;
    }

    public List<Order> getAllOrders() { return new ArrayList<>(allOrders); }

    public List<Order> getOrdersByUser(int userId) {
        List<Order> result = new ArrayList<>();
        for (Order o : allOrders) {
            if (o.getUserId() == userId) result.add(o);
        }
        return result;
    }

    public Map<String, Object> getDailySummary() {
        return reportService.generateSalesSummary(allOrders);
    }
}
