package org.example.shopping.service.application.impl;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.example.shopping.domain.UserDomain;
import org.example.shopping.dto.request.post.CreateUserRequest;
import org.example.shopping.dto.request.put.UpdateUserRequest;
import org.example.shopping.dto.response.UserResponse;
import org.example.shopping.mapper.dtodomain.UserRequestMapper;
import org.example.shopping.mapper.dtodomain.UserResponseMapper;
import org.example.shopping.service.application.UserService;
import org.example.shopping.service.domain.UserDomainService;
import org.springframework.stereotype.Service;

/**
 * Delegates user operations to the domain service and uses MapStruct to convert API DTOs.
 *
 * @author dselent
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService
{
    private final UserDomainService domainService;
    private final UserRequestMapper requestMapper;
    private final UserResponseMapper responseMapper;

    /**
     * {@inheritDoc}
     */
    @Override
    public UserResponse create(CreateUserRequest request)
    {
        UserDomain input = requestMapper.toDomain(request);
        UserDomain createdUser = domainService.create(input);
        return responseMapper.toResponseDto(createdUser);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<UserResponse> list()
    {
        List<UserDomain> users = domainService.list();
        return responseMapper.toList(users);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UserResponse get(long id)
    {
        UserDomain user = domainService.get(id);
        return responseMapper.toResponseDto(user);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UserResponse update(long id, UpdateUserRequest request)
    {
        UserDomain input = requestMapper.toDomain(request);
        UserDomain updatedUser = domainService.update(id, input);
        return responseMapper.toResponseDto(updatedUser);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(long id)
    {
        domainService.delete(id);
    }
}
