package org.example.shopping.mapper.domainentity;

import org.example.shopping.domain.ProductDomain;
import org.example.shopping.entity.ProductEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Maps product persistence data into domain objects.
 *
 * @author dselent
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ProductMapper
{
    /**
     * Converts a product entity into a domain object.
     *
     * @param entity the product entity
     * @return the mapped domain object, or {@code null} for a null entity
     */
    ProductDomain toDomain(ProductEntity entity);

    /**
     * Converts product entities to domain objects in input order.
     *
     * @param products the list to map
     * @return the unmodifiable list of mapped results
     */
    default List<ProductDomain> toList(List<ProductEntity> products)
    {
        return products.stream()
                .map(this::toDomain)
                .toList();
    }
}
