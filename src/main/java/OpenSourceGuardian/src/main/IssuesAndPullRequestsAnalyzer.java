
package OpenSourceGuardian.src.main;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class IssuesAndPullRequestsAnalyzer {

    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    public static void analyze(
            String owner,
            String repo,
            RepositoryAnalysisResult result) {

        System.out.println(
                "\n========== ISSUES AND PULL REQUESTS ANALYSIS ==========");

        try {

            // Open issues and pull requests
            int[] openResults = fetchCounts(owner, repo, "open");

            if (openResults == null) {
                return;
            }

            // Closed issues and pull requests
            int[] closedResults = fetchCounts(owner, repo, "closed");

            if (closedResults == null) {
                return;
            }

            int totalIssues = openResults[0] + closedResults[0];
            int totalPullRequests = openResults[1] + closedResults[1];

            // Store issues and PR analysis results
            result.issuesAnalysisCompleted = true;
            result.totalIssues = totalIssues;
            result.totalPullRequests = totalPullRequests;

            System.out.println("Open Issues: " + openResults[0]);
            System.out.println("Closed Issues: " + closedResults[0]);

            System.out.println("Open Pull Requests: " + openResults[1]);
            System.out.println("Closed Pull Requests: " + closedResults[1]);

            System.out.println("\nTotal Issues Retrieved: "
                    + totalIssues);

            System.out.println("Total Pull Requests Retrieved: "
                    + totalPullRequests);

            System.out.println(
                    "\nNote: Each request retrieves up to 100 items. "
                    + "Pagination will be added for complete counts.");

        } catch (Exception e) {

            System.out.println("Issues and PR analysis failed: "
                    + e.getMessage());

        }

        System.out.println(
                "======================================================");
    }

    private static int[] fetchCounts(
            String owner, String repo, String state) throws Exception {

        String apiUrl = "https://api.github.com/repos/"
                + owner + "/" + repo
                + "/issues?state=" + state + "&per_page=100";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "OpenSource-Guardian")
                .timeout(Duration.ofSeconds(20))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 403) {
            System.out.println(
                    "GitHub API rate limit or access restriction.");
            return null;
        }

        if (response.statusCode() != 200) {
            System.out.println("GitHub API error: "
                    + response.statusCode());
            return null;
        }

        String json = response.body();

        Pattern itemPattern = Pattern.compile(
                "\"number\"\\s*:\\s*\\d+");

        Matcher itemMatcher = itemPattern.matcher(json);

        int totalItems = 0;

        while (itemMatcher.find()) {
            totalItems++;
        }

        Pattern pullRequestPattern = Pattern.compile(
                "\"pull_request\"\\s*:"
        );

        Matcher pullRequestMatcher =
                pullRequestPattern.matcher(json);

        int pullRequests = 0;

        while (pullRequestMatcher.find()) {
            pullRequests++;
        }

        int issues = totalItems - pullRequests;

        return new int[]{issues, pullRequests};
    }
}
