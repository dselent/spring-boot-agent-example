package org.example.shopping.dto.request.post;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import org.example.shopping.dto.jsonkeyconstants.ShoppingJsonKeys;

/**
 * Carries the API fields for creating a user.
 *
 * @param name the display name
 * @param email the unique email address
 * @param disabled the requested flag, or {@code null} to default to false
 * @author dselent
 */
@Schema(description = "User fields accepted on create.")
public record CreateUserRequest(
        @JsonProperty(ShoppingJsonKeys.NAME)
        @Schema(description = "Display name.", example = "Ada Shopper")
        @NotBlank @Size(max = 100) String name,

        @JsonProperty(ShoppingJsonKeys.EMAIL)
        @Schema(description = "Unique email address.", example = "ada@example.com", format = "email")
        @NotBlank
        // Checks that the text has a valid email address format.
        @Email @Size(max = 254) String email,

        @JsonProperty(ShoppingJsonKeys.DISABLED)
        @Schema(types = {"boolean", "null"}, description = "Defaults to false when omitted or null.", example = "false")
        Boolean disabled
) {}
