package com.bookstore.service;

import com.bookstore.model.Order;
import com.bookstore.model.User;
import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * DeliveryService — manages shipment scheduling, tracking and delivery fees.
 *
 * ⚠ TECHNICAL DEBT – Case A (Duplicate):
 *   DELIVERY_FEE is hard-coded here AND in PaymentService.
 *   Any fee change requires updates in multiple places — violation of DRY.
 *
 * Fan-in  (Ca) : OrderService = 1
 * Fan-out (Ce) : UserService  = 1
 * Instability  : 1 / (1 + 1) = 0.50  →  Moderately Stable
 */
public class DeliveryService {

    private final UserService userService;

    // ── ⚠ TECHNICAL DEBT (Case A) ─────────────────────────────────────────────
    // Same constant duplicated from PaymentService — should be in shared config.
    private static final double DELIVERY_FEE      = 150.0;  // PKR – HARD-CODED DEBT
    private static final double EXPRESS_SURCHARGE  = 150.0;  // PKR – HARD-CODED DEBT
    private static final int STANDARD_DAYS         = 5;
    private static final int EXPRESS_DAYS          = 2;
    // ──────────────────────────────────────────────────────────────────────────

    // orderId → tracking info
    private Map<Integer, DeliveryRecord> deliveries = new HashMap<>();

    public DeliveryService(UserService userService) {
        this.userService = userService;
    }

    // ── Shipment Scheduling ────────────────────────────────────────────────────

    public DeliveryRecord scheduleStandardDelivery(int orderId, int userId) {
        User user = userService.getUserById(userId);
        // ⚠ DEBT: Delivery fee hard-coded; should fetch from config/service
        BigDecimal fee = BigDecimal.valueOf(DELIVERY_FEE);
        DeliveryRecord record = new DeliveryRecord(
                orderId, userId, user.getAddress(),
                "STANDARD", fee, STANDARD_DAYS);
        deliveries.put(orderId, record);
        System.out.println("[DeliveryService] Scheduled STANDARD for orderId=" + orderId
                + " | Fee: PKR " + DELIVERY_FEE);
        return record;
    }

    public DeliveryRecord scheduleExpressDelivery(int orderId, int userId) {
        User user = userService.getUserById(userId);
        // ⚠ DEBT: Express fee also hard-coded
        BigDecimal fee = BigDecimal.valueOf(DELIVERY_FEE + EXPRESS_SURCHARGE);
        DeliveryRecord record = new DeliveryRecord(
                orderId, userId, user.getAddress(),
                "EXPRESS", fee, EXPRESS_DAYS);
        deliveries.put(orderId, record);
        System.out.println("[DeliveryService] Scheduled EXPRESS for orderId=" + orderId
                + " | Fee: PKR " + (DELIVERY_FEE + EXPRESS_SURCHARGE));
        return record;
    }

    // ── Tracking ───────────────────────────────────────────────────────────────

    public DeliveryRecord getDeliveryRecord(int orderId) {
        DeliveryRecord r = deliveries.get(orderId);
        if (r == null) throw new IllegalArgumentException("No delivery record for orderId=" + orderId);
        return r;
    }

    public void updateStatus(int orderId, String newStatus) {
        DeliveryRecord r = getDeliveryRecord(orderId);
        r.setStatus(newStatus);
        if ("DELIVERED".equals(newStatus)) r.setDeliveredOn(new Date());
        System.out.println("[DeliveryService] orderId=" + orderId + " status → " + newStatus);
    }

    public String generateTrackingNumber(int orderId) {
        return "TRK" + String.format("%06d", orderId) + "BS";
    }

    public double getStandardDeliveryFee() {
        // ⚠ DEBT: Hard-coded return
        return DELIVERY_FEE;
    }

    // ── Inner Record ──────────────────────────────────────────────────────────

    public static class DeliveryRecord {
        private int orderId;
        private int userId;
        private String address;
        private String type;        // "STANDARD" or "EXPRESS"
        private BigDecimal fee;
        private int estimatedDays;
        private String status;
        private Date scheduledOn;
        private Date deliveredOn;

        public DeliveryRecord(int orderId, int userId, String address,
                              String type, BigDecimal fee, int days) {
            this.orderId       = orderId;
            this.userId        = userId;
            this.address       = address;
            this.type          = type;
            this.fee           = fee;
            this.estimatedDays = days;
            this.status        = "SCHEDULED";
            this.scheduledOn   = new Date();
        }

        public int getOrderId()         { return orderId; }
        public int getUserId()          { return userId; }
        public String getAddress()      { return address; }
        public String getType()         { return type; }
        public BigDecimal getFee()      { return fee; }
        public int getEstimatedDays()   { return estimatedDays; }
        public String getStatus()       { return status; }
        public void setStatus(String s) { this.status = s; }
        public Date getScheduledOn()    { return scheduledOn; }
        public Date getDeliveredOn()    { return deliveredOn; }
        public void setDeliveredOn(Date d) { this.deliveredOn = d; }
    }
}
