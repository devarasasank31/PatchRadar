package com.patchradar.probe;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import com.patchradar.exception.ErrorCode;
import com.patchradar.exception.NotFoundException;
import com.patchradar.exception.RateLimitExceededException;
import com.patchradar.exception.UpstreamServiceException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Test-only controller that exercises every branch of the central exception
 * handler. It is never part of the production application context.
 */
@RestController
@RequestMapping("/probe")
public class ProbeController {

    public record ProbeRequest(
            @NotBlank(message = "must not be blank") String name,
            @Email(message = "must be a valid email") String email,
            @Positive(message = "must be greater than zero") Integer count) {
    }

    @PostMapping("/validate")
    public ResponseEntity<String> validate(@Valid @RequestBody ProbeRequest request) {
        return ResponseEntity.ok("valid:" + request.name());
    }

    @GetMapping("/boom")
    public ResponseEntity<String> boom() {
        throw new IllegalStateException("internal stack detail that must never leak");
    }

    @GetMapping("/missing")
    public ResponseEntity<String> missing() {
        throw NotFoundException.of("Analysis", "42");
    }

    @GetMapping("/bad-parameter")
    public ResponseEntity<String> badParameter(@RequestParam("page") int page) {
        return ResponseEntity.ok("page=" + page);
    }

    @GetMapping("/rate-limited")
    public ResponseEntity<String> rateLimited() {
        throw new RateLimitExceededException("GitHub rate limit exhausted", 1_700_000_000L);
    }

    @GetMapping("/upstream-timeout")
    public ResponseEntity<String> upstreamTimeout() {
        throw new UpstreamServiceException("github", "GitHub did not respond in time",
                ErrorCode.UPSTREAM_TIMEOUT);
    }
}
