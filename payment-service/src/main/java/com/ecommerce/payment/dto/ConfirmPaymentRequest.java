package com.ecommerce.payment.dto;

import jakarta.validation.constraints.NotBlank;

public class ConfirmPaymentRequest {

    @NotBlank(message = "Payment intent ID is required")
    private String paymentIntentId;

    public String getPaymentIntentId() {
        return paymentIntentId;
    }

    public void setPaymentIntentId(String paymentIntentId) {
        this.paymentIntentId = paymentIntentId;
    }
}