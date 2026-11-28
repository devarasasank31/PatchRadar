package com.patchradar.analysis.diff;

import com.patchradar.common.enums.FileChangeStatus;
import com.patchradar.common.enums.FileCategory;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Analyzes a Git patch and classifies changed files.
 *
 * <p>Determines: change type (ADDED/MODIFIED/REMOVED/RENAMED),
 * file category (SOURCE/TEST/CONFIG/...), added/deleted line counts,
 * and whether the file is binary.</p>
 */
public class DiffEngine {

    // Regex to match the Git diff header line: --- a/file.txt +++ b/file.txt
    private static final Pattern DIFF_HEADER_PATTERN =
            Pattern.compile("^--- /a/(.+?)(?:\\\\|$)|^\\+\\+\\+ /b/(.+?)(?:\\\\|$)");

    // Regex to match the rename header: similarity index, etc.
    private static final Pattern RENAME_PATTERN =
            Pattern.compile("^similarity index ([0-9]+)%");

    // Regex to detect binary file: 100644 or 100755 or similar mode line followed by Binary
    private static final Pattern BINARY_PATTERN = Pattern.compile("^Binary");

    /**
     * Analyse a single file section from a git diff and produce a classification.
     *
     * @param diffSection the diff section for one file (from --- to +++ or the
     *                    binary marker)
     * @return the classification result
     */
    public DiffResult analyseSection(String diffSection) {
        if (diffSection == null || diffSection.isBlank()) {
            return new DiffResult();
        }

        DiffResult result = new DiffResult();

        // Check for binary file
        Matcher binMatcher = BINARY_PATTERN.matcher(diffSection);
        if (binMatcher.find()) {
            result.setBinary(true);
            return result;
        }

        // Check for rename/copy
        Matcher renameMatcher = RENAME_PATTERN.matcher(diffSection);
        if (renameMatcher.find()) {
            result.setChangeStatus(FileChangeStatus.RENAMED);
        } else {
            // Check the diff header for change status
            if (containsDevNull(diffSection, "--- /dev/null")) {
                result.setChangeStatus(FileChangeStatus.REMOVED);
            } else if (containsDevNull(diffSection, "+++ /dev/null")) {
                result.setChangeStatus(FileChangeStatus.ADDED);
            } else {
                result.setChangeStatus(FileChangeStatus.MODIFIED);
            }
        }

        // Count added and deleted lines
        int additions = 0;
        int deletions = 0;
        String[] lines = diffSection.split("\\r?\\n");
        for (String line : lines) {
            if (line.startsWith("+") && !line.startsWith("+++")) {
                additions++;
            } else if (line.startsWith("-") && !line.startsWith("---")) {
                deletions++;
            }
        }
        result.setAdditions(additions);
        result.setDeletions(deletions);

        // Determine category based on file extension
        result = classifyByExtension(result, diffSection);

        return result;
    }

    /** Check if diff section contains a specific dev/null pattern. */
    private boolean containsDevNull(String section, String pattern) {
        return section.contains(pattern);
    }

    /** Classify file by extension. */
    private DiffResult classifyByExtension(DiffResult result, String diffSection) {
        String filename = extractFilename(diffSection);
        if (filename != null) {
            String lower = filename.toLowerCase();
            // Test files
            if (isTestFile(lower)) {
                result.setCategory(FileCategory.TEST);
            }
            // Configuration files
            else if (isConfigFile(lower)) {
                result.setCategory(FileCategory.CONFIG);
            }
            // Migration files
            else if (isMigrationFile(lower)) {
                result.setCategory(FileCategory.MIGRATION);
            }
            // Build files
            else if (isBuildFile(lower)) {
                result.setCategory(FileCategory.BUILD);
            }
            // Source files (default)
            else {
                result.setCategory(FileCategory.SOURCE);
            }
        }
        return result;
    }

    /** Check if filename is a test file. */
    private boolean isTestFile(String lower) {
        return lower.endsWith("_test.java")
                || lower.endsWith("_test.ts")
                || lower.endsWith("_test.js")
                || lower.contains("-test.")
                || lower.matches(".*Test\\..*");
    }

    /** Check if filename is a config file. */
    private boolean isConfigFile(String lower) {
        return lower.endsWith(".yml")
                || lower.endsWith(".yaml")
                || lower.endsWith(".json")
                || lower.endsWith(".properties")
                || lower.endsWith(".xml")
                || lower.endsWith(".toml")
                || lower.contains("dockerfile")
                || lower.contains("makefile");
    }

    /** Check if filename is a migration file. */
    private boolean isMigrationFile(String lower) {
        return lower.endsWith(".sql")
                || lower.contains("migration");
    }

    /** Check if filename is a build file. */
    private boolean isBuildFile(String lower) {
        return lower.endsWith(".gradle")
                || lower.endsWith("build.gradle")
                || lower.endsWith("pom.xml");
    }

    /** Extract filename from diff header. */
    private String extractFilename(String diffSection) {
        String[] candidates = diffSection.split("\n");
        for (String line : candidates) {
            Matcher m = DIFF_HEADER_PATTERN.matcher(line);
            if (m.find()) {
                String name = m.group(1) != null ? m.group(1) : m.group(2);
                if (name != null && !name.isBlank() && !name.startsWith("/dev/null")) {
                    int spaceIdx = name.indexOf(' ');
                    if (spaceIdx > 0) {
                        name = name.substring(spaceIdx + 1);
                    }
                    if (name.startsWith("a/")) {
                        name = name.substring(2);
                    }
                    if (name.startsWith("b/")) {
                        name = name.substring(2);
                    }
                    return name;
                }
            }
        }
        return null;
    }

    /** Result of diff analysis. */
    public static class DiffResult {
        private FileChangeStatus changeStatus = FileChangeStatus.MODIFIED;
        private FileCategory category = FileCategory.SOURCE;
        private int additions = 0;
        private int deletions = 0;
        private boolean binary = false;

        public FileChangeStatus getChangeStatus() { return changeStatus; }
        public void setChangeStatus(FileChangeStatus changeStatus) { this.changeStatus = changeStatus; }
        public FileCategory getCategory() { return category; }
        public void setCategory(FileCategory category) { this.category = category; }
        public int getAdditions() { return additions; }
        public void setAdditions(int additions) { this.additions = additions; }
        public int getDeletions() { return deletions; }
        public void setDeletions(int deletions) { this.deletions = deletions; }
        public boolean isBinary() { return binary; }
        public void setBinary(boolean binary) { this.binary = binary; }

        /** Total lines changed. */
        public int getChanges() {
            return additions + deletions;
        }
    }
}