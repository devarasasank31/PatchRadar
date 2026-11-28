package com.patchradar.security;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Verifies the optional API-key gate: reads stay open, mutating requests are
 * rejected with a structured 401 unless the correct {@code X-API-Key} is sent.
 */
@SpringBootTest(properties = "patchradar.security.api-key=test-key-123")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiKeySecurityTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void readEndpointsRemainPublic() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)));
    }

    @Test
    void mutationWithoutApiKeyIsRejected() throws Exception {
        mockMvc.perform(post("/api/analyses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.error.code", is("UNAUTHORIZED")));
    }

    @Test
    void mutationWithWrongApiKeyIsRejected() throws Exception {
        mockMvc.perform(post("/api/analyses")
                        .header("X-API-Key", "wrong-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", "ApiKey"));
    }

    @Test
    void mutationWithValidApiKeyPassesTheGate() throws Exception {
        // The route does not exist yet, so a 404 proves authentication succeeded.
        mockMvc.perform(post("/api/analyses")
                        .header("X-API-Key", "test-key-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isNotFound());
    }
}
