package com.patchradar.common.logging;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RequestCorrelationFilterTests {

    private static final String UUID_REGEX =
            "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void generatesARequestIdWhenTheClientDoesNotSendOne() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andReturn();

        String requestId = result.getResponse().getHeader(RequestCorrelationFilter.HEADER);
        org.assertj.core.api.Assertions.assertThat(requestId).matches(UUID_REGEX);
    }

    @Test
    void echoesASafeClientSuppliedRequestId() throws Exception {
        mockMvc.perform(get("/api/health").header(RequestCorrelationFilter.HEADER, "build-42.7"))
                .andExpect(status().isOk())
                .andExpect(header().string(RequestCorrelationFilter.HEADER, "build-42.7"));
    }

    @Test
    void replacesAnUnsafeClientSuppliedRequestId() throws Exception {
        String hostile = "evil id%0AInjected-Header";
        MvcResult result = mockMvc.perform(get("/api/health").header(RequestCorrelationFilter.HEADER, hostile))
                .andExpect(status().isOk())
                .andReturn();

        String requestId = result.getResponse().getHeader(RequestCorrelationFilter.HEADER);
        org.assertj.core.api.Assertions.assertThat(requestId)
                .isNotEqualTo(hostile)
                .matches(UUID_REGEX);
    }

    @Test
    void healthPayloadStillReportsUp() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(header().exists(RequestCorrelationFilter.HEADER))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .jsonPath("$.data.status", is("UP")));
    }
}
