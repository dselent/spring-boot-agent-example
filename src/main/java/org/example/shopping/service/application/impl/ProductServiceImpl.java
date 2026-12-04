package org.example.shopping.service.application.impl;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.example.shopping.domain.ProductDomain;
import org.example.shopping.dto.request.post.CreateProductRequest;
import org.example.shopping.dto.request.put.UpdateProductRequest;
import org.example.shopping.dto.response.ProductResponse;
import org.example.shopping.mapper.dtodomain.ProductRequestMapper;
import org.example.shopping.mapper.dtodomain.ProductResponseMapper;
import org.example.shopping.service.application.ProductService;
import org.example.shopping.service.domain.ProductDomainService;
import org.springframework.stereotype.Service;

/**
 * Delegates product operations to the domain service and uses MapStruct to convert API DTOs.
 *
 * @author dselent
 */
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService
{
    private final ProductDomainService domainService;
    private final ProductRequestMapper requestMapper;
    private final ProductResponseMapper responseMapper;

    /**
     * {@inheritDoc}
     */
    @Override
    public ProductResponse create(CreateProductRequest request)
    {
        ProductDomain input = requestMapper.toDomain(request);
        ProductDomain createdProduct = domainService.create(input);
        return responseMapper.toResponseDto(createdProduct);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<ProductResponse> list()
    {
        List<ProductDomain> products = domainService.list();
        return responseMapper.toList(products);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ProductResponse get(long id)
    {
        ProductDomain product = domainService.get(id);
        return responseMapper.toResponseDto(product);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ProductResponse update(long id, UpdateProductRequest request)
    {
        ProductDomain input = requestMapper.toDomain(request);
        ProductDomain updatedProduct = domainService.update(id, input);
        return responseMapper.toResponseDto(updatedProduct);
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
