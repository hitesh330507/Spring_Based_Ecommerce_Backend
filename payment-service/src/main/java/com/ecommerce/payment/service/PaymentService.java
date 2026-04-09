package com.ecommerce.payment.service;

import com.ecommerce.common.dto.PaymentSuccessEvent;
import com.ecommerce.payment.dto.ConfirmPaymentRequest;
import com.ecommerce.payment.dto.InitiatePaymentRequest;
import com.ecommerce.payment.dto.InitiatePaymentResponse;
import com.ecommerce.payment.entity.Payment;
import com.ecommerce.payment.entity.PaymentStatus;
import com.ecommerce.payment.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, PaymentSuccessEvent> kafkaTemplate;
    private final WebClient webClient;

    @Value("${order-service.url:http://localhost:8084}")
    private String orderServiceUrl;

    public PaymentService(PaymentRepository paymentRepository,
                         KafkaTemplate<String, PaymentSuccessEvent> kafkaTemplate,
                         WebClient.Builder webClientBuilder) {
        this.paymentRepository = paymentRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.webClient = webClientBuilder.build();
    }

    @Transactional
    public InitiatePaymentResponse initiatePayment(String userId, InitiatePaymentRequest request) {
        // Check if payment already exists for this order
        if (paymentRepository.findByOrderId(request.getOrderId()).isPresent()) {
            throw new RuntimeException("Payment already initiated for this order");
        }

        // Get order details from order-service
        OrderInfo orderInfo = getOrderInfo(request.getOrderId(), userId);

        // Create Stripe PaymentIntent (mocked)
        String paymentIntentId = createStripePaymentIntent(orderInfo.getTotalAmount());
        String clientSecret = "pi_" + paymentIntentId + "_secret_mock";

        // Create payment record
        Payment payment = new Payment(
                UUID.randomUUID(),
                request.getOrderId(),
                userId,
                orderInfo.getTotalAmount(),
                PaymentStatus.PENDING,
                paymentIntentId
        );

        paymentRepository.save(payment);

        return new InitiatePaymentResponse(clientSecret, orderInfo.getTotalAmount(), "usd");
    }

    @Transactional
    public Payment confirmPayment(String userId, ConfirmPaymentRequest request) {
        Payment payment = paymentRepository.findByStripePaymentIntentId(request.getPaymentIntentId())
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (!payment.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized to confirm this payment");
        }

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new RuntimeException("Payment is not in pending status");
        }

        // Confirm with Stripe (mocked)
        confirmStripePaymentIntent(request.getPaymentIntentId());

        payment.setStatus(PaymentStatus.COMPLETED);
        Payment savedPayment = paymentRepository.save(payment);

        // Publish PaymentSuccessEvent
        publishPaymentSuccessEvent(savedPayment);

        return savedPayment;
    }

    public Payment getPaymentByOrderId(UUID orderId, String userId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found for order"));

        if (!payment.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized to view this payment");
        }

        return payment;
    }

    public void handleStripeWebhook(String payload, String signature) {
        // Verify Stripe signature (mocked)
        if (!verifyStripeSignature(payload, signature)) {
            throw new RuntimeException("Invalid webhook signature");
        }

        // Parse webhook payload (simplified - in real implementation, parse JSON)
        // For now, assume it's a payment success webhook
        String paymentIntentId = extractPaymentIntentIdFromWebhook(payload);

        Payment payment = paymentRepository.findByStripePaymentIntentId(paymentIntentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (payment.getStatus() == PaymentStatus.PENDING) {
            payment.setStatus(PaymentStatus.COMPLETED);
            paymentRepository.save(payment);
            publishPaymentSuccessEvent(payment);
        }
    }

    private OrderInfo getOrderInfo(UUID orderId, String userId) {
        try {
            return webClient.get()
                    .uri(orderServiceUrl + "/api/orders/{orderId}", orderId)
                    .header("Authorization", "Bearer " + getCurrentToken()) // Need to pass JWT
                    .retrieve()
                    .bodyToMono(OrderInfo.class)
                    .block();
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch order info: " + e.getMessage());
        }
    }

    private String createStripePaymentIntent(BigDecimal amount) {
        // Mock Stripe API call
        return "pi_mock_" + UUID.randomUUID().toString().replace("-", "").substring(0, 24);
    }

    private void confirmStripePaymentIntent(String paymentIntentId) {
        // Mock Stripe confirmation
        // In real implementation, call Stripe API to confirm payment
    }

    private boolean verifyStripeSignature(String payload, String signature) {
        // Mock signature verification
        return signature != null && signature.startsWith("whsec_");
    }

    private String extractPaymentIntentIdFromWebhook(String payload) {
        // Mock extraction - in real implementation, parse JSON payload
        return "pi_mock_" + UUID.randomUUID().toString().replace("-", "").substring(0, 24);
    }

    private void publishPaymentSuccessEvent(Payment payment) {
        PaymentSuccessEvent event = new PaymentSuccessEvent(
                payment.getId(),
                payment.getOrderId(),
                payment.getUserId(),
                payment.getAmount()
        );

        kafkaTemplate.send("payment-success", payment.getOrderId().toString(), event);
    }

    private String getCurrentToken() {
        // This is a simplification - in real implementation, get token from SecurityContext
        return "mock-jwt-token";
    }

    private static class OrderInfo {
        private BigDecimal totalAmount;

        public BigDecimal getTotalAmount() {
            return totalAmount;
        }

        public void setTotalAmount(BigDecimal totalAmount) {
            this.totalAmount = totalAmount;
        }
    }
}