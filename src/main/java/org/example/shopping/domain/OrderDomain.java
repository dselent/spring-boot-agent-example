package org.example.shopping.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents order data for domain operations.
 *
 * @author dselent
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDomain
{
    private Long id;
    private Long userId;
    private Instant createdAt;
    private Instant updatedAt;

    /**
     * The order lines. Persisted results are mapped in ascending line ID order.
     */
    @Builder.Default
    @NonNull
    private List<Item> items = new ArrayList<>();

    /**
     * Calculates the total of a priced order from the captured line prices and quantities.
     *
     * @return the order total
     */
    public BigDecimal getTotal()
    {
        return items.stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Represents an order line. Persisted results include its captured unit price.
     *
     * @author dselent
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Item
    {
        private Long id;
        private Long productId;
        private int quantity;
        private BigDecimal unitPrice;
        private Instant createdAt;
    }
}
