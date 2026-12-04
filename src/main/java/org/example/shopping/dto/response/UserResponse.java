package org.example.shopping.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import org.example.shopping.dto.jsonkeyconstants.ShoppingJsonKeys;

import java.time.Instant;

/**
 * Returns a user to an API client.
 *
 * @param id        the generated user ID
 * @param name      the display name
 * @param email     the unique email address
 * @param disabled  whether the user is marked disabled
 * @param createdAt the UTC creation time
 * @param updatedAt the UTC time of the last update, initialized at creation
 * @author dselent
 */
@Schema(description = "A stored shopping user.")
public record UserResponse(
        @JsonProperty(ShoppingJsonKeys.ID)
        @Schema(description = "User ID.", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long id,

        @JsonProperty(ShoppingJsonKeys.NAME)
        @Schema(description = "Display name.", example = "Ada Shopper", requiredMode = Schema.RequiredMode.REQUIRED)
        String name,

        @JsonProperty(ShoppingJsonKeys.EMAIL)
        @Schema(description = "Unique email address.", example = "ada@example.com", format = "email", requiredMode = Schema.RequiredMode.REQUIRED)
        String email,

        @JsonProperty(ShoppingJsonKeys.DISABLED)
        @Schema(description = "Stored disabled flag.", example = "false", requiredMode = Schema.RequiredMode.REQUIRED)
        boolean disabled,

        @JsonProperty(ShoppingJsonKeys.CREATED_AT)
        @Schema(description = "UTC time the user was created.", example = "2026-01-15T10:30:00Z", requiredMode = Schema.RequiredMode.REQUIRED)
        Instant createdAt,

        @JsonProperty(ShoppingJsonKeys.UPDATED_AT)
        @Schema(description = "UTC time the user was last updated, or created if it has never been updated.", example = "2026-01-15T11:00:00Z", requiredMode = Schema.RequiredMode.REQUIRED)
        Instant updatedAt
)
{
}
