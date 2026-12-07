
package Swagger.SwaggerUI.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {

        // her to create the Basic Authentication security scheme
        SecurityScheme basicAuth = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("basic");

        // then  add the security scheme to OpenAPI components
        Components components = new Components()
                .addSecuritySchemes("basicAuth", basicAuth);

        // apply Basic Authentication to API operations
        SecurityRequirement securityRequirement = new SecurityRequirement()
                .addList("basicAuth");

        // return the OpenAPI configuration
        return new OpenAPI()
                .components(components)
                .addSecurityItem(securityRequirement);
    }
}
