
package OpenSourceGuardian.src.main;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GitHubRepositoryAnalyzerTest {

    @Test
    void shouldExtractOwnerAndRepository() {

        String[] result =
                GitHubRepositoryAnalyzer.extractOwnerAndRepo(
                        "https://github.com/Abhi143388/OpenSourceGuardian");

        assertNotNull(result);
        assertEquals("Abhi143388", result[0]);
        assertEquals("OpenSourceGuardian", result[1]);
    }

    @Test
    void shouldSupportGitSuffix() {

        String[] result =
                GitHubRepositoryAnalyzer.extractOwnerAndRepo(
                        "https://github.com/Abhi143388/OpenSourceGuardian.git");

        assertNotNull(result);
        assertEquals("Abhi143388", result[0]);
        assertEquals("OpenSourceGuardian", result[1]);
    }

    @Test
    void shouldSupportTrailingSlash() {

        String[] result =
                GitHubRepositoryAnalyzer.extractOwnerAndRepo(
                        "https://github.com/Abhi143388/OpenSourceGuardian/");

        assertNotNull(result);
        assertEquals("Abhi143388", result[0]);
        assertEquals("OpenSourceGuardian", result[1]);
    }

    @Test
    void shouldRejectNonGitHubUrl() {

        String[] result =
                GitHubRepositoryAnalyzer.extractOwnerAndRepo(
                        "https://gitlab.com/user/project");

        assertNull(result);
    }

    @Test
    void shouldRejectInvalidRepositoryPath() {

        String[] result =
                GitHubRepositoryAnalyzer.extractOwnerAndRepo(
                        "https://github.com/user");

        assertNull(result);
    }

    @Test
    void shouldRejectEmptyRepositoryPath() {

        String[] result =
                GitHubRepositoryAnalyzer.extractOwnerAndRepo(
                        "https://github.com/");

        assertNull(result);
    }

    @Test
    void shouldRejectInvalidUrl() {

        String[] result =
                GitHubRepositoryAnalyzer.extractOwnerAndRepo(
                        "not-a-valid-url");

        assertNull(result);
    }
}
