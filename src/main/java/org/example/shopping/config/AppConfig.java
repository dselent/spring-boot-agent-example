package org.example.shopping.config;

import org.openapitools.jackson.nullable.JsonNullableJackson3Module;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.JacksonModule;

/**
 * Configures application-wide beans.
 *
 * @author dselent
 */
// Marks this class as a source of Spring bean definitions.
@Configuration(proxyBeanMethods = false)
// Properties that are not used in bean creation
// Properties that are used in bean creation are enabled in the
// respective config files in the config package
@EnableConfigurationProperties({
    // Add config property classes here as needed
})
public class AppConfig
{
    // So JsonNullable objects will deserialize correctly
    @Bean
    JacksonModule jsonNullableModule()
    {
        return new JsonNullableJackson3Module();
    }
}
