package com.ecommerce.cart.service;

import com.ecommerce.cart.dto.AddItemRequest;
import com.ecommerce.cart.model.Cart;
import com.ecommerce.cart.model.CartItem;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * All cart mutations go through this service.
 * Redis key pattern: {@code cart:{userId}}
 * TTL is refreshed on every write (configurable via {@code cart.ttl-days}).
 */
@Service
public class CartService {

    private static final String KEY_PREFIX = "cart:";

    private final RedisTemplate<String, Cart> redisTemplate;
    private final long ttlDays;

    public CartService(
            RedisTemplate<String, Cart> redisTemplate,
            @Value("${cart.ttl-days:7}") long ttlDays) {
        this.redisTemplate = redisTemplate;
        this.ttlDays = ttlDays;
    }

    // ── GET /api/cart ─────────────────────────────────────────────────────────

    /**
     * Fetches the cart for the given user.
     * Returns an empty cart (not persisted) if none exists yet.
     */
    public Cart getCart(String userId) {
        Cart cart = redisTemplate.opsForValue().get(key(userId));
        return cart != null ? cart : new Cart(userId);
    }

    // ── POST /api/cart/items ──────────────────────────────────────────────────

    /**
     * Adds a new item or increments the quantity if the product already exists.
     */
    public Cart addItem(String userId, AddItemRequest req) {
        Cart cart = getCart(userId);

        Optional<CartItem> existing = findItem(cart, req.getProductId());
        if (existing.isPresent()) {
            // Increment quantity
            existing.get().setQuantity(existing.get().getQuantity() + req.getQuantity());
        } else {
            // Add brand-new item
            CartItem item = new CartItem(
                    req.getProductId(),
                    req.getName(),
                    req.getPrice(),
                    req.getQuantity(),
                    req.getImageUrl()
            );
            cart.getItems().add(item);
        }

        save(cart);
        return cart;
    }

    // ── PUT /api/cart/items/{productId} ───────────────────────────────────────

    /**
     * Sets the quantity of an existing cart item.
     *
     * @throws IllegalArgumentException if the product is not in the cart.
     */
    public Cart updateItemQty(String userId, UUID productId, int quantity) {
        Cart cart = getCart(userId);

        CartItem item = findItem(cart, productId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Product " + productId + " not found in cart"));

        item.setQuantity(quantity);
        save(cart);
        return cart;
    }

    // ── DELETE /api/cart/items/{productId} ────────────────────────────────────

    /**
     * Removes a single item from the cart.
     *
     * @throws IllegalArgumentException if the product is not in the cart.
     */
    public Cart removeItem(String userId, UUID productId) {
        Cart cart = getCart(userId);

        boolean removed = cart.getItems()
                .removeIf(i -> productId.equals(i.getProductId()));

        if (!removed) {
            throw new IllegalArgumentException(
                    "Product " + productId + " not found in cart");
        }

        save(cart);
        return cart;
    }

    // ── DELETE /api/cart ──────────────────────────────────────────────────────

    /** Deletes the entire cart from Redis. */
    public void clearCart(String userId) {
        redisTemplate.delete(key(userId));
    }

    // ── Internals ─────────────────────────────────────────────────────────────

    private String key(String userId) {
        return KEY_PREFIX + userId;
    }

    private Optional<CartItem> findItem(Cart cart, UUID productId) {
        return cart.getItems().stream()
                .filter(i -> productId.equals(i.getProductId()))
                .findFirst();
    }

    /** Persists the cart and resets the sliding TTL. */
    private void save(Cart cart) {
        redisTemplate.opsForValue().set(key(cart.getUserId()), cart, ttlDays, TimeUnit.DAYS);
    }
}
