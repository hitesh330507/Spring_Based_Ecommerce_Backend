package com.ecommerce.payment.dto;

import java.math.BigDecimal;

public class InitiatePaymentResponse {

    private String clientSecret;
    private BigDecimal amount;
    private String currency;

    public InitiatePaymentResponse() {}

    public InitiatePaymentResponse(String clientSecret, BigDecimal amount, String currency) {
        this.clientSecret = clientSecret;
        this.amount = amount;
        this.currency = currency;
    }

    // Getters and Setters

    public String getClientSecret() {
        return clientSecret;
    }

    public void setClientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}