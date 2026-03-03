package com.bookstore.service;

import com.bookstore.model.Payment;
import com.bookstore.model.User;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;

/**
 * PaymentService — handles payment processing, refunds, and gateway calls.
 *
 * ⚠ TECHNICAL DEBT – Case A:
 *   The delivery fee (PKR 150) is hard-coded in this service.
 *   The same constant is duplicated in DeliveryService.
 *   Should be centralised in a shared PricingConfig or FeeService.
 *
 * Fan-in  (Ca) : OrderService = 1
 * Fan-out (Ce) : UserService  = 1
 * Instability  : 1 / (1 + 1) = 0.50  →  Moderately Stable
 */
public class PaymentService {

    private final UserService userService;

    // ── ⚠ TECHNICAL DEBT (Case A) ─────────────────────────────────────────────
    // Hard-coded delivery fee duplicated across PaymentService & DeliveryService.
    // Change request: fees vary by region, yet changing requires editing 2+ files.
    private static final double DELIVERY_FEE = 150.0;   // PKR – HARD-CODED DEBT
    private static final double EXPRESS_FEE  = 300.0;   // PKR – HARD-CODED DEBT
    // ──────────────────────────────────────────────────────────────────────────

    private Map<Integer, Payment> paymentStore = new HashMap<>();
    private int nextId = 1;

    public PaymentService(UserService userService) {
        this.userService = userService;
    }

    // ── Payment Processing ─────────────────────────────────────────────────────

    public Payment processPayment(int orderId, int userId,
                                  BigDecimal orderAmount, String method) {
        User user = userService.getUserById(userId);
        if (!user.isActive())
            throw new IllegalStateException("Inactive user cannot make payment.");

        // ⚠ DEBT: delivery fee added from hard-coded constant
        BigDecimal fee   = BigDecimal.valueOf(DELIVERY_FEE);
        BigDecimal total = orderAmount.add(fee);

        Payment payment = new Payment(nextId++, orderId, userId, total, method);
        payment.setTransactionRef(UUID.randomUUID().toString().substring(0, 12).toUpperCase());

        boolean success = callPaymentGateway(payment);
        if (success) {
            payment.setStatus(Payment.PaymentStatus.SUCCESS);
            System.out.println("[PaymentService] Payment SUCCESS: " + payment);
        } else {
            payment.setStatus(Payment.PaymentStatus.FAILED);
            System.out.println("[PaymentService] Payment FAILED: " + payment);
        }
        paymentStore.put(payment.getPaymentId(), payment);
        return payment;
    }

    public Payment processExpressPayment(int orderId, int userId,
                                         BigDecimal orderAmount, String method) {
        User user = userService.getUserById(userId);
        if (!user.isActive())
            throw new IllegalStateException("Inactive user cannot make payment.");

        // ⚠ DEBT: express fee also hard-coded
        BigDecimal fee   = BigDecimal.valueOf(EXPRESS_FEE);
        BigDecimal total = orderAmount.add(fee);

        Payment payment = new Payment(nextId++, orderId, userId, total, method);
        payment.setTransactionRef(UUID.randomUUID().toString().substring(0, 12).toUpperCase());
        boolean success = callPaymentGateway(payment);
        payment.setStatus(success ? Payment.PaymentStatus.SUCCESS
                                  : Payment.PaymentStatus.FAILED);
        paymentStore.put(payment.getPaymentId(), payment);
        return payment;
    }

    // ── Refunds ────────────────────────────────────────────────────────────────

    public boolean refundPayment(int paymentId) {
        Payment p = getPaymentById(paymentId);
        if (p.getStatus() != Payment.PaymentStatus.SUCCESS)
            throw new IllegalStateException("Only successful payments can be refunded.");
        p.setStatus(Payment.PaymentStatus.REFUNDED);
        System.out.println("[PaymentService] Refunded paymentId=" + paymentId);
        return true;
    }

    // ── Queries ────────────────────────────────────────────────────────────────

    public Payment getPaymentById(int paymentId) {
        Payment p = paymentStore.get(paymentId);
        if (p == null) throw new IllegalArgumentException("Payment not found: " + paymentId);
        return p;
    }

    public List<Payment> getAllPayments() {
        return new ArrayList<>(paymentStore.values());
    }

    public double getEffectiveDeliveryFee() {
        // ⚠ DEBT: returning hard-coded value instead of looking up config
        return DELIVERY_FEE;
    }

    // ── Private ────────────────────────────────────────────────────────────────

    private boolean callPaymentGateway(Payment payment) {
        // Simulated gateway call — always succeeds in demo
        System.out.println("[PaymentService-Gateway] Processing ref=" +
                           payment.getTransactionRef());
        return true;
    }
}
