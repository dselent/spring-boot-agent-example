package org.example.shopping.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Configures JWT bearer authentication and method-level authorization for the secure profile.
 *
 * @author dselent
 */
@Configuration
@Profile("secure")
// Enables Spring Security method authorization, including pre-authorization checks.
@EnableMethodSecurity
public class SecurityConfig
{


    /**
     * Configures the application security filter chain for the secure profile.
     *
     * <p>The chain is stateless, disables CSRF, and enables Spring Security's default CORS integration.
     * It permits the configured health, actuator, public, and documentation paths and requires
     * a valid bearer token elsewhere.</p>
     *
     * @param http the {@link HttpSecurity} builder used to configure web security
     * @return the configured {@link SecurityFilterChain}
     * @throws Exception if the security filter chain cannot be built
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception
    {
        http
                // Stateless REST API using bearer tokens, not browser sessions.
                .csrf(AbstractHttpConfigurer::disable)

                // Uses your separate CorsConfigurationSource bean.
                .cors(Customizer.withDefaults())

                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/health",
                                "/actuator/health",
                                "/actuator/info",
                                "/public/**",

                                // Optional: keep Swagger public. Remove these if Swagger should require auth.
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()

                        // Everything else requires a valid JWT.
                        .anyRequest().authenticated()
                )

                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                );

        return http.build();
    }

    /**
     * Creates a JWT decoder that validates tokens against the configured issuer
     * and accepted audiences.
     *
     * <p>The decoder is configured from the issuer URI and validates each token
     * using Spring Security's default issuer validation along with a custom
     * audience validator. The accepted audiences are read from a comma-separated
     * application property.</p>
     *
     * @param issuerUri         the expected JWT issuer URI
     * @param audiencesProperty comma-separated list of accepted JWT audience values
     * @return a configured {@link JwtDecoder} for validating incoming bearer tokens
     */
    @Bean
    public JwtDecoder jwtDecoder(
            // Injects the value of the referenced Spring configuration property.
            @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}") String issuerUri,
            @Value("${spring.security.oauth2.resourceserver.jwt.audiences}") String audiencesProperty
    )
    {
        List<String> allowedAudiences = Arrays.stream(audiencesProperty.split(","))
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .toList();

        NimbusJwtDecoder jwtDecoder = NimbusJwtDecoder
                .withIssuerLocation(issuerUri)
                .build();

        OAuth2TokenValidator<Jwt> withIssuer = JwtValidators.createDefaultWithIssuer(issuerUri);
        OAuth2TokenValidator<Jwt> withAudience = new AudienceValidator(allowedAudiences);
        OAuth2TokenValidator<Jwt> validator = new DelegatingOAuth2TokenValidator<>(withIssuer, withAudience);

        jwtDecoder.setJwtValidator(validator);

        return jwtDecoder;
    }

    /**
     * Converts JWT claims into Spring Security authorities.
     * <p>
     * By default, Spring maps scope/scp claims to SCOPE_* authorities.
     * This also maps Microsoft Entra app roles from "roles" to ROLE_*.
     *
     * @return the converter that maps JWT scopes and roles to authorities
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter()
    {
        JwtGrantedAuthoritiesConverter scopeAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt ->
        {

            Collection<GrantedAuthority> scopeAuthorities = scopeAuthoritiesConverter.convert(jwt);

            Collection<GrantedAuthority> authorities = new ArrayList<>(scopeAuthorities);

            List<String> roles = jwt.getClaimAsStringList("roles");

            if (roles != null)
            {
                for (String role : roles)
                {
                    if (role == null || role.isBlank())
                    {
                        continue;
                    }

                    String authorityName = role.startsWith("ROLE_") ? role : "ROLE_" + role;
                    authorities.add(new SimpleGrantedAuthority(authorityName));
                }
            }

            return authorities;
        });

        return converter;
    }

    /**
     * Validates that incoming JWTs contain one of the configured accepted audiences.
     *
     * @param allowedAudiences the audience values accepted by this API
     * @author dselent
     */
    private record AudienceValidator(List<String> allowedAudiences) implements OAuth2TokenValidator<Jwt>
    {
        /**
         * Validates the audience claim of the provided JWT.
         *
         * <p>Validation succeeds when the token contains at least one audience value
         * that matches the configured accepted audiences. Validation fails when no
         * accepted audiences are configured or when the token audience does not match
         * this API.</p>
         *
         * @param jwt the JWT to validate
         * @return the validation result indicating success or an invalid token error
         */
        // Asks the compiler to verify that this method overrides or implements an inherited method.
        @Override
        public OAuth2TokenValidatorResult validate(Jwt jwt)
        {
            if (allowedAudiences == null || allowedAudiences.isEmpty())
            {
                return OAuth2TokenValidatorResult.failure(new OAuth2Error(
                        OAuth2ErrorCodes.INVALID_TOKEN,
                        "No accepted JWT audience is configured.",
                        null
                ));
            }

            List<String> tokenAudiences = jwt.getAudience();

            boolean accepted = tokenAudiences != null && tokenAudiences.stream().anyMatch(allowedAudiences::contains);

            if (accepted)
            {
                return OAuth2TokenValidatorResult.success();
            }

            return OAuth2TokenValidatorResult.failure(new OAuth2Error(
                    OAuth2ErrorCodes.INVALID_TOKEN,
                    "The JWT audience is not accepted by this API.",
                    null
            ));
        }
    }
}
