package com.patchradar.github;

import com.patchradar.common.api.ApiError;
import com.patchradar.common.api.ApiResponse;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * GitHub API client using JDK HttpClient.
 *
 * <p>All requests map errors to {@link ApiResponse#failure(ApiError)} so the
 * caller always receives the uniform envelope.</p>
 */
@Component
public class GitHubClient {

    private static final Logger log = LoggerFactory.getLogger(GitHubClient.class);

    private final HttpClient httpClient;
    private final String apiBaseUrl;
    private final String rawBaseUrl;
    private final String archiveBaseUrl;
    private final String token;

    public GitHubClient(
            @Value("${patchradar.github.api-base-url:https://api.github.com}") String apiBaseUrl,
            @Value("${patchradar.github.raw-base-url:https://raw.githubusercontent.com}") String rawBaseUrl,
            @Value("${patchradar.github.archive-base-url:https://codeload.github.com}") String archiveBaseUrl,
            @Value("${patchradar.github.token:}") String token) {
        this.apiBaseUrl = apiBaseUrl;
        this.rawBaseUrl = rawBaseUrl;
        this.archiveBaseUrl = archiveBaseUrl;
        this.token = token;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(10_000))
                .build();
    }

    /** Build a GET request with optional Authorization header. */
    private HttpRequest buildGetRequest(String endpoint) {
        URI uri = URI.create(apiBaseUrl + endpoint);
        var builder = HttpRequest.newBuilder().uri(uri).GET();
        if (StringUtils.hasText(token)) {
            builder.header("Authorization", "token " + token);
        }
        return builder.build();
    }

    /** Perform a GET request and return the response body, or null on failure. */
    private String performGetBody(String endpoint) {
        try {
            HttpRequest request = buildGetRequest(endpoint);
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();
            log.debug("GET {} -> {} (body length: {})", endpoint, status, response.body().length());
            // Store the status for callers to check
            // HTTP 200 = success, 404 = not found, 429 = rate limited
            if (status == 200) {
                return response.body();
            }
            if (status == 404) {
                return null; // Not found
            }
            if (status == 429) {
                return null; // Rate limited - caller can retry
            }
            // Other error
            return null;
        } catch (IOException | InterruptedException e) {
            log.warn("IO error calling GitHub API {}", endpoint, e);
            return null;
        }
    }

    /** Fetch repository metadata by owner/name. */
    public ApiResponse<RepositoryMetadata> fetchRepository(String owner, String repo) {
        String body = performGetBody("/repos/" + owner + "/" + repo);
        if (body != null) {
            return ApiResponse.ok(new RepositoryMetadata(body));
        }
        return ApiResponse.failure(ApiError.of("RESOURCE_NOT_FOUND", "Repository not found"));
    }

    /** Fetch pull request metadata. */
    public ApiResponse<PullRequestMetadata> fetchPullRequest(String owner, String repo, int number) {
        String body = performGetBody("/repos/" + owner + "/" + repo + "/pulls/" + number);
        if (body != null) {
            return ApiResponse.ok(new PullRequestMetadata(body, number));
        }
        return ApiResponse.failure(ApiError.of("RESOURCE_NOT_FOUND", "Pull request not found"));
    }

    /** Fetch the diff/patch for a pull request. */
    public ApiResponse<String> fetchPatch(String owner, String repo, int number) {
        String body = performGetBody("/repos/" + owner + "/" + repo + "/pull/" + number + ".patch");
        if (body != null) {
            return ApiResponse.ok(body);
        }
        return ApiResponse.failure(ApiError.of("RESOURCE_NOT_FOUND", "Patch not available"));
    }

    /** Fetch the list of changed file names for a pull request. */
    public ApiResponse<List<String>> fetchChangedFileNames(String owner, String repo, int number) {
        String body = performGetBody("/repos/" + owner + "/" + repo + "/pulls/" + number + "/files");
        if (body != null) {
            List<String> names = new ArrayList<>();
            String[] lines = body.split("\\r?\\n");
            for (String line : lines) {
                if (line.contains("\"filename\":")) {
                    int start = line.indexOf("\":\"") + 5;
                    int end = line.indexOf("\"", start);
                    if (end > start) {
                        names.add(line.substring(start, end));
                    }
                }
            }
            return ApiResponse.ok(names);
        }
        return ApiResponse.failure(ApiError.of("UPSTREAM_ERROR", "Failed to fetch changed files"));
    }

    /** Fetch comment bodies for a pull request. */
    public ApiResponse<List<String>> fetchCommentBodies(String owner, String repo, int number) {
        String body = performGetBody("/repos/" + owner + "/" + repo + "/pulls/" + number + "/comments");
        if (body != null) {
            List<String> bodies = new ArrayList<>();
            String[] lines = body.split("\\r?\\n");
            for (String line : lines) {
                if (line.contains("\"body\":")) {
                    int start = line.indexOf("\":\"") + 5;
                    int end = line.indexOf("\"", start);
                    if (end > start) {
                        bodies.add(line.substring(start, end));
                    }
                }
            }
            return ApiResponse.ok(bodies);
        }
        return ApiResponse.failure(ApiError.of("UPSTREAM_ERROR", "Failed to fetch comments"));
    }

    /** Fetch review logins requested for a pull request. */
    public ApiResponse<List<String>> fetchReviewRequestedLogins(String owner, String repo, int number) {
        String body = performGetBody("/repos/" + owner + "/" + repo + "/pulls/" + number + "/requested_reviewers");
        if (body != null) {
            List<String> logins = new ArrayList<>();
            String[] lines = body.split("\\r?\\n");
            for (String line : lines) {
                if (line.contains("\"login\":")) {
                    int start = line.indexOf("\":\"") + 5;
                    int end = line.indexOf("\"", start);
                    if (end > start) {
                        logins.add(line.substring(start, end));
                    }
                }
            }
            return ApiResponse.ok(logins);
        }
        return ApiResponse.failure(ApiError.of("UPSTREAM_ERROR", "Failed to fetch review requests"));
    }

    /** Fetch archive (simplified). */
    public ApiResponse<String> fetchArchive(String owner, String repo, String ref) {
        String body = performGetBody("/repos/" + owner + "/" + repo + "/tarball/" + ref);
        if (body != null) {
            return ApiResponse.ok(body);
        }
        return ApiResponse.failure(ApiError.of("RESOURCE_NOT_FOUND", "Archive not available"));
    }

    /** Minimal metadata classes. */
    public static class RepositoryMetadata {
        private final String fullName;
        private final String htmlUrl;
        private final String defaultBranch;
        private final String language;

        public RepositoryMetadata(String body) {
            this.fullName = extract(body, "full_name");
            this.htmlUrl = extract(body, "html_url");
            this.defaultBranch = extract(body, "default_branch");
            this.language = extract(body, "language");
        }

        public String getFullName() { return fullName; }
        public String getHtmlUrl() { return htmlUrl; }
        public String getDefaultBranch() { return defaultBranch; }
        public String getLanguage() { return language; }

        @Override
        public String toString() {
            return "RepositoryMetadata{fullName='" + fullName + "'}";
        }
    }

    public static class PullRequestMetadata {
        private final int number;
        private final String title;
        private final String authorLogin;
        private final String baseRef;
        private final String headRef;
        private final String baseSha;
        private final String headSha;

        public PullRequestMetadata(String body, int number) {
            this.number = number;
            this.title = extract(body, "title");
            this.authorLogin = extract(body, "user.login");
            this.baseRef = extract(body, "base.ref");
            this.headRef = extract(body, "head.ref");
            this.baseSha = extract(body, "base.sha");
            this.headSha = extract(body, "head.sha");
        }

        public int getNumber() { return number; }
        public String getTitle() { return title; }
        public String getAuthorLogin() { return authorLogin; }
        public String getBaseRef() { return baseRef; }
        public String getHeadRef() { return headRef; }
        public String getBaseSha() { return baseSha; }
        public String getHeadSha() { return headSha; }

        @Override
        public String toString() {
            return "PullRequestMetadata{number=" + number + ", title='" + title + "'}";
        }
    }

    // ---- Low-level helpers -------------------------------------------

    private static String extract(String json, String key) {
        String pattern = "\"" + key + "\":";
        int idx = json.indexOf(pattern);
        if (idx < 0) return null;
        int start = idx + pattern.length();
        int end = json.indexOf(",", start);
        if (end < 0) end = json.indexOf("}", start);
        return end > start ? json.substring(start, end).trim() : null;
    }
}