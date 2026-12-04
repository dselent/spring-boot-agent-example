package org.example.shopping;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Bootstraps the shopping API and its Spring configuration.
 *
 * @author dselent
 */
// Enables Spring Boot auto-configuration, component scanning, and application configuration.
@SpringBootApplication
// Scans for classes that bind groups of external configuration properties.
@ConfigurationPropertiesScan
public class ShoppingApplication
{
    /**
     * Starts the Spring Boot application.
     *
     * @param args the arguments passed to Spring Boot
     */
    public static void main(String[] args)
    {
        SpringApplication.run(ShoppingApplication.class, args);
    }
}
