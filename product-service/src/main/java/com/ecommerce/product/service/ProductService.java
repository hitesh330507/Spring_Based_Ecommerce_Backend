package com.ecommerce.product.service;

import com.ecommerce.product.dto.ProductRequest;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.mapper.ProductMapper;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.product.specification.ProductSpecification;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductService(ProductRepository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    // ── READ ──────────────────────────────────────────────────────────────────

    /**
     * Returns a paginated list of products matching the given filters.
     * Results are NOT cached individually here because the combination of
     * filters + page makes the key space too large; caching happens at getById.
     */
    public Page<ProductResponse> getProducts(
            UUID categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String keyword,
            Pageable pageable
    ) {
        Specification<Product> spec = ProductSpecification.withFilters(categoryId, minPrice, maxPrice, keyword);
        return productRepository.findAll(spec, pageable)
                .map(productMapper::toResponse);
    }

    /**
     * Fetches a single product by its ID — result is cached.
     *
     * @throws EntityNotFoundException if not found
     */
    @Cacheable(value = "products", key = "#id")
    public ProductResponse getById(UUID id) {
        return productRepository.findById(id)
                .map(productMapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + id));
    }

    /**
     * Get the current stock for a product.
     */
    public Integer getStock(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + id));
        return product.getStock();
    }

    /**
     * Decrement the stock for a product.
     * Used during order creation.
     */
    @Transactional
    @CacheEvict(value = "products", key = "#id")
    public void decrementStock(UUID id, int quantity) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + id));

        if (product.getStock() < quantity) {
            throw new RuntimeException("Insufficient stock for product: " + id);
        }

        product.setStock(product.getStock() - quantity);
        productRepository.save(product);
    }

    // ── WRITE ─────────────────────────────────────────────────────────────────

    /**
     * Creates a new product and persists it.
     */
    @Transactional
    public ProductResponse create(ProductRequest request) {
        Product product = productMapper.toEntity(request);
        Product saved = productRepository.save(product);
        return productMapper.toResponse(saved);
    }

    /**
     * Updates an existing product.
     * Evicts the cached entry so the next getById fetches fresh data.
     *
     * @throws EntityNotFoundException if not found
     */
    @Transactional
    @CacheEvict(value = "products", key = "#id")
    public ProductResponse update(UUID id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + id));
        productMapper.updateEntityFromRequest(request, product);
        Product saved = productRepository.save(product);
        return productMapper.toResponse(saved);
    }

    /**
     * Soft-deletes a product (sets active = false).
     * Evicts the cached entry.
     *
     * @throws EntityNotFoundException if not found
     */
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "products", key = "#id")
    })
    public void delete(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + id));
        product.setActive(false);
        productRepository.save(product);
    }
}
