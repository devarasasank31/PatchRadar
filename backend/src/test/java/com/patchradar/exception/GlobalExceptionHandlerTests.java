package com.patchradar.exception;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Covers the shared error contract: status codes, stable error codes, field
 * level validation messages and the guarantee that internal details never
 * reach the client.
 */
@WebMvcTest(controllers = com.patchradar.probe.ProbeController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class GlobalExceptionHandlerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void validBodyIsAccepted() throws Exception {
        mockMvc.perform(post("/probe/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("name", "radar", "email", "dev@example.com", "count", 3))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", is("valid:radar")));
    }

    @Test
    void invalidFieldsReturn400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/probe/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("name", "", "email", "not-an-email", "count", -1))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.error.code", is("VALIDATION_ERROR")))
                .andExpect(jsonPath("$.error.fieldErrors", hasSize(3)));
    }

    @Test
    void malformedJsonReturns400() throws Exception {
        mockMvc.perform(post("/probe/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ this is not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code", is("MALFORMED_REQUEST")));
    }

    @Test
    void unknownPathReturns404Envelope() throws Exception {
        mockMvc.perform(get("/no/such/route"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.error.code", is("RESOURCE_NOT_FOUND")));
    }

    @Test
    void unsupportedMethodReturns405() throws Exception {
        mockMvc.perform(get("/probe/validate"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.error.code", is("METHOD_NOT_ALLOWED")));
    }

    @Test
    void typeMismatchReturns400WithParameterName() throws Exception {
        mockMvc.perform(get("/probe/bad-parameter").param("page", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code", is("INVALID_PARAMETER")))
                .andExpect(jsonPath("$.error.fieldErrors[0].field", is("page")));
    }

    @Test
    void businessNotFoundReturns404() throws Exception {
        mockMvc.perform(get("/probe/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code", is("RESOURCE_NOT_FOUND")))
                .andExpect(jsonPath("$.error.message", is("Analysis '42' was not found")));
    }

    @Test
    void rateLimitReturns429() throws Exception {
        mockMvc.perform(get("/probe/rate-limited"))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.error.code", is("RATE_LIMITED")));
    }

    @Test
    void upstreamTimeoutReturns504() throws Exception {
        mockMvc.perform(get("/probe/upstream-timeout"))
                .andExpect(status().isGatewayTimeout())
                .andExpect(jsonPath("$.error.code", is("UPSTREAM_TIMEOUT")));
    }

    @Test
    void unexpectedExceptionDoesNotLeakInternals() throws Exception {
        mockMvc.perform(get("/probe/boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error.code", is("INTERNAL_ERROR")))
                .andExpect(jsonPath("$.error.message", is("An unexpected error occurred")))
                .andExpect(jsonPath("$.error.fieldErrors", empty()))
                .andExpect(jsonPath("$.error.message", not(org.hamcrest.Matchers.containsString("stack"))));
    }

    @Test
    void errorResponsesAlwaysCarryATimestamp() throws Exception {
        mockMvc.perform(get("/probe/missing"))
                .andExpect(jsonPath("$.error.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }
}
