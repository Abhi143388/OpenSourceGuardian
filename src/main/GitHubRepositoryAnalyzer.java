
package OpenSourceGuardian.src.main;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GitHubRepositoryAnalyzer {

    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    public static void analyze(String url) {

        try {
            URI uri = URI.create(url);

            if (!"github.com".equalsIgnoreCase(uri.getHost())) {
                System.out.println("Invalid GitHub URL!");
                return;
            }

            String[] parts = uri.getPath()
                    .replaceAll("^/|/$", "")
                    .replaceFirst("\\.git$", "")
                    .split("/");

            if (parts.length != 2) {
                System.out.println("Invalid repository URL!");
                return;
            }

            String owner = parts[0];
            String repo = parts[1];

            String apiUrl = "https://api.github.com/repos/"
                    + owner + "/" + repo;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .header("Accept", "application/vnd.github+json")
                    .header("User-Agent", "OpenSource-Guardian")
                    .timeout(Duration.ofSeconds(20))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(
                    request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 404) {
                System.out.println("Repository not found!");
                return;
            }

            if (response.statusCode() == 403) {
                System.out.println(
                        "GitHub API rate limit or access restriction.");
                return;
            }

            if (response.statusCode() != 200) {
                System.out.println("GitHub API error: "
                        + response.statusCode());
                return;
            }

            String json = response.body();

            String branch = extractValue(json, "default_branch");

            System.out.println("\n========== REPOSITORY DETAILS ==========");

            printField(json, "name", "Repository Name");
            printField(json, "full_name", "Full Name");
            printField(json, "description", "Description");
            printField(json, "stargazers_count", "Stars");
            printField(json, "forks_count", "Forks");
            printField(json, "open_issues_count", "Open Issues");
            printField(json, "watchers_count", "Watchers");
            printField(json, "default_branch", "Default Branch");
            printField(json, "created_at", "Created At");
            printField(json, "updated_at", "Last Updated");

            System.out.println("Repository URL: "
                    + "https://github.com/" + owner + "/" + repo);

            System.out.println("========================================");

            // Create shared analysis result object
            RepositoryAnalysisResult result =
                    new RepositoryAnalysisResult();

            // Module 2: README Analysis
            ReadmeAnalyzer.analyze(owner, repo, result);

            // Module 3: License Analysis
            LicenseAnalyzer.analyze(json, result);

            // Module 4: Test File Analysis
            if (branch != null) {
                TestFileAnalyzer.analyze(
                        owner, repo, branch, result);
            } else {
                System.out.println(
                        "Test analysis skipped: Default branch unavailable.");
            }

            // Module 5: Repository Activity Analysis
            RepositoryActivityAnalyzer.analyze(
                    owner, repo, result);

            // Module 6: Issues and Pull Requests Analysis
            IssuesAndPullRequestsAnalyzer.analyze(
                    owner, repo, result);

            // Module 7: Repository Health Score
            RepositoryHealthAnalyzer.analyze(result);

        } catch (Exception e) {
            System.out.println("Analysis failed: " + e.getMessage());
        }
    }

    private static void printField(
            String json, String key, String label) {

        String value = extractValue(json, key);

        System.out.println(label + ": "
                + (value == null ? "Not available" : value));
    }

    private static String extractValue(String json, String key) {

        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(key)
                + "\"\\s*:\\s*(?:\"((?:\\\\.|[^\"\\\\])*)\"|(\\d+))");

        Matcher matcher = pattern.matcher(json);

        if (matcher.find()) {
            return matcher.group(1) != null
                    ? matcher.group(1)
                    : matcher.group(2);
        }

        return null;
    }
}
