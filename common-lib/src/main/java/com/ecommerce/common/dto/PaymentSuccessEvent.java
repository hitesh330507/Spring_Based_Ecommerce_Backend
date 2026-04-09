package com.ecommerce.common.dto;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Event published when a payment is successfully completed.
 * Used for Kafka messaging between services.
 */
public class PaymentSuccessEvent {

    private UUID paymentId;
    private UUID orderId;
    private String userId;
    private BigDecimal amount;

    public PaymentSuccessEvent() {}

    public PaymentSuccessEvent(UUID paymentId, UUID orderId, String userId, BigDecimal amount) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.userId = userId;
        this.amount = amount;
    }

    // Getters and Setters

    public UUID getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(UUID paymentId) {
        this.paymentId = paymentId;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}