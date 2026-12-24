
package OpenSourceGuardian.src.main;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LicenseAnalyzerTest {

    @Test
    void shouldDetectMITLicense() {

        String json = """
                {
                    "license": {
                        "name": "MIT License",
                        "key": "mit",
                        "spdx_id": "MIT"
                    }
                }
                """;

        RepositoryAnalysisResult result =
                new RepositoryAnalysisResult();

        LicenseAnalyzer.analyze(json, result);

        assertTrue(result.licenseAnalyzed);
        assertTrue(result.licenseDetected);
    }

    @Test
    void shouldHandleMissingLicense() {

        String json = """
                {
                    "name": "OpenSource Guardian",
                    "description": "GitHub Repository Analyzer"
                }
                """;

        RepositoryAnalysisResult result =
                new RepositoryAnalysisResult();

        LicenseAnalyzer.analyze(json, result);

        assertTrue(result.licenseAnalyzed);
        assertFalse(result.licenseDetected);
    }

    @Test
    void shouldHandleEmptyLicenseObject() {

        String json = """
                {
                    "license": {}
                }
                """;

        RepositoryAnalysisResult result =
                new RepositoryAnalysisResult();

        LicenseAnalyzer.analyze(json, result);

        assertTrue(result.licenseAnalyzed);
        assertFalse(result.licenseDetected);
    }

    @Test
    void shouldDetectLicenseWithPartialInformation() {

        String json = """
                {
                    "license": {
                        "name": "Apache License 2.0",
                        "key": "apache-2.0"
                    }
                }
                """;

        RepositoryAnalysisResult result =
                new RepositoryAnalysisResult();

        LicenseAnalyzer.analyze(json, result);

        assertTrue(result.licenseAnalyzed);
        assertTrue(result.licenseDetected);
    }
}
