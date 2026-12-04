package org.example.shopping.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import org.example.shopping.dto.jsonkeyconstants.ShoppingJsonKeys;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Returns a product to an API client.
 *
 * @param id        the generated product ID
 * @param name      the catalog display name
 * @param price     the current catalog unit price
 * @param createdAt the UTC creation time
 * @param updatedAt the UTC time of the last update, initialized at creation
 * @author dselent
 */
@Schema(description = "A product and its current catalog price.")
public record ProductResponse(
        @JsonProperty(ShoppingJsonKeys.ID)
        @Schema(description = "Product ID.", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
        Long id,

        @JsonProperty(ShoppingJsonKeys.NAME)
        @Schema(description = "Product name.", example = "Notebook", requiredMode = Schema.RequiredMode.REQUIRED)
        String name,

        @JsonProperty(ShoppingJsonKeys.PRICE)
        @Schema(description = "Current catalog unit price.", example = "4.50", requiredMode = Schema.RequiredMode.REQUIRED)
        BigDecimal price,

        @JsonProperty(ShoppingJsonKeys.CREATED_AT)
        @Schema(description = "UTC time the product was created.", example = "2026-01-15T10:30:00Z", requiredMode = Schema.RequiredMode.REQUIRED)
        Instant createdAt,

        @JsonProperty(ShoppingJsonKeys.UPDATED_AT)
        @Schema(description = "UTC time the product was last updated, or created if it has never been updated.", example = "2026-01-15T11:00:00Z", requiredMode = Schema.RequiredMode.REQUIRED)
        Instant updatedAt
)
{
}
