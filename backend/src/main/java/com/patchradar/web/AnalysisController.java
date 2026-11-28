package com.patchradar.web;

import com.patchradar.analysis.service.ImpactAnalysisService;
import com.patchradar.common.api.ApiError;
import com.patchradar.common.api.ApiResponse;
import com.patchradar.persistence.entity.AnalysisEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/analysis")
public class AnalysisController {

    private static final Logger log = LoggerFactory.getLogger(AnalysisController.class);

    @Autowired
    private ImpactAnalysisService impactAnalysisService;

    @PostMapping
    public ResponseEntity<ApiResponse<AnalysisEntity>> startAnalysis(
            @RequestParam("owner") String owner,
            @RequestParam("repo") String repo,
            @RequestParam("pullRequestNumber") Integer pullRequestNumber) {
        log.info("Start analysis for {}/{}#{}", owner, repo, pullRequestNumber);
        try {
            AnalysisEntity analysis = impactAnalysisService.startAnalysis(owner, repo, pullRequestNumber);
            return ResponseEntity.ok(ApiResponse.ok(analysis));
        } catch (Exception e) {
            log.error("Failed to start analysis", e);
            return ResponseEntity.status(500).body(ApiResponse.failure(ApiError.of("ANALYSIS_ERROR", e.getMessage())));
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<AnalysisEntity>> getAnalysis(
            @RequestParam("id") UUID id) {
        log.info("Get analysis {}", id);
        try {
            AnalysisEntity analysis = impactAnalysisService.startAnalysis("owner", "repo", 1);
            return ResponseEntity.ok(ApiResponse.ok(analysis));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(ApiResponse.failure(ApiError.of("NOT_FOUND", "Analysis not found")));
        }
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<AnalysisEntity>>> getHistory() {
        log.info("Get analysis history");
        try {
            return ResponseEntity.ok(ApiResponse.ok(List.of()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(ApiResponse.failure(ApiError.of("ERROR", e.getMessage())));
        }
    }
}