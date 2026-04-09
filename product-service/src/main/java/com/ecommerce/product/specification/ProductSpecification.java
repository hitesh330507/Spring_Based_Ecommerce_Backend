package com.ecommerce.product.specification;

import com.ecommerce.product.entity.Product;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ProductSpecification {

    private ProductSpecification() {
        // utility class
    }

    /**
     * Build a Specification that filters products by:
     *  - categoryId  (exact match on category_id column)
     *  - minPrice    (price >= minPrice)
     *  - maxPrice    (price <= maxPrice)
     *  - keyword     (LIKE search on name or description, case-insensitive)
     *
     * Only non-null parameters are applied; all active conditions are AND-ed together.
     */
    public static Specification<Product> withFilters(
            UUID categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String keyword
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (categoryId != null) {
                predicates.add(cb.equal(root.get("categoryId"), categoryId));
            }

            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }

            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }

            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.toLowerCase() + "%";
                Predicate nameLike = cb.like(cb.lower(root.get("name")), pattern);
                Predicate descLike = cb.like(cb.lower(root.get("description")), pattern);
                predicates.add(cb.or(nameLike, descLike));
            }

            // Only show active products unless explicitly filtered
            predicates.add(cb.isTrue(root.get("active")));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
