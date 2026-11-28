package com.patchradar.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.patchradar.common.api.ApiError;
import com.patchradar.common.api.ApiResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Optional API-key protection for mutating endpoints.
 *
 * <p>PatchRadar runs as a public analysis tool by default, so read endpoints
 * stay open. Operators that expose the API beyond localhost can set
 * {@code PATCHRADAR_API_KEY}; from that moment every {@code POST/PUT/PATCH/DELETE}
 * request must carry the matching {@code X-API-Key} header. The comparison is
 * constant time and the key never leaves the server.</p>
 */
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(ApiKeyAuthenticationFilter.class);

    private static final String HEADER = "X-API-Key";
    private static final Set<String> PROTECTED_METHODS =
            Set.of(HttpMethod.POST.name(), HttpMethod.PUT.name(),
                    HttpMethod.PATCH.name(), HttpMethod.DELETE.name());

    private final String expectedKey;
    private final ObjectMapper objectMapper;

    public ApiKeyAuthenticationFilter(String expectedKey, ObjectMapper objectMapper) {
        this.expectedKey = expectedKey == null ? "" : expectedKey.trim();
        this.objectMapper = objectMapper;
    }

    public boolean isEnabled() {
        return !expectedKey.isBlank();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (!isEnabled() || !PROTECTED_METHODS.contains(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        String provided = request.getHeader(HEADER);
        if (provided != null && constantTimeEquals(provided, expectedKey)) {
            filterChain.doFilter(request, response);
            return;
        }

        log.warn("Rejected {} {} without a valid {} header",
                request.getMethod(), request.getRequestURI(), HEADER);

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("WWW-Authenticate", "ApiKey");

        ApiResponse<Object> body = ApiResponse.failure(
                ApiError.of("UNAUTHORIZED", "A valid " + HEADER + " header is required for this endpoint"));
        objectMapper.writeValue(response.getWriter(), body);
    }

    private boolean constantTimeEquals(String provided, String expected) {
        return MessageDigest.isEqual(
                provided.getBytes(StandardCharsets.UTF_8),
                expected.getBytes(StandardCharsets.UTF_8));
    }
}
