package org.example.shopping.dto.request.post;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.example.shopping.dto.jsonkeyconstants.ShoppingJsonKeys;
import org.example.shopping.dto.request.OrderItemRequest;
import java.util.List;

/**
 * Carries the API fields for creating an order.
 *
 * @param userId the ID of the existing user
 * @param items the products and quantities to purchase
 * @author dselent
 */
@Schema(description = "An order to create.")
public record CreateOrderRequest(
        @JsonProperty(ShoppingJsonKeys.USER_ID)
        @Schema(description = "ID of the existing user.", minimum = "1", example = "1")
        @NotNull @Positive Long userId,

        @JsonProperty(ShoppingJsonKeys.ITEMS)
        @ArraySchema(minItems = 1, arraySchema = @Schema(description = "One or more order lines."))
        // Requires a value that is both non-null and nonempty.
        @NotEmpty List<@NotNull @Valid OrderItemRequest> items
) {}
