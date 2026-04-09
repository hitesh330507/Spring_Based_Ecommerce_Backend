package com.ecommerce.cart.dto;

import jakarta.validation.constraints.Min;

/**
 * Request body for PUT /api/cart/items/{productId}
 */
public class UpdateQtyRequest {

    @Min(value = 1, message = "quantity must be at least 1")
    private int quantity;

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
