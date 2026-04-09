package com.ecommerce.cart.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * A single line-item inside a cart.
 * Stored as a hash field inside the Redis cart hash.
 */
public class CartItem implements Serializable {

    private UUID productId;
    private String name;
    private BigDecimal price;      // unit price at the time of add
    private int quantity;
    private String imageUrl;

    public CartItem() {}

    public CartItem(UUID productId, String name, BigDecimal price, int quantity, String imageUrl) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.imageUrl = imageUrl;
    }

    // ── Computed ──────────────────────────────────────────────────────────────

    /** Convenience subtotal = price × quantity */
    public BigDecimal getSubtotal() {
        return price == null ? BigDecimal.ZERO : price.multiply(BigDecimal.valueOf(quantity));
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public UUID getProductId() { return productId; }
    public void setProductId(UUID productId) { this.productId = productId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
