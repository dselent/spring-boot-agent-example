package org.example.shopping.mapper.dtodomain;

import org.example.shopping.domain.OrderDomain;
import org.example.shopping.domain.OrderSummaryDomain;
import org.example.shopping.dto.response.OrderResponse;
import org.example.shopping.dto.response.OrderSummaryResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Converts order domain results into API responses.
 *
 * @author dselent
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface OrderResponseMapper
{
    /**
     * Converts an order domain object into an API response.
     *
     * @param domain the order domain object
     * @return the mapped response, or {@code null} for a null domain object
     */
    OrderResponse toResponseDto(OrderDomain domain);

    /**
     * Converts a domain order line into an API response.
     *
     * @param item the domain line
     * @return the mapped line response, or {@code null} for a null line
     */
    OrderResponse.Item toResponseDto(OrderDomain.Item item);

    /**
     * Converts a domain order summary into an API response.
     *
     * @param summary the domain summary
     * @return the mapped summary response, or {@code null} for a null summary
     */
    OrderSummaryResponse toResponseDto(OrderSummaryDomain summary);

    /**
     * Converts order domain objects to API responses in input order.
     *
     * @param orders the list to map
     * @return the unmodifiable list of mapped results
     */
    default List<OrderResponse> toList(List<OrderDomain> orders)
    {
        return orders.stream()
                .map(this::toResponseDto)
                .toList();
    }

    /**
     * Converts order summaries to API responses in input order.
     *
     * @param summaries the list to map
     * @return the unmodifiable list of mapped results
     */
    default List<OrderSummaryResponse> toSummaryList(List<OrderSummaryDomain> summaries)
    {
        return summaries.stream()
                .map(this::toResponseDto)
                .toList();
    }
}
