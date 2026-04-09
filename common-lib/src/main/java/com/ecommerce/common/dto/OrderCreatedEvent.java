package com.ecommerce.common.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Event published when an order is created.
 * Used for Kafka messaging between services.
 */
public class OrderCreatedEvent {

    private UUID orderId;
    private String userId;
    private List<OrderItemEvent> items;
    private BigDecimal totalAmount;

    public OrderCreatedEvent() {}

    public OrderCreatedEvent(UUID orderId, String userId, List<OrderItemEvent> items, BigDecimal totalAmount) {
        this.orderId = orderId;
        this.userId = userId;
        this.items = items;
        this.totalAmount = totalAmount;
    }

    // Getters and Setters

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

    public List<OrderItemEvent> getItems() {
        return items;
    }

    public void setItems(List<OrderItemEvent> items) {
        this.items = items;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    /**
     * Inner class for order items in the event.
     */
    public static class OrderItemEvent {
        private UUID productId;
        private String productName;
        private BigDecimal price;
        private int quantity;

        public OrderItemEvent() {}

        public OrderItemEvent(UUID productId, String productName, BigDecimal price, int quantity) {
            this.productId = productId;
            this.productName = productName;
            this.price = price;
            this.quantity = quantity;
        }

        // Getters and Setters

        public UUID getProductId() {
            return productId;
        }

        public void setProductId(UUID productId) {
            this.productId = productId;
        }

        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public BigDecimal getPrice() {
            return price;
        }

        public void setPrice(BigDecimal price) {
            this.price = price;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }
    }
}