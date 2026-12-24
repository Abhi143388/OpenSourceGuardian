
package OpenSourceGuardian.src.main;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IssuesAndPullRequestsAnalyzerTest {

    @Test
    void shouldCountOnlyIssues() {

        String json = """
                [
                  {"number": 1, "title": "Bug"},
                  {"number": 2, "title": "Feature"}
                ]
                """;

        int[] result =
                IssuesAndPullRequestsAnalyzer.countIssuesAndPullRequests(json);

        assertEquals(2, result[0]);
        assertEquals(0, result[1]);
    }

    @Test
    void shouldCountOnlyPullRequests() {

        String json = """
                [
                  {"number": 1, "pull_request": {"url": "example1"}},
                  {"number": 2, "pull_request": {"url": "example2"}}
                ]
                """;

        int[] result =
                IssuesAndPullRequestsAnalyzer.countIssuesAndPullRequests(json);

        assertEquals(0, result[0]);
        assertEquals(2, result[1]);
    }

    @Test
    void shouldCountIssuesAndPullRequestsTogether() {

        String json = """
                [
                  {"number": 1, "title": "Bug"},
                  {"number": 2, "pull_request": {"url": "example"}},
                  {"number": 3, "title": "Feature"}
                ]
                """;

        int[] result =
                IssuesAndPullRequestsAnalyzer.countIssuesAndPullRequests(json);

        assertEquals(2, result[0]);
        assertEquals(1, result[1]);
    }

    @Test
    void shouldHandleEmptyArray() {

        String json = "[]";

        int[] result =
                IssuesAndPullRequestsAnalyzer.countIssuesAndPullRequests(json);

        assertEquals(0, result[0]);
        assertEquals(0, result[1]);
    }

    @Test
    void shouldHandleSingleIssue() {

        String json = """
                [
                  {"number": 10, "title": "Documentation issue"}
                ]
                """;

        int[] result =
                IssuesAndPullRequestsAnalyzer.countIssuesAndPullRequests(json);

        assertEquals(1, result[0]);
        assertEquals(0, result[1]);
    }

    @Test
    void shouldHandleSinglePullRequest() {

        String json = """
                [
                  {"number": 20, "pull_request": {"url": "example"}}
                ]
                """;

        int[] result =
                IssuesAndPullRequestsAnalyzer.countIssuesAndPullRequests(json);

        assertEquals(0, result[0]);
        assertEquals(1, result[1]);
    }
}
