package org.example.shopping.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Represents user data for domain operations.
 *
 * @author dselent
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDomain
{
    private Long id;
    private String name;
    private String email;
    /**
     * The requested or stored disabled flag. A null input defaults to false on create
     * and preserves the current value on update.
     */
    private Boolean disabled;
    private Instant createdAt;
    private Instant updatedAt;
}
