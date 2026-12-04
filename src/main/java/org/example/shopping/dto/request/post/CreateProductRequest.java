package org.example.shopping.dto.request.post;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import org.example.shopping.dto.jsonkeyconstants.ShoppingJsonKeys;
import java.math.BigDecimal;

/**
 * Carries the API fields for creating a product.
 *
 * @param name the catalog display name
 * @param price the nonnegative catalog unit price
 * @author dselent
 */
@Schema(description = "Product fields accepted on create.")
public record CreateProductRequest(
        @JsonProperty(ShoppingJsonKeys.NAME)
        @Schema(description = "Product name.", example = "Notebook")
        // Requires text with at least one non-whitespace character.
        @NotBlank
        // Constrains the length or element count to the configured bounds.
        @Size(max = 100) String name,

        @JsonProperty(ShoppingJsonKeys.PRICE)
        @Schema(description = "Catalog unit price. Supports up to ten integer digits and two fractional digits.", example = "4.50")
        @NotNull
        // Requires a numeric value greater than or equal to zero.
        @PositiveOrZero
        // Limits the number of integer and fractional digits.
        @Digits(integer = 10, fraction = 2) BigDecimal price
) {}
