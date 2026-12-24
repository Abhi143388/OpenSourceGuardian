
package OpenSourceGuardian.src.main;

import com.google.gson.JsonObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class GitHubRepositoryAnalyzer {

    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    static String[] extractOwnerAndRepo(String url) {

        try {
            URI uri = URI.create(url);

            if (!"https".equalsIgnoreCase(uri.getScheme())
                    || !"github.com".equalsIgnoreCase(uri.getHost())
                    || uri.getUserInfo() != null
                    || uri.getPort() != -1) {
                return null;
            }

            String path = uri.getPath()
                    .replaceAll("^/|/$", "")
                    .replaceFirst("\\.git$", "");

            String[] parts = path.split("/");

            if (parts.length != 2
                    || parts[0].isBlank()
                    || parts[1].isBlank()) {
                return null;
            }

            return parts;

        } catch (Exception e) {
            return null;
        }
    }

    public static void analyze(String url) {

        try {
            String[] repositoryDetails = extractOwnerAndRepo(url);

            if (repositoryDetails == null) {
                System.out.println("Invalid GitHub repository URL!");
                return;
            }

            String owner = repositoryDetails[0];
            String repo = repositoryDetails[1];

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

            JsonObject repositoryJson = JsonUtils.parseObject(json);

            String branch = JsonUtils.getString(
                    repositoryJson, "default_branch");

            System.out.println("\n========== REPOSITORY DETAILS ==========");

            printStringField(repositoryJson, "name", "Repository Name");
            printStringField(repositoryJson, "full_name", "Full Name");
            printStringField(repositoryJson, "description", "Description");

            printIntField(repositoryJson, "stargazers_count", "Stars");
            printIntField(repositoryJson, "forks_count", "Forks");
            printIntField(repositoryJson, "open_issues_count", "Open Issues");
            printIntField(repositoryJson, "watchers_count", "Watchers");

            printStringField(repositoryJson, "default_branch",
                    "Default Branch");
            printStringField(repositoryJson, "created_at", "Created At");
            printStringField(repositoryJson, "updated_at", "Last Updated");

            System.out.println("Repository URL: "
                    + "https://github.com/" + owner + "/" + repo);

            System.out.println("========================================");

            RepositoryAnalysisResult result =
                    new RepositoryAnalysisResult();

            ReadmeAnalyzer.analyze(owner, repo, result);
            LicenseAnalyzer.analyze(json, result);

            if (branch != null) {
                TestFileAnalyzer.analyze(
                        owner, repo, branch, result);
            } else {
                System.out.println(
                        "Test analysis skipped: Default branch unavailable.");
            }

            RepositoryActivityAnalyzer.analyze(
                    owner, repo, result);

            IssuesAndPullRequestsAnalyzer.analyze(
                    owner, repo, result);

            RepositoryHealthAnalyzer.analyze(result);

        } catch (Exception e) {
            System.out.println("Analysis failed: " + e.getMessage());
        }
    }

    private static void printStringField(
            JsonObject json, String key, String label) {

        String value = JsonUtils.getString(json, key);

        System.out.println(label + ": "
                + (value == null ? "Not available" : value));
    }

    private static void printIntField(
            JsonObject json, String key, String label) {

        if (JsonUtils.hasField(json, key)) {
            System.out.println(label + ": "
                    + JsonUtils.getInt(json, key));
        } else {
            System.out.println(label + ": Not available");
        }
    }
}
