package com.ecommerce.order.service;

import com.ecommerce.common.dto.OrderCreatedEvent;
import com.ecommerce.common.dto.PaymentSuccessEvent;
import com.ecommerce.order.client.ProductServiceClient;
import com.ecommerce.order.dto.CreateOrderRequest;
import com.ecommerce.order.entity.Order;
import com.ecommerce.order.entity.OrderItem;
import com.ecommerce.order.entity.OrderStatus;
import com.ecommerce.order.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.annotation.KafkaListener;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;
    private final ProductServiceClient productServiceClient;

    @Value("${product-service.url:http://localhost:8082}")
    private String productServiceUrl;

    public OrderService(OrderRepository orderRepository,
                       KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate,
                       ProductServiceClient productServiceClient) {
        this.orderRepository = orderRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.productServiceClient = productServiceClient;
    }

    @Transactional
    public Order createOrder(String userId, CreateOrderRequest request) {
        // Validate stock for each item
        for (CreateOrderRequest.OrderItemRequest item : request.getItems()) {
            validateStock(item.getProductId(), item.getQuantity());
        }

        // Fetch product details and calculate totals
        List<OrderItem> orderItems = request.getItems().stream()
                .map(item -> {
                    ProductServiceClient.ProductInfo productInfo = getProductInfo(item.getProductId());
                    return new OrderItem(null, item.getProductId(), productInfo.getName(),
                                       productInfo.getPrice(), item.getQuantity());
                })
                .collect(Collectors.toList());

        BigDecimal totalAmount = orderItems.stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Create order
        Order order = new Order(UUID.randomUUID(), userId, orderItems, OrderStatus.PENDING,
                              totalAmount, request.getShippingAddress());

        // Set order reference in items
        orderItems.forEach(item -> item.setOrder(order));

        Order savedOrder = orderRepository.save(order);

        // Decrement stock for each item
        for (CreateOrderRequest.OrderItemRequest item : request.getItems()) {
            try {
                productServiceClient.decrementStock(item.getProductId(), item.getQuantity());
            } catch (Exception e) {
                // If stock decrement fails, the transaction will rollback due to @Transactional
                throw new RuntimeException("Failed to decrement stock for product: " + item.getProductId());
            }
        }

        // Publish event
        publishOrderCreatedEvent(savedOrder);

        return savedOrder;
    }

    public Order getOrderById(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    public Order getOrderByIdAndUserId(UUID orderId, String userId) {
        return orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    public Page<Order> getOrdersByUserId(String userId, Pageable pageable) {
        return orderRepository.findByUserId(userId, pageable);
    }

    @Transactional
    public Order updateOrderStatus(UUID orderId, OrderStatus newStatus) {
        Order order = getOrderById(orderId);
        validateStatusTransition(order.getStatus(), newStatus);
        order.setStatus(newStatus);
        return orderRepository.save(order);
    }

    @KafkaListener(topics = "payment-success", groupId = "order-service")
    @Transactional
    public void handlePaymentSuccess(PaymentSuccessEvent event) {
        Order order = orderRepository.findById(event.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found: " + event.getOrderId()));

        if (order.getStatus() == OrderStatus.PENDING) {
            order.setStatus(OrderStatus.CONFIRMED);
            orderRepository.save(order);
        }
    }

    private void validateStock(UUID productId, int quantity) {
        try {
            Integer availableStock = productServiceClient.getProductStock(productId);
            if (availableStock == null || availableStock < quantity) {
                throw new RuntimeException("Insufficient stock for product: " + productId);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to validate stock for product: " + productId);
        }
    }

    private ProductServiceClient.ProductInfo getProductInfo(UUID productId) {
        try {
            return productServiceClient.getProductInfo(productId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch product info for: " + productId);
        }
    }

    private void validateStatusTransition(OrderStatus current, OrderStatus newStatus) {
        if (current == OrderStatus.CANCELLED || current == OrderStatus.DELIVERED) {
            throw new RuntimeException("Cannot change status of " + current + " order");
        }

        switch (newStatus) {
            case CONFIRMED:
                if (current != OrderStatus.PENDING) {
                    throw new RuntimeException("Can only confirm PENDING orders");
                }
                break;
            case SHIPPED:
                if (current != OrderStatus.CONFIRMED) {
                    throw new RuntimeException("Can only ship CONFIRMED orders");
                }
                break;
            case DELIVERED:
                if (current != OrderStatus.SHIPPED) {
                    throw new RuntimeException("Can only deliver SHIPPED orders");
                }
                break;
            case CANCELLED:
                // Can cancel from any status except DELIVERED
                if (current == OrderStatus.DELIVERED) {
                    throw new RuntimeException("Cannot cancel DELIVERED orders");
                }
                break;
            default:
                throw new RuntimeException("Invalid status transition");
        }
    }

    private void publishOrderCreatedEvent(Order order) {
        List<OrderCreatedEvent.OrderItemEvent> eventItems = order.getItems().stream()
                .map(item -> new OrderCreatedEvent.OrderItemEvent(
                        item.getProductId(), item.getProductName(),
                        item.getPrice(), item.getQuantity()))
                .collect(Collectors.toList());

        OrderCreatedEvent event = new OrderCreatedEvent(
                order.getId(), order.getUserId(), eventItems, order.getTotalAmount());

        kafkaTemplate.send("order-created", order.getId().toString(), event);
    }
}