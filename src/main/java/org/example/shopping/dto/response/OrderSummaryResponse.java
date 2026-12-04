package org.example.shopping.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import org.example.shopping.dto.jsonkeyconstants.ShoppingJsonKeys;

import java.math.BigDecimal;

/**
 * Returns an order summary to an API client.
 *
 * @param id        the order ID
 * @param userId    the ID of the user who placed the order
 * @param itemCount the number of order lines
 * @param total     the sum of line quantities multiplied by their captured unit prices
 * @author dselent
 */
@Schema(description = "An order summary returned when filtering orders by user ID.")
public record OrderSummaryResponse(
        @JsonProperty(ShoppingJsonKeys.ID)
        @Schema(description = "Order ID.", example = "10", requiredMode = Schema.RequiredMode.REQUIRED)
        long id,

        @JsonProperty(ShoppingJsonKeys.USER_ID)
        @Schema(description = "ID of the user who placed the order.", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        long userId,

        @JsonProperty(ShoppingJsonKeys.ITEM_COUNT)
        @Schema(description = "Number of order lines, regardless of the quantity on each line.", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        long itemCount,

        @JsonProperty(ShoppingJsonKeys.TOTAL)
        @Schema(description = "Sum of line quantities multiplied by their captured unit prices.", example = "13.50", requiredMode = Schema.RequiredMode.REQUIRED)
        BigDecimal total
)
{
}
