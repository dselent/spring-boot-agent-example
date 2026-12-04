package org.example.shopping.service.domain.impl;

import java.util.List;
import java.util.Locale;

import lombok.RequiredArgsConstructor;
import org.example.shopping.repository.OrderRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.example.shopping.domain.UserDomain;
import org.example.shopping.entity.UserEntity;
import org.example.shopping.exception.ResourceNotFoundException;
import org.example.shopping.mapper.domainentity.UserMapper;
import org.example.shopping.repository.UserRepository;
import org.example.shopping.service.domain.UserDomainService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Runs transactional user operations and maps persistent data into domain objects.
 *
 * @author dselent
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class UserDomainServiceImpl implements UserDomainService
{
    private final UserRepository repository;
    private final OrderRepository orders;
    private final UserMapper mapper;
    private final CustomAuthorizationServiceImpl authorization;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public UserDomain create(UserDomain input)
    {
        boolean disabled = Boolean.TRUE.equals(input.getDisabled());

        UserEntity entity = UserEntity.builder()
                .name(input.getName())
                .email(input.getEmail())
                .disabled(disabled)
                .build();

        UserEntity savedUser = repository.save(entity);

        return mapper.toDomain(savedUser);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<UserDomain> list()
    {
        List<UserEntity> visibleUsers = authorization.scopedShoppingUserId()
                .map(callerId -> repository.findById(callerId).stream().toList())
                .orElseGet(() -> repository.findAll(Sort.by(UserEntity.UserColumns.ID)));

        return mapper.toList(visibleUsers);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UserDomain get(long id)
    {
        UserEntity user = find(id);
        return mapper.toDomain(user);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public UserDomain update(long id, UserDomain input)
    {
        UserEntity entity = findForWrite(id);

        entity.setName(input.getName());
        entity.setEmail(input.getEmail());

        Boolean disabled = input.getDisabled();

        if (disabled != null)
        {
            entity.setDisabled(disabled);
        }

        repository.flush();

        return mapper.toDomain(entity);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void delete(long id)
    {
        UserEntity entity = findForWrite(id);

        if (orders.existsByUser_Id(id))
        {
            throw new DataIntegrityViolationException("An active order references this user.");
        }

        repository.delete(entity);
    }

    private UserEntity findForWrite(long id)
    {
        return repository.findUserById(id)
                .orElseThrow(() ->
                {
                    String message = String.format(
                            Locale.ROOT, ResourceNotFoundException.DEFAULT_MESSAGE_FORMAT, "User", id);
                    return new ResourceNotFoundException(message, "User", id);
                });
    }

    private UserEntity find(long id)
    {
        return repository.findById(id)
                .orElseThrow(() ->
                {
                    String message = String.format(
                            Locale.ROOT, ResourceNotFoundException.DEFAULT_MESSAGE_FORMAT, "User", id);
                    return new ResourceNotFoundException(message, "User", id);
                });
    }
}
