package com.ecommerce.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.UUID;

@FeignClient(name = "product-service", url = "${product-service.url:http://localhost:8082}")
public interface ProductServiceClient {

    @GetMapping("/api/products/{productId}/stock")
    Integer getProductStock(@PathVariable UUID productId);

    @GetMapping("/api/products/{productId}")
    ProductInfo getProductInfo(@PathVariable UUID productId);

    @PutMapping("/api/products/{productId}/stock")
    void decrementStock(@PathVariable UUID productId, @RequestParam int quantity);

    class ProductInfo {
        private String name;
        private BigDecimal price;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }
    }
}