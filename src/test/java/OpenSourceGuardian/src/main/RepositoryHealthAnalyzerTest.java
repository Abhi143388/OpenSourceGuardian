
package OpenSourceGuardian.src.main;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryHealthAnalyzerTest {

    private String captureOutput(RepositoryAnalysisResult result) {

        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(output));

            RepositoryHealthAnalyzer.analyze(result);

        } finally {
            System.setOut(originalOut);
        }

        return output.toString();
    }

    @Test
    void shouldShowScoreWhenAllIndicatorsAreAvailable() {

        RepositoryAnalysisResult result = new RepositoryAnalysisResult();

        result.readmeAnalyzed = true;
        result.readmeScore = 100;

        result.licenseAnalyzed = true;
        result.licenseDetected = true;

        result.testAnalysisCompleted = true;
        result.testFilesFound = 2;

        result.activityAnalysisCompleted = true;
        result.recentCommits = 5;

        result.issuesAnalysisCompleted = true;
        result.totalIssues = 3;
        result.totalPullRequests = 2;

        String output = captureOutput(result);

        assertTrue(output.contains("Repository Health Score: 100/100"));
        assertTrue(output.contains("Health Indicator: Strong Indicators"));
    }

    @Test
    void shouldShowZeroReadmeScore() {

        RepositoryAnalysisResult result = new RepositoryAnalysisResult();

        result.readmeAnalyzed = true;
        result.readmeScore = 0;

        String output = captureOutput(result);

        assertTrue(output.contains("README Documentation: 0/25"));
    }

    @Test
    void shouldShowZeroWhenLicenseIsNotDetected() {

        RepositoryAnalysisResult result = new RepositoryAnalysisResult();

        result.licenseAnalyzed = true;
        result.licenseDetected = false;

        String output = captureOutput(result);

        assertTrue(output.contains("License Availability: 0/15"));
    }

    @Test
    void shouldShowZeroWhenNoTestFilesAreFound() {

        RepositoryAnalysisResult result = new RepositoryAnalysisResult();

        result.testAnalysisCompleted = true;
        result.testFilesFound = 0;

        String output = captureOutput(result);

        assertTrue(output.contains("Test File Indicators: 0/20"));
    }

    @Test
    void shouldShowZeroWhenNoCommitsAreFound() {

        RepositoryAnalysisResult result = new RepositoryAnalysisResult();

        result.activityAnalysisCompleted = true;
        result.recentCommits = 0;

        String output = captureOutput(result);

        assertTrue(output.contains("Commit History Indicator: 0/20"));
    }

    @Test
    void shouldShowNotAvailableWhenNoAnalysisIsCompleted() {

        RepositoryAnalysisResult result = new RepositoryAnalysisResult();

        String output = captureOutput(result);

        assertTrue(output.contains("Repository Health Score: Not available"));
    }

    @Test
    void shouldExcludeUnavailableCategoriesFromScore() {

        RepositoryAnalysisResult result = new RepositoryAnalysisResult();

        result.readmeAnalyzed = true;
        result.readmeScore = 100;

        result.licenseAnalyzed = true;
        result.licenseDetected = true;

        String output = captureOutput(result);

        assertTrue(output.contains("Points Earned: 40/40"));
        assertTrue(output.contains("Repository Health Score: 100/100"));
    }
}
