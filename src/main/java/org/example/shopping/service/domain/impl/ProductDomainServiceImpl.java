package org.example.shopping.service.domain.impl;

import java.util.List;
import java.util.Locale;

import lombok.RequiredArgsConstructor;
import org.example.shopping.repository.OrderRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.example.shopping.domain.ProductDomain;
import org.example.shopping.entity.ProductEntity;
import org.example.shopping.exception.ResourceNotFoundException;
import org.example.shopping.mapper.domainentity.ProductMapper;
import org.example.shopping.repository.ProductRepository;
import org.example.shopping.service.domain.ProductDomainService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Runs transactional product operations and maps persistent data into domain objects.
 *
 * @author dselent
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProductDomainServiceImpl implements ProductDomainService
{
    private final ProductRepository repository;
    private final OrderRepository orders;
    private final ProductMapper mapper;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public ProductDomain create(ProductDomain input)
    {
        ProductEntity entity = ProductEntity.builder()
                .name(input.getName())
                .price(input.getPrice())
                .build();

        ProductEntity savedProduct = repository.save(entity);

        return mapper.toDomain(savedProduct);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<ProductDomain> list()
    {
        List<ProductEntity> products = repository.findAll(Sort.by(ProductEntity.ProductColumns.ID));
        return mapper.toList(products);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ProductDomain get(long id)
    {
        ProductEntity product = find(id);
        return mapper.toDomain(product);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public ProductDomain update(long id, ProductDomain input)
    {
        ProductEntity entity = findForWrite(id);

        entity.setName(input.getName());
        entity.setPrice(input.getPrice());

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
        ProductEntity entity = findForWrite(id);

        if (orders.existsByItems_Product_Id(id))
        {
            throw new DataIntegrityViolationException("An active order references this product.");
        }

        repository.delete(entity);
    }

    private ProductEntity findForWrite(long id)
    {
        return repository.findProductById(id)
                .orElseThrow(() ->
                {
                    String message = String.format(
                            Locale.ROOT, ResourceNotFoundException.DEFAULT_MESSAGE_FORMAT, "Product", id);
                    return new ResourceNotFoundException(message, "Product", id);
                });
    }

    private ProductEntity find(long id)
    {
        return repository.findById(id)
                .orElseThrow(() ->
                {
                    String message = String.format(
                            Locale.ROOT, ResourceNotFoundException.DEFAULT_MESSAGE_FORMAT, "Product", id);
                    return new ResourceNotFoundException(message, "Product", id);
                });
    }
}
