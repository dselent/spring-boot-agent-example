package org.example.shopping.dto.request.put;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import org.example.shopping.dto.jsonkeyconstants.ShoppingJsonKeys;

/**
 * Carries the API fields for updating a user.
 *
 * @param id the existing resource ID, matching the path ID
 * @param name the display name
 * @param email the unique email address
 * @param disabled the requested flag, or {@code null} to preserve the stored flag
 * @author dselent
 */
@Schema(description = "User fields accepted on update.")
public record UpdateUserRequest(
        @JsonProperty(ShoppingJsonKeys.ID)
        @Schema(description = "Resource ID. Must match the path ID.", minimum = "1", example = "1")
        @NotNull @Positive Long id,

        @JsonProperty(ShoppingJsonKeys.NAME)
        @Schema(description = "Display name.", example = "Ada Shopper")
        @NotBlank @Size(max = 100) String name,

        @JsonProperty(ShoppingJsonKeys.EMAIL)
        @Schema(description = "Unique email address.", example = "ada@example.com", format = "email")
        @NotBlank @Email @Size(max = 254) String email,

        @JsonProperty(ShoppingJsonKeys.DISABLED)
        @Schema(types = {"boolean", "null"}, description = "Omit or send null to keep the stored value.", example = "false")
        Boolean disabled
) {}
