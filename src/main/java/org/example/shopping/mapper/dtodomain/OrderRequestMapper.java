package org.example.shopping.mapper.dtodomain;

import org.example.shopping.domain.OrderDomain;
import org.example.shopping.dto.request.OrderItemRequest;
import org.example.shopping.dto.request.post.CreateOrderRequest;
import org.example.shopping.dto.request.put.UpdateOrderRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

/**
 * Converts order requests into domain objects for create and update operations.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface OrderRequestMapper
{
    /**
     * Converts an order request into a domain object.
     *
     * @param request the order request
     * @return the mapped domain object, or {@code null} for a null request
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    OrderDomain toDomain(CreateOrderRequest request);

    /**
     * Converts an update request into a domain object.
     *
     * @param request the update request
     * @return the mapped domain object, or {@code null} for a null request
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    OrderDomain toDomain(UpdateOrderRequest request);

    /**
     * Converts a request line into a domain order item.
     *
     * @param item the request line
     * @return the mapped domain item, or {@code null} for a null line
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "unitPrice", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    OrderDomain.Item toDomain(OrderItemRequest item);
}
