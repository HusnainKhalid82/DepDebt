package com.bookstore.model;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Records a payment transaction for an order.
 */
public class Payment {

    public enum PaymentStatus { INITIATED, SUCCESS, FAILED, REFUNDED }

    private int paymentId;
    private int orderId;
    private int userId;
    private BigDecimal amount;
    private String method;          // "CARD", "COD", "WALLET"
    private PaymentStatus status;
    private String transactionRef;
    private Date paymentDate;
    private String gatewayResponse;

    public Payment() {
        this.status      = PaymentStatus.INITIATED;
        this.paymentDate = new Date();
    }

    public Payment(int paymentId, int orderId, int userId,
                   BigDecimal amount, String method) {
        this();
        this.paymentId = paymentId;
        this.orderId   = orderId;
        this.userId    = userId;
        this.amount    = amount;
        this.method    = method;
    }

    // ── Getters & Setters ──────────────────────────────────────────────────────

    public int getPaymentId()                      { return paymentId; }
    public void setPaymentId(int id)               { this.paymentId = id; }

    public int getOrderId()                        { return orderId; }
    public void setOrderId(int id)                 { this.orderId = id; }

    public int getUserId()                         { return userId; }
    public void setUserId(int uid)                 { this.userId = uid; }

    public BigDecimal getAmount()                  { return amount; }
    public void setAmount(BigDecimal a)            { this.amount = a; }

    public String getMethod()                      { return method; }
    public void setMethod(String m)                { this.method = m; }

    public PaymentStatus getStatus()               { return status; }
    public void setStatus(PaymentStatus s)         { this.status = s; }

    public String getTransactionRef()              { return transactionRef; }
    public void setTransactionRef(String ref)      { this.transactionRef = ref; }

    public Date getPaymentDate()                   { return paymentDate; }
    public void setPaymentDate(Date d)             { this.paymentDate = d; }

    public String getGatewayResponse()             { return gatewayResponse; }
    public void setGatewayResponse(String gr)      { this.gatewayResponse = gr; }

    @Override
    public String toString() {
        return "Payment{id=" + paymentId + ", orderId=" + orderId +
               ", amount=" + amount + ", status=" + status + "}";
    }
}
