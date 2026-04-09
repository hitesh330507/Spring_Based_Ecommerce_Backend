package com.ecommerce.notification.listener;

import com.ecommerce.common.dto.OrderCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventListener {

    private static final Logger logger = LoggerFactory.getLogger(OrderEventListener.class);

    @KafkaListener(topics = "order-created", groupId = "notification-service")
    public void handleOrderCreated(OrderCreatedEvent event) {
        logger.info("Received OrderCreatedEvent: Order ID={}, User ID={}, Total Amount={}",
                   event.getOrderId(), event.getUserId(), event.getTotalAmount());

        // Simulate sending email notification
        sendEmailNotification(event);

        logger.info("Email notification sent for order: {}", event.getOrderId());
    }

    private void sendEmailNotification(OrderCreatedEvent event) {
        // In a real implementation, this would integrate with an email service
        // For now, just log the email content
        String emailContent = String.format(
            "Dear Customer,\n\n" +
            "Your order has been successfully created!\n\n" +
            "Order ID: %s\n" +
            "Total Amount: $%s\n\n" +
            "Items:\n%s\n\n" +
            "Thank you for shopping with us!\n\n" +
            "Best regards,\n" +
            "Ecommerce Team",
            event.getOrderId(),
            event.getTotalAmount(),
            event.getItems().stream()
                .map(item -> String.format("- %s (x%d) - $%s",
                    item.getProductName(), item.getQuantity(), item.getPrice()))
                .reduce("", (a, b) -> a + b + "\n")
        );

        logger.info("Sending email to user {}: {}", event.getUserId(), emailContent);
    }
}