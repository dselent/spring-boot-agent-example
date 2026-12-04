package org.example.shopping.dto.request.put;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import org.example.shopping.dto.jsonkeyconstants.ShoppingJsonKeys;
import java.math.BigDecimal;

/**
 * Carries the API fields for updating a product.
 *
 * @param id the existing resource ID, matching the path ID
 * @param name the catalog display name
 * @param price the nonnegative catalog unit price
 * @author dselent
 */
@Schema(description = "Product fields accepted on update.")
public record UpdateProductRequest(
        @JsonProperty(ShoppingJsonKeys.ID)
        @Schema(description = "Resource ID. Must match the path ID.", minimum = "1", example = "1")
        @NotNull @Positive Long id,

        @JsonProperty(ShoppingJsonKeys.NAME)
        @Schema(description = "Product name.", example = "Notebook")
        @NotBlank @Size(max = 100) String name,

        @JsonProperty(ShoppingJsonKeys.PRICE)
        @Schema(description = "Catalog unit price. Supports up to ten integer digits and two fractional digits.", example = "4.50")
        @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal price
) {}
