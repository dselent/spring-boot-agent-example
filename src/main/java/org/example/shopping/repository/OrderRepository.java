package org.example.shopping.repository;


import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.example.shopping.entity.OrderEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

/**
 * Provides JPA persistence operations for order aggregates.
 *
 * @author dselent
 */
public interface OrderRepository extends JpaRepository<OrderEntity, Long>
{
    /**
     * Fetches all orders and their line items in ascending order ID.
     *
     * @return the orders with items loaded
     */
    // Both list queries fetch line items up front to avoid a separate query per order during mapping.
    // Specifies which entity associations the repository method fetches.
    @EntityGraph(attributePaths = "items")
    List<OrderEntity> findAllByOrderByIdAsc();

    /**
     * @param userId the owner ID
     * @return the owner's orders with items loaded in ascending order ID
     */
    @EntityGraph(attributePaths = "items")
    List<OrderEntity> findAllByUser_IdOrderByIdAsc(long userId);

    /**
     * @param id     the order ID
     * @param userId the owner ID
     * @return whether the order belongs to the specified user
     */
    boolean existsByIdAndUser_Id(long id, long userId);

    /**
     * Checks for active orders owned by the user.
     *
     * @param userId the owner ID
     * @return whether an active order references the user
     */
    boolean existsByUser_Id(long userId);

    /**
     * Checks for active order lines that reference the product.
     *
     * @param productId the product ID
     * @return whether an active order line references the product
     */
    boolean existsByItems_Product_Id(long productId);

    /**
     * Acquires a pessimistic write lock on the order for the current transaction.
     *
     * @param id the order ID
     * @return the locked order, or an empty optional if no order matches
     */
    // Serialize updates and deletes of the same order by locking its row until the transaction ends.
    // Applies the specified JPA lock mode when this repository method runs.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<OrderEntity> findOrderById(long id);
}
