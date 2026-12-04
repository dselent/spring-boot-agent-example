package org.example.shopping.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.headers.Header;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Configures the OpenAPI definition and profile-specific bearer authentication documentation.
 *
 * @author dselent
 */
@Configuration
public class OpenApiConfig
{
    private static final String BEARER_AUTH = "bearerAuth";

    /**
     * Creates the base OpenAPI definition.
     *
     * @return the API definition with title, version, and overview
     */
    @Bean
    OpenAPI shoppingOpenApi()
    {
        return new OpenAPI()
                .info(new Info()
                        .title("Shopping API")
                        .version("1.0")
                        .description("Manage users, products, and purchase orders. Each order item records "
                                + "the product's unit price when the order is written."));
    }

    /**
     * Documents JWT bearer authentication for the secure profile.
     *
     * @return a customizer that adds bearer authentication and the unauthorized response
     */
    @Bean
    @Profile("secure")
    OpenApiCustomizer shoppingBearerSecurity()
    {
        return api ->
        {
            if (api.getComponents() == null)
            {
                api.setComponents(new Components());
            }
            api.getComponents().addSecuritySchemes(BEARER_AUTH, new SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT"));
            api.addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH));
            for (PathItem path : api.getPaths().values())
            {
                for (Operation operation : path.readOperations())
                {
                    Header authenticateHeader = new Header().schema(new StringSchema());
                    ApiResponse unauthorized = new ApiResponse()
                            .description("A valid bearer token is required.")
                            .addHeaderObject("WWW-Authenticate", authenticateHeader);
                    operation.getResponses().addApiResponse("401", unauthorized);
                }
            }
        };
    }
}
