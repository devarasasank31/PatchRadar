package com.patchradar.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI/Swagger documentation exposed at {@code /v3/api-docs} with the
 * interactive UI at {@code /swagger-ui.html}.
 */
@Configuration
public class OpenApiConfig {

    @Value("${patchradar.docs.server-url}")
    private String serverUrl;

    @Bean
    public OpenAPI patchRadarOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("PatchRadar API")
                        .description("""
                                REST API of the PatchRadar pull request risk analyser.

                                The API exposes deterministic analysis results: changed files,
                                dependency graphs, impact findings, risk factors and test
                                recommendations. Optional AI summaries are clearly marked with
                                `aiStatus` and are never mixed into deterministic findings.
                                """)
                        .version("v1")
                        .license(new License().name("MIT").url("https://github.com/devarasasank31/PatchRadar")))
                .servers(List.of(new Server().url(serverUrl).description("Configured server")));
    }
}
