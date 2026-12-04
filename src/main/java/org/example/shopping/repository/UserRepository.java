package org.example.shopping.repository;


import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.example.shopping.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

/**
 * Provides JPA persistence operations for shopping users.
 *
 * @author dselent
 */
public interface UserRepository extends JpaRepository<UserEntity, Long>
{
    /**
     * Locks an active record for a direct update or deletion.
     *
     * @param id the record ID
     * @return the locked record if present
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<UserEntity> findUserById(long id);

    /**
     * Locks an active record against deletion while an order references it.
     *
     * @param id the record ID
     * @return the locked record if present
     */
    @Lock(LockModeType.PESSIMISTIC_READ)
    Optional<UserEntity> findForOrderById(long id);
}
