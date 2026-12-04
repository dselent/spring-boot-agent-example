package org.example.shopping.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configures the default stateless filter chain to allow unauthenticated requests.
 *
 * @author dselent
 */
@Configuration
// Registers this bean or configuration only when the profile expression matches.
@Profile("!secure")
public class NoSecurityConfig
{
    /**
     * Builds a stateless filter chain for unauthenticated requests.
     *
     * @param http the Spring Security configuration builder
     * @return the configured filter chain
     * @throws Exception if the filter chain cannot be built
     */
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception
    {
        return http
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .build();
    }
}
