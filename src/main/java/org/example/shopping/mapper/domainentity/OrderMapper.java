package org.example.shopping.mapper.domainentity;

import org.example.shopping.domain.OrderDomain;
import org.example.shopping.entity.OrderEntity;
import org.example.shopping.entity.OrderItemEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Maps order persistence data into domain objects.
 *
 * @author dselent
 */
// Tells MapStruct to generate an implementation of this mapping interface.
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface OrderMapper
{
    /**
     * Converts an order entity into a domain object.
     *
     * @param entity the order entity
     * @return the mapped domain object, or {@code null} for a null entity
     */
    // Configures how MapStruct handles a specific target property.
    @Mapping(target = "userId", source = "user.id")
    OrderDomain toDomain(OrderEntity entity);

    /**
     * Converts an order line and extracts its product ID.
     *
     * @param item the persisted line item
     * @return the mapped domain line, or {@code null} for a null item
     */
    @Mapping(target = "productId", source = "product.id")
    OrderDomain.Item toDomain(OrderItemEntity item);

    /**
     * Converts order entities to domain objects in input order.
     *
     * @param orders the list to map
     * @return the unmodifiable list of mapped results
     */
    default List<OrderDomain> toList(List<OrderEntity> orders)
    {
        return orders.stream()
                .map(this::toDomain)
                .toList();
    }
}
