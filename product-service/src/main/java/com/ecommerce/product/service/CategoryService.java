package com.ecommerce.product.service;

import com.ecommerce.product.dto.CategoryResponse;
import com.ecommerce.product.entity.Category;
import com.ecommerce.product.mapper.CategoryMapper;
import com.ecommerce.product.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public CategoryService(CategoryRepository categoryRepository, CategoryMapper categoryMapper) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
    }

    /** Returns a flat, unordered list of every category. */
    public List<CategoryResponse> getAllFlat() {
        return categoryRepository.findAll()
                .stream()
                .map(categoryMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Returns the category hierarchy as a tree.
     * Root nodes are categories whose parentId is null;
     * each root's children list is recursively populated.
     */
    public List<CategoryResponse> getTree() {
        List<Category> all = categoryRepository.findAll();

        // Map entity id → DTO
        Map<UUID, CategoryResponse> dtoMap = all.stream()
                .collect(Collectors.toMap(Category::getId, categoryMapper::toResponse));

        List<CategoryResponse> roots = new java.util.ArrayList<>();

        for (Category category : all) {
            CategoryResponse dto = dtoMap.get(category.getId());
            if (category.getParentId() == null) {
                roots.add(dto);
            } else {
                CategoryResponse parent = dtoMap.get(category.getParentId());
                if (parent != null) {
                    parent.getChildren().add(dto);
                } else {
                    // Orphan — still expose at root level
                    roots.add(dto);
                }
            }
        }

        return roots;
    }
}
