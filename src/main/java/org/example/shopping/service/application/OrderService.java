package org.example.shopping.service.application;

import java.util.List;

import org.example.shopping.dto.request.post.CreateOrderRequest;
import org.example.shopping.dto.request.put.UpdateOrderRequest;
import org.example.shopping.dto.response.OrderResponse;
import org.example.shopping.dto.response.OrderSummaryResponse;

/**
 * Defines the order operations exposed to controllers and returns API response DTOs.
 *
 * @author dselent
 */
public interface OrderService
{
    /**
     * Creates an order and all lines atomically using current catalog prices.
     *
     * @param request the values for the new order
     * @return the created order response DTO
     * @throws org.example.shopping.exception.ResourceNotFoundException if the user or a product does not exist
     */
    OrderResponse create(CreateOrderRequest request);

    /**
     * Lists visible orders in ascending ID order. A non-admin caller in the secure profile sees only their own orders.
     *
     * @return the order response DTOs, or an empty list
     */
    List<OrderResponse> list();

    /**
     * Finds an order by ID.
     *
     * @param id the order ID
     * @return the matching order response DTO
     * @throws org.example.shopping.exception.ResourceNotFoundException if the order does not exist
     */
    OrderResponse get(long id);

    /**
     * Replaces the user and lines atomically and captures current prices for the replacement lines.
     *
     * @param id      the order ID
     * @param request the replacement values
     * @return the updated order response DTO
     * @throws org.example.shopping.exception.ResourceNotFoundException if the order does not exist or a referenced user or product does not exist
     */
    OrderResponse update(long id, UpdateOrderRequest request);

    /**
     * Soft-deletes an order and its active lines.
     *
     * @param id the order ID
     * @throws org.example.shopping.exception.ResourceNotFoundException if the order does not exist
     */
    void delete(long id);

    /**
     * Lists a user's order summaries in ascending order ID.
     *
     * @param userId the user ID
     * @return the order summaries, or an empty list
     * @throws org.example.shopping.exception.ResourceNotFoundException if the user does not exist
     */
    List<OrderSummaryResponse> summaries(long userId);
}
