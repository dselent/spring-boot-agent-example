package org.example.shopping.mapper.dtodomain;

import org.example.shopping.domain.ProductDomain;
import org.example.shopping.dto.request.post.CreateProductRequest;
import org.example.shopping.dto.request.put.UpdateProductRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

/**
 * Converts product requests into domain objects for create and update operations.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ProductRequestMapper
{
    /**
     * Converts a product request into a domain object.
     *
     * @param request the product request
     * @return the mapped domain object, or {@code null} for a null request
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    ProductDomain toDomain(CreateProductRequest request);

    /**
     * Converts an update request into a domain object.
     *
     * @param request the update request
     * @return the mapped domain object, or {@code null} for a null request
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    ProductDomain toDomain(UpdateProductRequest request);
}
