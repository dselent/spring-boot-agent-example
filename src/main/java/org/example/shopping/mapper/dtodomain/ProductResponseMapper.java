package org.example.shopping.mapper.dtodomain;

import org.example.shopping.domain.ProductDomain;
import org.example.shopping.dto.response.ProductResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Converts product domain results into API responses.
 *
 * @author dselent
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ProductResponseMapper
{
    /**
     * Converts a product domain object into an API response.
     *
     * @param domain the product domain object
     * @return the mapped response, or {@code null} for a null domain object
     */
    ProductResponse toResponseDto(ProductDomain domain);

    /**
     * Converts product domain objects to API responses in input order.
     *
     * @param products the list to map
     * @return the unmodifiable list of mapped results
     */
    default List<ProductResponse> toList(List<ProductDomain> products)
    {
        return products.stream()
                .map(this::toResponseDto)
                .toList();
    }
}
