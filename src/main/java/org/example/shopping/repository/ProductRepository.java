package org.example.shopping.repository;


import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.example.shopping.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

/**
 * Provides JPA persistence operations for catalog products.
 *
 * @author dselent
 */
public interface ProductRepository extends JpaRepository<ProductEntity, Long>
{
    /**
     * Locks an active record for a direct update or deletion.
     *
     * @param id the record ID
     * @return the locked record if present
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ProductEntity> findProductById(long id);

    /**
     * Locks an active record against deletion while an order references it.
     *
     * @param id the record ID
     * @return the locked record if present
     */
    @Lock(LockModeType.PESSIMISTIC_READ)
    Optional<ProductEntity> findForOrderById(long id);
}
