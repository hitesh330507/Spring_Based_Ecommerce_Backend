package com.ecommerce.payment.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.payment.dto.ConfirmPaymentRequest;
import com.ecommerce.payment.dto.InitiatePaymentRequest;
import com.ecommerce.payment.dto.InitiatePaymentResponse;
import com.ecommerce.payment.entity.Payment;
import com.ecommerce.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/initiate")
    public ResponseEntity<ApiResponse<InitiatePaymentResponse>> initiatePayment(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody InitiatePaymentRequest request) {

        InitiatePaymentResponse response = paymentService.initiatePayment(user.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Payment initiated", response));
    }

    @PostMapping("/confirm")
    public ResponseEntity<ApiResponse<Payment>> confirmPayment(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody ConfirmPaymentRequest request) {

        Payment payment = paymentService.confirmPayment(user.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Payment confirmed", payment));
    }

    @PostMapping("/webhook")
    public ResponseEntity<ApiResponse<Void>> handleWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String signature) {

        paymentService.handleStripeWebhook(payload, signature);
        return ResponseEntity.ok(ApiResponse.success("Webhook processed", null));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<Payment>> getPayment(
            @PathVariable UUID orderId,
            @AuthenticationPrincipal UserDetails user) {

        Payment payment = paymentService.getPaymentByOrderId(orderId, user.getUsername());
        return ResponseEntity.ok(ApiResponse.success(payment));
    }
}