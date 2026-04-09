package com.ecommerce.cart.controller;

import com.ecommerce.cart.dto.AddItemRequest;
import com.ecommerce.cart.dto.UpdateQtyRequest;
import com.ecommerce.cart.model.Cart;
import com.ecommerce.cart.service.CartService;
import com.ecommerce.common.dto.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for all cart operations.
 * The authenticated user's username (from the JWT sub claim) is used as the cart key.
 *
 * Base path: /api/cart
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // ── GET /api/cart ─────────────────────────────────────────────────────────

    /**
     * Fetch the current user's cart.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Cart>> getCart(
            @AuthenticationPrincipal UserDetails user) {

        Cart cart = cartService.getCart(user.getUsername());
        return ResponseEntity.ok(ApiResponse.success(cart));
    }

    // ── POST /api/cart/items ──────────────────────────────────────────────────

    /**
     * Add a product to the cart, or increment its quantity if it already exists.
     */
    @PostMapping("/items")
    public ResponseEntity<ApiResponse<Cart>> addItem(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody AddItemRequest request) {

        Cart cart = cartService.addItem(user.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Item added to cart", cart));
    }

    // ── PUT /api/cart/items/{productId} ───────────────────────────────────────

    /**
     * Update the quantity of an existing cart item.
     * Returns 404 if the product is not in the cart.
     */
    @PutMapping("/items/{productId}")
    public ResponseEntity<ApiResponse<Cart>> updateItemQty(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable UUID productId,
            @Valid @RequestBody UpdateQtyRequest request) {

        Cart cart = cartService.updateItemQty(user.getUsername(), productId, request.getQuantity());
        return ResponseEntity.ok(ApiResponse.success("Item quantity updated", cart));
    }

    // ── DELETE /api/cart/items/{productId} ────────────────────────────────────

    /**
     * Remove a single item from the cart.
     * Returns 404 if the product is not in the cart.
     */
    @DeleteMapping("/items/{productId}")
    public ResponseEntity<ApiResponse<Cart>> removeItem(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable UUID productId) {

        Cart cart = cartService.removeItem(user.getUsername(), productId);
        return ResponseEntity.ok(ApiResponse.success("Item removed from cart", cart));
    }

    // ── DELETE /api/cart ──────────────────────────────────────────────────────

    /**
     * Clear all items from the cart.
     */
    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> clearCart(
            @AuthenticationPrincipal UserDetails user) {

        cartService.clearCart(user.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Cart cleared", null));
    }
}
