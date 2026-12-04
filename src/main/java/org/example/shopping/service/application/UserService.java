package org.example.shopping.service.application;

import java.util.List;

import org.example.shopping.dto.request.post.CreateUserRequest;
import org.example.shopping.dto.request.put.UpdateUserRequest;
import org.example.shopping.dto.response.UserResponse;


/**
 * Defines the user operations exposed to controllers and returns API response DTOs.
 *
 * @author dselent
 */
public interface UserService
{
    /**
     * Creates a user. An omitted or null disabled flag defaults to {@code false}.
     *
     * @param request the values for the new user
     * @return the created user response DTO
     * @throws org.springframework.dao.DataIntegrityViolationException if the email is already in use
     */
    UserResponse create(CreateUserRequest request);

    /**
     * Lists visible users in ascending ID order. A non-admin caller in the secure profile sees only their own profile.
     *
     * @return the user response DTOs, or an empty list
     */
    List<UserResponse> list();

    /**
     * Finds a user by ID.
     *
     * @param id the user ID
     * @return the matching user response DTO
     * @throws org.example.shopping.exception.ResourceNotFoundException if the user does not exist
     */
    UserResponse get(long id);

    /**
     * Replaces the name and email while preserving the disabled flag when omitted or null.
     *
     * @param id      the user ID
     * @param request the replacement values
     * @return the updated user response DTO
     * @throws org.example.shopping.exception.ResourceNotFoundException if the user does not exist
     * @throws org.springframework.dao.DataIntegrityViolationException  if the email is already in use
     */
    UserResponse update(long id, UpdateUserRequest request);

    /**
     * Soft-deletes a user that has no active orders.
     *
     * @param id the user ID
     * @throws org.example.shopping.exception.ResourceNotFoundException if the user does not exist
     * @throws org.springframework.dao.DataIntegrityViolationException  if the user is referenced by an active order
     */
    void delete(long id);
}
