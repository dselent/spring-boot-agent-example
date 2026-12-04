package org.example.shopping.service.domain;

import java.util.List;

import org.example.shopping.domain.UserDomain;


/**
 * Defines reusable user operations that accept and return domain objects.
 *
 * @author dselent
 */
public interface UserDomainService
{
    /**
     * Creates a user. A null disabled flag defaults to {@code false}.
     *
     * @param input the values for the new user
     * @return the created user domain object
     * @throws org.springframework.dao.DataIntegrityViolationException if the email is already in use
     */
    UserDomain create(UserDomain input);

    /**
     * Lists visible users in ascending ID order. A non-admin caller in the secure profile sees only their own profile.
     *
     * @return the user domain objects, or an empty list
     */
    List<UserDomain> list();

    /**
     * Finds a user by ID.
     *
     * @param id the user ID
     * @return the matching user domain object
     * @throws org.example.shopping.exception.ResourceNotFoundException if the user does not exist
     */
    UserDomain get(long id);

    /**
     * Replaces the name and email while preserving the disabled flag when its input value is null.
     *
     * @param id    the user ID
     * @param input the replacement values
     * @return the updated user domain object
     * @throws org.example.shopping.exception.ResourceNotFoundException if the user does not exist
     * @throws org.springframework.dao.DataIntegrityViolationException  if the email is already in use
     */
    UserDomain update(long id, UserDomain input);

    /**
     * Soft-deletes a user that has no active orders.
     *
     * @param id the user ID
     * @throws org.example.shopping.exception.ResourceNotFoundException if the user does not exist
     * @throws org.springframework.dao.DataIntegrityViolationException  if the user is referenced by an active order
     */
    void delete(long id);
}
