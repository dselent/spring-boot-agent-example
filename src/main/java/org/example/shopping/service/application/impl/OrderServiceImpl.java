package org.example.shopping.service.application.impl;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.example.shopping.domain.OrderDomain;
import org.example.shopping.domain.OrderSummaryDomain;
import org.example.shopping.dto.request.post.CreateOrderRequest;
import org.example.shopping.dto.request.put.UpdateOrderRequest;
import org.example.shopping.dto.response.OrderResponse;
import org.example.shopping.dto.response.OrderSummaryResponse;
import org.example.shopping.mapper.dtodomain.OrderRequestMapper;
import org.example.shopping.mapper.dtodomain.OrderResponseMapper;
import org.example.shopping.service.application.OrderService;
import org.example.shopping.service.domain.OrderDomainService;
import org.springframework.stereotype.Service;

/**
 * Delegates order operations to the domain service and uses MapStruct to convert API DTOs.
 *
 * @author dselent
 */
// Registers this class as a Spring service component.
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService
{
    private final OrderDomainService domainService;
    private final OrderRequestMapper requestMapper;
    private final OrderResponseMapper responseMapper;

    /**
     * {@inheritDoc}
     */
    @Override
    public OrderResponse create(CreateOrderRequest request)
    {
        OrderDomain input = requestMapper.toDomain(request);
        OrderDomain createdOrder = domainService.create(input);
        return responseMapper.toResponseDto(createdOrder);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<OrderResponse> list()
    {
        List<OrderDomain> orders = domainService.list();
        return responseMapper.toList(orders);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OrderResponse get(long id)
    {
        OrderDomain order = domainService.get(id);
        return responseMapper.toResponseDto(order);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OrderResponse update(long id, UpdateOrderRequest request)
    {
        OrderDomain input = requestMapper.toDomain(request);
        OrderDomain updatedOrder = domainService.update(id, input);
        return responseMapper.toResponseDto(updatedOrder);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(long id)
    {
        domainService.delete(id);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<OrderSummaryResponse> summaries(long userId)
    {
        List<OrderSummaryDomain> summaries = domainService.summaries(userId);
        return responseMapper.toSummaryList(summaries);
    }
}
