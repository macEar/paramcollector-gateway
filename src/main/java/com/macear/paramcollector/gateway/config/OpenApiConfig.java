package com.macear.paramcollector.gateway.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String API_TOKEN_SCHEME = "ApiTokenAuth";

    @Bean
    public OpenAPI paramCollectorOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("ParamCollector Gateway API")
                        .version("v1")
                        .description("Gateway API for collecting and querying parameter statistics"))
                .components(new Components()
                        .addSecuritySchemes(API_TOKEN_SCHEME,
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.APIKEY)
                                        .in(SecurityScheme.In.HEADER)
                                        .name("X-API-Token")))
                .addSecurityItem(new SecurityRequirement()
                        .addList(API_TOKEN_SCHEME));
    }
}
