package com.ecommerce.product.mapper;

import com.ecommerce.product.dto.ProductRequest;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.entity.Product;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    /** Maps a Product entity to its response DTO. */
    ProductResponse toResponse(Product product);

    /** Maps a ProductRequest DTO to a new Product entity (id / audit fields ignored). */
    Product toEntity(ProductRequest request);

    /**
     * Partially updates an existing Product entity from a request DTO.
     * Null fields in the request are left unchanged on the target.
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(ProductRequest request, @MappingTarget Product product);
}
