package org.example.shopping.config.properties;


import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Binds the classpath SQL resources configured under {@code app.sql}.
 *
 * @param queries the map from logical query names to classpath resource paths
 * @author dselent
 */
// Binds external configuration under the given prefix to this type.
@ConfigurationProperties("app.sql")
public record SqlQueryConfigProperties(Map<String, String> queries) {}
