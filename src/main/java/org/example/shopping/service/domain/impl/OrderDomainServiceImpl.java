package org.example.shopping.service.domain.impl;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

import lombok.RequiredArgsConstructor;
import org.example.shopping.domain.OrderDomain;
import org.example.shopping.domain.OrderSummaryDomain;
import org.example.shopping.entity.OrderEntity;
import org.example.shopping.entity.OrderItemEntity;
import org.example.shopping.entity.UserEntity;
import org.example.shopping.exception.ResourceNotFoundException;
import org.example.shopping.mapper.domainentity.OrderMapper;
import org.example.shopping.repository.OrderRepository;
import org.example.shopping.repository.OrderSummaryRepository;
import org.example.shopping.repository.ProductRepository;
import org.example.shopping.repository.UserRepository;
import org.example.shopping.service.domain.OrderDomainService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Runs transactional order operations and maps persistent data into domain objects.
 *
 * @author dselent
 */
@Service
// Reads use a read-only transaction by default. Write methods override this with @Transactional.
// Applies Spring transaction management to this method with the specified settings.
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class OrderDomainServiceImpl implements OrderDomainService
{
    private final OrderRepository orders;
    private final UserRepository users;
    private final ProductRepository products;
    private final OrderSummaryRepository summaries;
    private final OrderMapper mapper;
    private final CustomAuthorizationServiceImpl authorization;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public OrderDomain create(OrderDomain input)
    {
        UserEntity user = findUserForOrder(input.getUserId());

        OrderEntity order = OrderEntity.builder()
                .user(user)
                .build();

        addItems(order, input);

        OrderEntity savedOrder = orders.saveAndFlush(order);

        return mapper.toDomain(savedOrder);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<OrderDomain> list()
    {
        List<OrderEntity> visibleOrders = authorization.scopedShoppingUserId()
                .map(orders::findAllByUser_IdOrderByIdAsc)
                .orElseGet(orders::findAllByOrderByIdAsc);

        // Map orders and their line items while the persistence context is still open.
        return mapper.toList(visibleOrders);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<OrderSummaryDomain> summaries(long userId)
    {
        // Check the user first to distinguish a missing user (404) from an empty order list.
        findUser(userId);
        return summaries.findByUserId(userId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OrderDomain get(long id)
    {
        OrderEntity order = orders.findById(id)
                .orElseThrow(() ->
                {
                    String message = String.format(
                            Locale.ROOT, ResourceNotFoundException.DEFAULT_MESSAGE_FORMAT, "Order", id);
                    return new ResourceNotFoundException(message, "Order", id);
                });

        long ownerId = order.getUser().getId();
        authorization.requireOrderAccess(ownerId);

        return mapper.toDomain(order);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public OrderDomain update(long id, OrderDomain input)
    {
        OrderEntity order = findLockedOrder(id);

        Long userId = input.getUserId();
        long ownerId = order.getUser().getId();

        authorization.requireOrderReplacementAccess(ownerId, userId);

        UserEntity user = findUserForOrder(userId);

        order.setUser(user);
        // Mutate the managed collection in place so Hibernate soft-deletes the orphaned lines.
        order.getItems().clear();
        // Force a parent row update for line-only replacements. PostgreSQL assigns the stored timestamp.
        order.setUpdatedAt(Instant.now());
        addItems(order, input);

        // Flush before mapping so the response includes the timestamp assigned by PostgreSQL.
        orders.flush();

        return mapper.toDomain(order);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void delete(long id)
    {
        OrderEntity order = findLockedOrder(id);
        long ownerId = order.getUser().getId();
        authorization.requireOrderAccess(ownerId);
        orders.delete(order);
    }

    private OrderEntity findLockedOrder(long id)
    {
        return orders.findOrderById(id)
                .orElseThrow(() ->
                {
                    String message = String.format(
                            Locale.ROOT, ResourceNotFoundException.DEFAULT_MESSAGE_FORMAT, "Order", id);
                    return new ResourceNotFoundException(message, "Order", id);
                });
    }

    private UserEntity findUser(long id)
    {
        return users.findById(id)
                .orElseThrow(() ->
                {
                    String message = String.format(
                            Locale.ROOT, ResourceNotFoundException.DEFAULT_MESSAGE_FORMAT, "User", id);
                    return new ResourceNotFoundException(message, "User", id);
                });
    }

    private UserEntity findUserForOrder(long id)
    {
        return users.findForOrderById(id)
                .orElseThrow(() ->
                {
                    String message = String.format(
                            Locale.ROOT, ResourceNotFoundException.DEFAULT_MESSAGE_FORMAT, "User", id);
                    return new ResourceNotFoundException(message, "User", id);
                });
    }

    private void addItems(OrderEntity order, OrderDomain input)
    {
        for (OrderDomain.Item item : input.getItems())
        {
            Long productId = item.getProductId();

            var product = products.findForOrderById(productId)
                    .orElseThrow(() ->
                    {
                        String message = String.format(
                                Locale.ROOT, ResourceNotFoundException.DEFAULT_MESSAGE_FORMAT, "Product", productId);
                        return new ResourceNotFoundException(message, "Product", productId);
                    });

            // Capture the catalog price so later price changes leave existing line totals intact.
            OrderItemEntity line = OrderItemEntity.builder()
                    .order(order)
                    .product(product)
                    .quantity(item.getQuantity())
                    .unitPrice(product.getPrice())
                    .build();
            order.getItems().add(line);
        }
    }
}
