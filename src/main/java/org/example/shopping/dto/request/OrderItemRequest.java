package org.example.shopping.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.example.shopping.dto.jsonkeyconstants.ShoppingJsonKeys;

/**
 * Identifies the product and quantity to purchase.
 *
 * @param productId the ID of the existing product
 * @param quantity the positive number of units to purchase
 * @author dselent
 */
@Schema(name = "OrderItemRequest", description = "A product and quantity to purchase.")
public record OrderItemRequest(
        // Sets the JSON property name Jackson uses for this value.
        @JsonProperty(ShoppingJsonKeys.PRODUCT_ID)
        @Schema(description = "ID of an existing product.", minimum = "1", example = "2")
        // Requires a non-null value.
        @NotNull @Positive Long productId,

        @JsonProperty(ShoppingJsonKeys.QUANTITY)
        @Schema(description = "Number of units to purchase.", minimum = "1", example = "3",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @Positive int quantity
) {}
