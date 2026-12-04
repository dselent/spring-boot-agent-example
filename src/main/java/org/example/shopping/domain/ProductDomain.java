package org.example.shopping.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Represents product data for domain operations.
 *
 * @author dselent
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDomain
{
    private Long id;
    private String name;
    private BigDecimal price;
    private Instant createdAt;
    private Instant updatedAt;
}
