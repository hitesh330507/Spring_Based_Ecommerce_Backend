package com.ecommerce.product.service;

import com.ecommerce.product.dto.ProductRequest;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.entity.Category;
import com.ecommerce.product.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class ProductServiceTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CacheManager cacheManager;

    private UUID categoryId;

    @BeforeEach
    void setUp() {
        Category category = new Category();
        category.setName("Electronics");
        category = categoryRepository.save(category);
        categoryId = category.getId();
        
        // Clear caches
        cacheManager.getCacheNames().forEach(name -> cacheManager.getCache(name).clear());
    }

    @Test
    void testCreateAndGetProduct() {
        ProductRequest request = new ProductRequest();
        request.setName("Smartphone");
        request.setDescription("A smart phone");
        request.setPrice(BigDecimal.valueOf(500.0));
        request.setStock(10);
        request.setCategoryId(categoryId);

        ProductResponse created = productService.create(request);
        assertThat(created).isNotNull();
        assertThat(created.getId()).isNotNull();

        ProductResponse fetched = productService.getById(created.getId());
        assertThat(fetched.getName()).isEqualTo("Smartphone");

        // Cache hit
        ProductResponse fetchedAgain = productService.getById(created.getId());
        assertThat(fetchedAgain.getName()).isEqualTo("Smartphone");
    }

    @Test
    void testUpdateProductEvictsCache() {
        ProductRequest request = new ProductRequest();
        request.setName("Laptop");
        request.setDescription("A laptop");
        request.setPrice(BigDecimal.valueOf(1000.0));
        request.setStock(5);
        request.setCategoryId(categoryId);

        ProductResponse created = productService.create(request);

        // Fetch to populate cache
        productService.getById(created.getId());
        
        // Ensure it is in cache
        assertThat(cacheManager.getCache("products").get(created.getId())).isNotNull();

        // Update product
        ProductRequest updateRequest = new ProductRequest();
        updateRequest.setName("Gaming Laptop");
        updateRequest.setDescription("A laptop");
        updateRequest.setPrice(BigDecimal.valueOf(1500.0));
        updateRequest.setStock(5);
        updateRequest.setCategoryId(categoryId);

        productService.update(created.getId(), updateRequest);

        // Cache should be evicted
        assertThat(cacheManager.getCache("products").get(created.getId())).isNull();
    }
}
