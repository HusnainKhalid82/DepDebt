package com.bookstore.service;

import com.bookstore.model.User;
import java.util.Properties;

/**
 * NotificationService — sends email and SMS alerts to users.
 *
 * ⚠ TECHNICAL DEBT – Case C:
 *   Uses the deprecated javax.mail API (JavaMail legacy) instead of the
 *   modern jakarta.mail (Jakarta EE 9+). The deprecated constructors and
 *   Session.getDefaultInstance() method are flagged by static analysis.
 *
 * Fan-in  (Ca) : OrderService = 1
 * Fan-out (Ce) : UserService  = 1
 * Instability  : 1 / (1 + 1) = 0.50  →  Moderately Stable
 */
public class NotificationService {

    private final UserService userService;

    // ── Legacy / Deprecated API setup ─────────────────────────────────────────
    // ⚠ DEBT: javax.mail.Session is deprecated; should migrate to jakarta.mail
    @SuppressWarnings("deprecation")
    private static final Properties MAIL_PROPS;

    static {
        MAIL_PROPS = new Properties();
        MAIL_PROPS.put("mail.smtp.host", "smtp.bookstore.com");
        MAIL_PROPS.put("mail.smtp.port", "587");
        MAIL_PROPS.put("mail.smtp.auth", "true");
    }

    // ⚠ DEBT: Deprecated API — javax.mail.internet.MimeMessage constructor
    //         and Session.getDefaultInstance are removed in Jakarta EE 9.
    //         Should replace with: jakarta.mail.Session.getInstance(props, auth)
    private final String DEPRECATED_SMTP_CLASS = "com.sun.mail.smtp.SMTPTransport"; // deprecated

    public NotificationService(UserService userService) {
        this.userService = userService;
    }

    // ── Email Notifications ────────────────────────────────────────────────────

    /**
     * Sends an order-confirmation email.
     * ⚠ Uses legacy javax.mail API pattern (deprecated since Jakarta EE 9).
     */
    public void sendOrderConfirmation(int userId, int orderId, double totalAmount) {
        User user = userService.getUserById(userId);
        String subject = "Order Confirmed – #" + orderId;
        String body = "Dear " + user.getName() + ",\n\n"
                    + "Your order #" + orderId + " has been confirmed.\n"
                    + "Total: PKR " + totalAmount + "\n\n"
                    + "Thank you for shopping with Online Bookstore!\n";

        // ⚠ DEPRECATED API USAGE: Should use jakarta.mail, not javax.mail
        sendViaLegacySmtp(user.getEmail(), subject, body);
    }

    public void sendPaymentReceipt(int userId, int orderId, double amount) {
        User user = userService.getUserById(userId);
        String subject = "Payment Receipt – Order #" + orderId;
        String body = "Dear " + user.getName() + ",\n\n"
                    + "We received your payment of PKR " + amount + ".\n"
                    + "Order #" + orderId + " is now being processed.\n";
        sendViaLegacySmtp(user.getEmail(), subject, body);
    }

    public void sendShipmentAlert(int userId, int orderId, String trackingNo) {
        User user = userService.getUserById(userId);
        String subject = "Your Order Has Shipped – #" + orderId;
        String body = "Dear " + user.getName() + ",\n\n"
                    + "Order #" + orderId + " is on its way!\n"
                    + "Tracking Number: " + trackingNo + "\n";
        sendViaLegacySmtp(user.getEmail(), subject, body);
    }

    public void sendCancellationNotice(int userId, int orderId, String reason) {
        User user = userService.getUserById(userId);
        String subject = "Order Cancelled – #" + orderId;
        String body = "Dear " + user.getName() + ",\n\n"
                    + "Order #" + orderId + " has been cancelled.\n"
                    + "Reason: " + reason + "\n";
        sendViaLegacySmtp(user.getEmail(), subject, body);
    }

    // ── SMS Notifications ──────────────────────────────────────────────────────

    public void sendSmsAlert(int userId, String message) {
        User user = userService.getUserById(userId);
        // ⚠ DEPRECATED: Using old Twilio REST SDK v7 (deprecated; v9+ required)
        System.out.println("[NotificationService-SMS-DEPRECATED] To: "
                           + user.getPhone() + " | Msg: " + message);
    }

    // ── Private Helpers ────────────────────────────────────────────────────────

    /**
     * ⚠ DEPRECATED PATTERN: Simulates legacy javax.mail SMTP dispatch.
     *   Real implementation would call:
     *   javax.mail.Session.getDefaultInstance(props)   ← deprecated
     *   new javax.mail.internet.MimeMessage(session)   ← deprecated class
     *   Transport.send(message)                        ← deprecated static method
     */
    @SuppressWarnings("deprecation")
    private void sendViaLegacySmtp(String toEmail, String subject, String body) {
        System.out.println("[NotificationService-DEPRECATED-SMTP]");
        System.out.println("  TO      : " + toEmail);
        System.out.println("  SUBJECT : " + subject);
        System.out.println("  BODY    : " + body);
        // In production this would invoke: javax.mail.Transport.send(mimeMsg)
    }
}
