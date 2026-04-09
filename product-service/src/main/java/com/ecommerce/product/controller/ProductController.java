package com.ecommerce.product.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.product.dto.ProductRequest;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.service.ProductService;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * REST controller for Product CRUD.
 *
 * <pre>
 * GET    /api/products          — paginated + filtered (public)
 * GET    /api/products/{id}     — single product, cached (public)
 * POST   /api/products          — create  (ADMIN only)
 * PUT    /api/products/{id}     — update  (ADMIN only, evicts cache)
 * DELETE /api/products/{id}     — soft-delete (ADMIN only, evicts cache)
 * </pre>
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // ── GET /api/products ─────────────────────────────────────────────────────

    /**
     * Paginated product list with optional Specification filters.
     *
     * @param categoryId filter by exact category UUID
     * @param minPrice   inclusive lower bound on price
     * @param maxPrice   inclusive upper bound on price
     * @param q          keyword search on name / description
     * @param pageable   page / size / sort (defaults: page=0, size=20, sort=name,asc)
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getProducts(
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String q,
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        Page<ProductResponse> page = productService.getProducts(categoryId, minPrice, maxPrice, q, pageable);
        return ResponseEntity.ok(ApiResponse.success(page));
    }

    // ── GET /api/products/{id} ────────────────────────────────────────────────

    /**
     * Fetch a single product by ID.
     * Response is served from cache ("products") if already loaded.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(productService.getById(id)));
    }

    // ── POST /api/products ────────────────────────────────────────────────────

    /**
     * Create a new product.
     * Requires {@code ROLE_ADMIN}.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductResponse>> create(
            @Valid @RequestBody ProductRequest request
    ) {
        ProductResponse created = productService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Product created successfully", created));
    }

    // ── PUT /api/products/{id} ────────────────────────────────────────────────

    /**
     * Update an existing product.
     * Requires {@code ROLE_ADMIN}. Cache entry for this id is evicted.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody ProductRequest request
    ) {
        ProductResponse updated = productService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success("Product updated successfully", updated));
    }

    // ── DELETE /api/products/{id} ─────────────────────────────────────────────

    /**
     * Soft-delete a product (sets {@code active = false}).
     * Requires {@code ROLE_ADMIN}. Cache entry for this id is evicted.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        productService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Product deleted successfully", null));
    }

    // ── GET /api/products/{id}/stock ──────────────────────────────────────────

    /**
     * Get the current stock for a product.
     */
    @GetMapping("/{id}/stock")
    public ResponseEntity<ApiResponse<Integer>> getStock(@PathVariable UUID id) {
        Integer stock = productService.getStock(id);
        return ResponseEntity.ok(ApiResponse.success(stock));
    }

    // ── PUT /api/products/{id}/stock ──────────────────────────────────────────

    /**
     * Decrement the stock for a product.
     * Used by order-service during order creation.
     */
    @PutMapping("/{id}/stock")
    public ResponseEntity<ApiResponse<Void>> decrementStock(
            @PathVariable UUID id,
            @RequestParam int quantity) {

        productService.decrementStock(id, quantity);
        return ResponseEntity.ok(ApiResponse.success("Stock decremented", null));
    }
}
