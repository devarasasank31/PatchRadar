package com.patchradar.common.web;

import com.patchradar.common.api.ApiResponse;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.boot.actuate.health.CompositeHealth;
import org.springframework.boot.actuate.health.HealthComponent;
import org.springframework.boot.actuate.health.HealthEndpoint;
import org.springframework.boot.actuate.health.Status;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Application level liveness/readiness endpoint used by the frontend,
 * Docker health checks and the CI pipeline.
 */
@RestController
@RequestMapping("/api")
public class HealthController {

    private static final String APPLICATION = "patchradar";

    private final HealthEndpoint healthEndpoint;
    private final Environment environment;

    public HealthController(Optional<HealthEndpoint> healthEndpoint, Environment environment) {
        this.healthEndpoint = healthEndpoint.orElse(null);
        this.environment = environment;
    }

    @GetMapping("/health")
    public ApiResponse<HealthStatus> health() {
        Map<String, String> components = new LinkedHashMap<>();
        Status status = Status.UP;

        if (healthEndpoint != null) {
            HealthComponent component = healthEndpoint.health();
            status = component.getStatus();
            if (component instanceof CompositeHealth composite) {
                composite.getComponents()
                        .forEach((name, nested) -> components.put(name, nested.getStatus().getCode()));
            } else if (component instanceof org.springframework.boot.actuate.health.Health health) {
                health.getDetails()
                        .forEach((name, value) -> components.put(name, String.valueOf(value)));
            }
        }
        components.put("application", status.getCode());

        return ApiResponse.ok(new HealthStatus(
                status.getCode(),
                APPLICATION,
                resolveVersion(),
                environment.getActiveProfiles().length == 0
                        ? "default"
                        : String.join(",", environment.getActiveProfiles()),
                components,
                Instant.now()));
    }

    private String resolveVersion() {
        String version = getClass().getPackage().getImplementationVersion();
        return version == null ? "dev" : version;
    }

    /**
     * Health snapshot exposed through {@code GET /api/health}.
     *
     * @param status overall status (UP / DOWN / DEGRADED)
     * @param application application identifier
     * @param version build version, {@code dev} when running from classes
     * @param profile active spring profile
     * @param components individual component statuses (db, diskSpace, ...)
     * @param timestamp server time of the check
     */
    public record HealthStatus(String status,
                               String application,
                               String version,
                               String profile,
                               Map<String, String> components,
                               Instant timestamp) {
    }
}
