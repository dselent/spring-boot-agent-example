package org.example.shopping.service.domain;

import java.util.List;

import org.example.shopping.domain.OrderDomain;
import org.example.shopping.domain.OrderSummaryDomain;

/**
 * Defines reusable order operations that accept and return domain objects.
 *
 * @author dselent
 */
public interface OrderDomainService
{
    /**
     * Creates an order and all lines atomically using current catalog prices.
     *
     * @param input the values for the new order
     * @return the created order domain object
     * @throws org.example.shopping.exception.ResourceNotFoundException if the user or a product does not exist
     */
    OrderDomain create(OrderDomain input);

    /**
     * Lists visible orders in ascending ID order. A non-admin caller in the secure profile sees only their own orders.
     *
     * @return the order domain objects, or an empty list
     */
    List<OrderDomain> list();

    /**
     * Finds an order by ID.
     *
     * @param id the order ID
     * @return the matching order domain object
     * @throws org.example.shopping.exception.ResourceNotFoundException if the order does not exist
     */
    OrderDomain get(long id);

    /**
     * Replaces the user and lines atomically and captures current prices for the replacement lines.
     *
     * @param id    the order ID
     * @param input the replacement values
     * @return the updated order domain object
     * @throws org.example.shopping.exception.ResourceNotFoundException if the order does not exist or a referenced user or product does not exist
     */
    OrderDomain update(long id, OrderDomain input);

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
    List<OrderSummaryDomain> summaries(long userId);
}
