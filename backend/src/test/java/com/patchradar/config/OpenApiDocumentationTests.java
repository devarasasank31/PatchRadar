package com.patchradar.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Guards the OpenAPI contract: the interactive documentation must stay
 * reachable and describe the API correctly.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OpenApiDocumentationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private org.springframework.context.ApplicationContext context;

    @Test
    void openApiDocumentIsServed() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title", is("PatchRadar API")))
                .andExpect(jsonPath("$.openapi").isString());
    }

    @Test
    void swaggerUiIsConfigured() {
        assertThat(context.getBeanNamesForType(io.swagger.v3.oas.models.OpenAPI.class))
                .isNotEmpty();
    }

    @Test
    void corsConfigurationIsRestrictive() {
        org.springframework.web.cors.CorsConfigurationSource source =
                context.getBean("corsConfigurationSource",
                        org.springframework.web.cors.CorsConfigurationSource.class);
        org.springframework.web.cors.CorsConfiguration config =
                source.getCorsConfiguration(
                        new org.springframework.mock.web.MockHttpServletRequest("OPTIONS", "/api/health"));

        assertThat(config).isNotNull();
        assertThat(config.getAllowedOrigins()).doesNotContain("*");
        assertThat(config.getAllowedOrigins()).contains("http://localhost:5173");
    }
}
