package org.example.shopping.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import org.example.shopping.dto.jsonkeyconstants.ShoppingJsonKeys;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Returns an order to an API client.
 *
 * @param id        the generated order ID
 * @param userId    the ID of the user who placed the order
 * @param createdAt the UTC creation time
 * @param updatedAt the UTC time of the last update, initialized at creation
 * @param items     the order lines in ascending line ID order
 * @param total     the sum of line quantities multiplied by their captured unit prices
 * @author dselent
 */
@Schema(description = "A purchase order with its line items and total.")
public record OrderResponse(
        @JsonProperty(ShoppingJsonKeys.ID)
        @Schema(description = "Order ID.", example = "10", requiredMode = Schema.RequiredMode.REQUIRED)
        Long id,

        @JsonProperty(ShoppingJsonKeys.USER_ID)
        @Schema(description = "ID of the user who placed the order.", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long userId,

        @JsonProperty(ShoppingJsonKeys.CREATED_AT)
        @Schema(description = "UTC time the order was created.", example = "2026-01-15T10:30:00Z", requiredMode = Schema.RequiredMode.REQUIRED)
        Instant createdAt,

        @JsonProperty(ShoppingJsonKeys.UPDATED_AT)
        @Schema(description = "UTC time the order was last updated, or created if it has never been updated.", example = "2026-01-15T11:00:00Z", requiredMode = Schema.RequiredMode.REQUIRED)
        Instant updatedAt,

        @JsonProperty(ShoppingJsonKeys.ITEMS)
        @Schema(description = "Order lines in ascending line ID order.", requiredMode = Schema.RequiredMode.REQUIRED)
        List<Item> items,

        @JsonProperty(ShoppingJsonKeys.TOTAL)
        @Schema(description = "Sum of line quantities multiplied by their captured unit prices.", example = "13.50", requiredMode = Schema.RequiredMode.REQUIRED)
        BigDecimal total
)
{
    /**
     * Represents a stored order line and its captured price.
     *
     * @param id        the generated order line ID
     * @param productId the purchased product ID
     * @param quantity  the number of units
     * @param unitPrice the unit price captured when the line was written
     * @param createdAt the UTC creation time of the line
     * @author dselent
     */
    @Schema(name = "OrderItemResponse", description = "A stored line item with its captured unit price.")
    public record Item(
            @JsonProperty(ShoppingJsonKeys.ID)
            @Schema(description = "Order line ID.", example = "11", requiredMode = Schema.RequiredMode.REQUIRED)
            Long id,

            @JsonProperty(ShoppingJsonKeys.PRODUCT_ID)
            @Schema(description = "ID of the purchased product.", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
            Long productId,

            @JsonProperty(ShoppingJsonKeys.QUANTITY)
            @Schema(description = "Number of units purchased on the line.", example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
            int quantity,

            @JsonProperty(ShoppingJsonKeys.UNIT_PRICE)
            @Schema(description = "Catalog unit price captured when the line was written.", example = "4.50", requiredMode = Schema.RequiredMode.REQUIRED)
            BigDecimal unitPrice,

            @JsonProperty(ShoppingJsonKeys.CREATED_AT)
            @Schema(description = "UTC time the order line was created.", example = "2026-01-15T11:00:00Z", requiredMode = Schema.RequiredMode.REQUIRED)
            Instant createdAt
    )
    {
    }
}
