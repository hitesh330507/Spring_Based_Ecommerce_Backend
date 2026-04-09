package com.ecommerce.product.mapper;

import com.ecommerce.product.dto.CategoryResponse;
import com.ecommerce.product.entity.Category;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    CategoryResponse toResponse(Category category);
}
