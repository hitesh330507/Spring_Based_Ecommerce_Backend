package com.ecommerce.product.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.product.dto.CategoryResponse;
import com.ecommerce.product.service.CategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for Category queries.
 *
 * <pre>
 * GET /api/categories        — flat list of all categories
 * GET /api/categories/tree   — hierarchical tree (root → children → grandchildren …)
 * </pre>
 *
 * Both endpoints are public (no auth required).
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * Returns every category as a flat, unordered list.
     * Useful for dropdowns or selection inputs.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getAllFlat() {
        return ResponseEntity.ok(ApiResponse.success(categoryService.getAllFlat()));
    }

    /**
     * Returns the same categories arranged as a tree.
     * Root nodes have {@code parentId = null}; each node's {@code children}
     * list is recursively populated.
     */
    @GetMapping("/tree")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getTree() {
        return ResponseEntity.ok(ApiResponse.success(categoryService.getTree()));
    }
}
