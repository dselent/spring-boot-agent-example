package org.example.shopping.service.application;

import java.util.List;

import org.example.shopping.dto.request.post.CreateProductRequest;
import org.example.shopping.dto.request.put.UpdateProductRequest;
import org.example.shopping.dto.response.ProductResponse;


/**
 * Defines the product operations exposed to controllers and returns API response DTOs.
 *
 * @author dselent
 */
public interface ProductService
{
    /**
     * Creates a product with its initial catalog price.
     *
     * @param request the values for the new product
     * @return the created product response DTO
     */
    ProductResponse create(CreateProductRequest request);

    /**
     * Lists products in ascending ID order.
     *
     * @return the product response DTOs, or an empty list
     */
    List<ProductResponse> list();

    /**
     * Finds a product by ID.
     *
     * @param id the product ID
     * @return the matching product response DTO
     * @throws org.example.shopping.exception.ResourceNotFoundException if the product does not exist
     */
    ProductResponse get(long id);

    /**
     * Replaces the product name and catalog price. Existing order lines retain their captured prices.
     *
     * @param id      the product ID
     * @param request the replacement values
     * @return the updated product response DTO
     * @throws org.example.shopping.exception.ResourceNotFoundException if the product does not exist
     */
    ProductResponse update(long id, UpdateProductRequest request);

    /**
     * Soft-deletes a product that is absent from active order lines.
     *
     * @param id the product ID
     * @throws org.example.shopping.exception.ResourceNotFoundException if the product does not exist
     * @throws org.springframework.dao.DataIntegrityViolationException  if the product is referenced by an active order line
     */
    void delete(long id);
}
