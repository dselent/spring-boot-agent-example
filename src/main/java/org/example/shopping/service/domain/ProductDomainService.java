package org.example.shopping.service.domain;

import java.util.List;

import org.example.shopping.domain.ProductDomain;


/**
 * Defines reusable product operations that accept and return domain objects.
 *
 * @author dselent
 */
public interface ProductDomainService
{
    /**
     * Creates a product with its initial catalog price.
     *
     * @param input the values for the new product
     * @return the created product domain object
     */
    ProductDomain create(ProductDomain input);

    /**
     * Lists products in ascending ID order.
     *
     * @return the product domain objects, or an empty list
     */
    List<ProductDomain> list();

    /**
     * Finds a product by ID.
     *
     * @param id the product ID
     * @return the matching product domain object
     * @throws org.example.shopping.exception.ResourceNotFoundException if the product does not exist
     */
    ProductDomain get(long id);

    /**
     * Replaces the product name and catalog price. Existing order lines retain their captured prices.
     *
     * @param id    the product ID
     * @param input the replacement values
     * @return the updated product domain object
     * @throws org.example.shopping.exception.ResourceNotFoundException if the product does not exist
     */
    ProductDomain update(long id, ProductDomain input);

    /**
     * Soft-deletes a product that is absent from active order lines.
     *
     * @param id the product ID
     * @throws org.example.shopping.exception.ResourceNotFoundException if the product does not exist
     * @throws org.springframework.dao.DataIntegrityViolationException  if the product is referenced by an active order line
     */
    void delete(long id);
}
