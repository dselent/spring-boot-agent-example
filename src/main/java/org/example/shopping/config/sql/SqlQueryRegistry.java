package org.example.shopping.config.sql;


import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.example.shopping.config.properties.SqlQueryConfigProperties;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/**
 * Loads named classpath SQL resources at startup and exposes the resolved statements.
 *
 * @author dselent
 */
// Makes this class eligible for registration by Spring component scanning.
@Component
public class SqlQueryRegistry
{
    private final Map<String, String> queries;

    /**
     * Loads named resources and resolves SQL property placeholders.
     *
     * @param environment the environment used to resolve placeholders
     * @param properties  the logical query names and resource paths
     * @throws IllegalStateException    if a SQL resource cannot be read
     * @throws IllegalArgumentException if a placeholder cannot be resolved
     */
    public SqlQueryRegistry(Environment environment, SqlQueryConfigProperties properties)
    {
        Map<String, String> loaded = new HashMap<>();
        properties.queries().forEach((name, path) -> loaded.put(name, load(environment, path)));
        queries = Map.copyOf(loaded);
    }

    /**
     * Retrieves the SQL text by logical query name.
     *
     * @param name the configured query name
     * @return the resolved SQL text
     * @throws IllegalArgumentException if the query name is unregistered
     */
    public String get(String name)
    {
        String sql = queries.get(name);

        if (sql == null)
        {
            throw new IllegalArgumentException("No SQL query registered with name: " + name);
        }

        return sql;
    }

    private String load(Environment environment, String path)
    {
        try
        {
            String sql = new ClassPathResource(path).getContentAsString(StandardCharsets.UTF_8);
            return environment.resolveRequiredPlaceholders(sql);
        }
        catch (IOException e)
        {
            throw new IllegalStateException("Failed to load SQL resource: " + path, e);
        }
    }
}
