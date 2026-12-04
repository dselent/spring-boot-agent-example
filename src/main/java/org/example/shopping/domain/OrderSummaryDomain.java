package org.example.shopping.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Represents a stored order summary in the domain layer.
 *
 * @author dselent
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderSummaryDomain
{
    private long id;
    private long userId;

    /**
     * The number of order lines.
     */
    private long itemCount;

    /**
     * The sum of line quantities multiplied by their captured unit prices.
     */
    private BigDecimal total;
}
