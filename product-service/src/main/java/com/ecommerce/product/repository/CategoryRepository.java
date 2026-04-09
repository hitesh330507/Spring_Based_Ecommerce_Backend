package com.ecommerce.product.repository;

import com.ecommerce.product.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID> {

    /** All top-level categories (no parent). */
    List<Category> findByParentIdIsNull();

    /** All direct children of a given parent. */
    List<Category> findByParentId(UUID parentId);
}
