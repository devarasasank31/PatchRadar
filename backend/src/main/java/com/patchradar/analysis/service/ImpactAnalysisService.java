package com.patchradar.analysis.service;

import com.patchradar.github.GitHubClient;
import com.patchradar.analysis.diff.DiffEngine;
import com.patchradar.analysis.parser.JavaParserFacade;
import com.patchradar.persistence.entity.*;
import com.patchradar.persistence.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.Optional;

@Service
public class ImpactAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(ImpactAnalysisService.class);

    @Autowired
    private GitHubClient gitHubClient;

    @Autowired
    private DiffEngine diffEngine;

    @Autowired
    private JavaParserFacade javaParserFacade;

    @Autowired
    private AnalysisRepository analysisRepository;

    @Autowired
    private RepositoryEntityRepository repositoryRepository;

    @Autowired
    private ChangedFileEntityRepository changedFileRepository;

    @Autowired
    private CodeSymbolEntityRepository codeSymbolRepository;

    @Autowired
    private DependencyEntityRepository dependencyRepository;

    @Autowired
    private RiskFindingEntityRepository riskFindingRepository;

    @Autowired
    private TestRecommendationEntityRepository testRecommendationRepository;

    @Autowired
    private AnalysisEventEntityRepository analysisEventRepository;

    /** Start analysis of a pull request. */
    public AnalysisEntity startAnalysis(String owner, String repo, int pullRequestNumber) {
        log.info("Starting analysis for {}/{}#{}", owner, repo, pullRequestNumber);

        // Fetch repository metadata
        var repoResp = gitHubClient.fetchRepository(owner, repo);
        if (repoResp == null || !repoResp.success()) {
            log.error("Failed to fetch repository");
            return null;
        }
        String fullName = repoResp.data().getFullName();

        // Fetch pull request metadata
        var prResp = gitHubClient.fetchPullRequest(owner, repo, pullRequestNumber);
        if (prResp == null || !prResp.success()) {
            log.error("Failed to fetch pull request");
            return null;
        }

        // Fetch changed files
        var filesResp = gitHubClient.fetchChangedFileNames(owner, repo, pullRequestNumber);
        if (filesResp == null || !filesResp.success()) {
            log.error("Failed to fetch changed files");
            return null;
        }

        // Fetch patch
        var patchResp = gitHubClient.fetchPatch(owner, repo, pullRequestNumber);
        if (patchResp == null || !patchResp.success()) {
            log.error("Failed to fetch patch");
            return null;
        }

        GitHubClient.PullRequestMetadata pr = prResp.data();
        List<String> changedFileNames = filesResp.data();
        String patch = patchResp.data();

        // Find or create repository
        var repoEntityOpt = repositoryRepository.findByFullName(fullName);
        RepositoryEntity repoEntity;
        if (repoEntityOpt.isPresent()) {
            repoEntity = repoEntityOpt.get();
        } else {
            repoEntity = new RepositoryEntity();
            repoEntity.setFullName(fullName);
            repoEntity.setOwner(owner);
            repoEntity.setName(repo);
            repoEntity.setProvider("github");
            repoEntity.setPrivateRepo(true);
            repoEntity = repositoryRepository.save(repoEntity);
        }

        // Create analysis entity
        var analysis = new AnalysisEntity();
        analysis.setRepositoryId(repoEntity.getId());
        analysis.setPullRequestNumber(pr.getNumber());
        analysis.setPullRequestTitle(pr.getTitle());
        analysis.setPullRequestAuthor(pr.getAuthorLogin());
        analysis.setBaseRef(pr.getBaseRef());
        analysis.setHeadRef(pr.getHeadRef());
        analysis.setBaseSha(pr.getBaseSha());
        analysis.setHeadSha(pr.getHeadSha());
        analysis.setStatus(com.patchradar.common.enums.AnalysisStatus.PENDING);
        analysis.setChangedFilesCount(changedFileNames.size());
        analysis.setSourceMode("DIFF");
        analysis = analysisRepository.save(analysis);

        // Log start event
        var startEvent = new AnalysisEventEntity();
        startEvent.setAnalysisId(analysis.getRepositoryId());
        startEvent.setStage("INIT");
        startEvent.setLevel(com.patchradar.common.enums.EventLevel.INFO);
        startEvent.setMessage("Analysis started for PR #" + pr.getNumber());
        analysisEventRepository.save(startEvent);

        // Parse diff and classify changed files
        List<ChangedFileEntity> changedFiles = new ArrayList<>();
        if (patch != null && !patch.isEmpty()) {
            String[] sections = patch.split("diff --git ");
            for (String section : sections) {
                if (section == null || section.trim().isEmpty()) continue;
                var result = diffEngine.analyseSection(section);

                var changedFile = new ChangedFileEntity();
                changedFile.setAnalysisId(analysis.getRepositoryId());
                changedFile.setPath(extractFilename(section));
                changedFile.setChangeStatus(result.getChangeStatus());
                changedFile.setCategory(result.getCategory());
                changedFile.setAdditions(result.getAdditions());
                changedFile.setDeletions(result.getDeletions());
                changedFile.setChanges(result.getChanges());
                changedFile.setBinary(result.isBinary());
                changedFile.setPatchTruncated(false);

                changedFiles.add(changedFile);
            }
        }

        changedFiles = changedFileRepository.saveAll(changedFiles);
        analysis.setChangedFilesCount(changedFiles.size());
        analysisRepository.save(analysis);

        // Extract code symbols
        for (var cf : changedFiles) {
            if (cf.getPath() != null && cf.getPath().endsWith(".java")) {
                try {
                    var symbols = javaParserFacade.parse("");
                    for (var s : symbols) {
                        // Convert JavaParserFacade.CodeSymbol.Kind to common.enums.SymbolKind
                        var kind = convertSymbolKind(s.getKind());
                        var cse = new CodeSymbolEntity();
                        cse.setAnalysisId(analysis.getRepositoryId());
                        cse.setFilePath(cf.getPath());
                        cse.setSymbolKind(kind);
                        cse.setName(s.getName());
                        cse.setQualifiedName(s.getQualifiedName());
                        cse.setSignature(s.getSignature());
                        cse.setStartLine(s.getLine());
                        codeSymbolRepository.save(cse);
                    }
                } catch (Exception e) {
                    log.warn("Parse error for {}", cf.getPath(), e);
                }
            }
        }

        // Build dependency graph
        for (var cf : changedFiles) {
            if (cf.getPath() != null && cf.getPath().endsWith(".java")) {
                var dep = new DependencyEntity();
                dep.setAnalysisId(analysis.getRepositoryId());
                dep.setSourcePath(cf.getPath());
                dep.setSourceSymbol("changed file");
                dep.setTargetScope(com.patchradar.common.enums.TargetScope.INTERNAL);
                dep.setConfidence(com.patchradar.common.enums.ConfidenceLevel.MEDIUM);
                dependencyRepository.save(dep);
            }
        }

        // Compute risk score
        computeRiskScore(analysis.getRepositoryId(), changedFiles);

        // Generate test recommendations
        generateTestRecommendations(analysis.getRepositoryId(), changedFiles);

        // Mark analysis completed
        analysis.setStatus(com.patchradar.common.enums.AnalysisStatus.COMPLETED);
        analysis.setCompletedAt(java.time.Instant.now());
        analysisRepository.save(analysis);

        // Log completion
        var completeEvent = new AnalysisEventEntity();
        completeEvent.setAnalysisId(analysis.getRepositoryId());
        completeEvent.setStage("COMPLETED");
        completeEvent.setLevel(com.patchradar.common.enums.EventLevel.INFO);
        completeEvent.setMessage("Analysis completed for PR #" + pr.getNumber());
        completeEvent.setDetails("Risk: " + analysis.getRiskLevel() + ", Score: " + analysis.getRiskScore());
        analysisEventRepository.save(completeEvent);

        log.info("Analysis completed for PR #{} - level: {}, score: {}", pr.getNumber(), analysis.getRiskLevel(), analysis.getRiskScore());
        return analysis;
    }

    private com.patchradar.common.enums.SymbolKind convertSymbolKind(com.patchradar.analysis.parser.JavaParserFacade.CodeSymbol.Kind kind) {
        return switch (kind) {
            case PACKAGE -> com.patchradar.common.enums.SymbolKind.PACKAGE;
            case CLASS -> com.patchradar.common.enums.SymbolKind.CLASS;
            case METHOD -> com.patchradar.common.enums.SymbolKind.METHOD;
            case FIELD -> com.patchradar.common.enums.SymbolKind.FIELD;
            case VARIABLE -> com.patchradar.common.enums.SymbolKind.VARIABLE;
            default -> com.patchradar.common.enums.SymbolKind.PACKAGE;
        };
    }

    private void computeRiskScore(UUID analysisId, List<ChangedFileEntity> changedFiles) {
        int totalScore = 0;

        for (var cf : changedFiles) {
            int score = 10;
            String category = cf.getCategory() != null ? cf.getCategory().name() : "SOURCE";

            switch (category) {
                case "TEST": score = 3; break;
                case "CONFIG": score = 8; break;
                case "SOURCE": score = 15; break;
                case "MIGRATION": score = 25; break;
                case "BUILD": score = 5; break;
            }

            score += Math.max(0, cf.getAdditions() - cf.getDeletions()) / 10;
            score += Math.max(0, cf.getDeletions() - cf.getAdditions()) / 10;
            if (cf.isBinary()) score += 10;
            if (cf.getChangeStatus() == com.patchradar.common.enums.FileChangeStatus.RENAMED) score += 3;
            score = Math.min(score, 50);
            totalScore += score;
        }

        com.patchradar.common.enums.RiskLevel riskLevel;
        if (totalScore >= 80) riskLevel = com.patchradar.common.enums.RiskLevel.CRITICAL;
        else if (totalScore >= 50) riskLevel = com.patchradar.common.enums.RiskLevel.HIGH;
        else if (totalScore >= 25) riskLevel = com.patchradar.common.enums.RiskLevel.MEDIUM;
        else riskLevel = com.patchradar.common.enums.RiskLevel.LOW;

        var analysis = analysisRepository.findById(analysisId).orElseThrow();
        analysis.setRiskScore(totalScore);
        analysis.setRiskLevel(riskLevel);
        analysisRepository.save(analysis);

        // Persist risk findings - clear existing and add new
        var existingFindings = riskFindingRepository.findByAnalysisId(analysisId);
        existingFindings.forEach(riskFindingRepository::delete);

        for (int i = 0; i < changedFiles.size(); i++) {
            var cf = changedFiles.get(i);
            var rf = new RiskFindingEntity();
            rf.setAnalysisId(analysisId);
            rf.setFactorKey("FILE_" + i);
            rf.setTitle("File: " + cf.getPath());
            rf.setDescription("File " + cf.getPath() + " with " + cf.getAdditions() + " additions, " + cf.getDeletions() + " deletions");
            rf.setScoreContribution(10);
            rf.setWeight(java.math.BigDecimal.ONE);
            rf.setLevel(riskLevel);
            rf.setExplanation("Category: " + cf.getCategory() + "; Lines: +" + cf.getAdditions() + "/" + cf.getDeletions());
            rf.setEvidence(cf.getPath());
            riskFindingRepository.save(rf);
        }
    }

    private void generateTestRecommendations(UUID analysisId, List<ChangedFileEntity> changedFiles) {
        var existingRecs = testRecommendationRepository.findByAnalysisId(analysisId);
        existingRecs.forEach(testRecommendationRepository::delete);

        int sortOrder = 0;
        for (var cf : changedFiles) {
            if (cf.getCategory() == com.patchradar.common.enums.FileCategory.TEST) continue;

            var testName = "test_" + cf.getPath().replace(".", "_").replace("/", "_");
            var rationale = "Change in " + cf.getPath() + " requires testing";

            var rec = new TestRecommendationEntity();
            rec.setAnalysisId(analysisId);
            rec.setTestName(testName);
            rec.setTestType(com.patchradar.common.enums.TestType.UNIT);
            rec.setPriority(com.patchradar.common.enums.TestPriority.MEDIUM);
            rec.setRationale(rationale);
            rec.setRelatedPath(cf.getPath());
            rec.setSortOrder(sortOrder++);
            testRecommendationRepository.save(rec);
        }
        log.info("Generated {} recommendations for analysis {}", testRecommendationRepository.countByAnalysisId(analysisId), analysisId);
    }

    private String extractFilename(String diffSection) {
        var lines = diffSection.split("\\r?\\n");
        for (var line : lines) {
            if (line.startsWith("---")) {
                var path = line.replace("--- ", "").replace("a/", "");
                var sp = path.indexOf(' ');
                if (sp > 0) path = path.substring(sp + 1);
                if (!path.startsWith("/dev/null") && !path.isBlank()) return path;
            }
        }
        return "unknown";
    }
}