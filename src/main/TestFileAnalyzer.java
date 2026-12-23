
package OpenSourceGuardian.src.main;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TestFileAnalyzer {

    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    public static void analyze(
            String owner,
            String repo,
            String branch,
            RepositoryAnalysisResult result) {

        System.out.println("\n========== TEST FILE ANALYSIS ==========");

        try {
            String apiUrl = "https://api.github.com/repos/"
                    + owner + "/" + repo
                    + "/git/trees/" + branch + "?recursive=1";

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
                return;
            }

            if (response.statusCode() == 404) {
                System.out.println(
                        "Repository tree or branch not found.");
                return;
            }

            if (response.statusCode() != 200) {
                System.out.println("GitHub API error: "
                        + response.statusCode());
                return;
            }

            String json = response.body();

            List<String> testFiles = new ArrayList<>();
            List<String> testDirectories = new ArrayList<>();

            Pattern pathPattern = Pattern.compile(
                    "\"path\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\""
            );

            Matcher matcher = pathPattern.matcher(json);

            while (matcher.find()) {

                String path = matcher.group(1);

                String lowerPath = path.toLowerCase();

                if (lowerPath.endsWith(".java")
                        && (lowerPath.contains("test")
                        || lowerPath.contains("tests"))) {

                    testFiles.add(path);
                }

                if (lowerPath.equals("test")
                        || lowerPath.startsWith("test/")
                        || lowerPath.equals("tests")
                        || lowerPath.startsWith("tests/")
                        || lowerPath.contains("/test/")
                        || lowerPath.contains("/tests/")) {

                    String directory = path.contains("/")
                            ? path.substring(0, path.lastIndexOf("/"))
                            : path;

                    if (!testDirectories.contains(directory)) {
                        testDirectories.add(directory);
                    }
                }
            }

            // Store test analysis results
            result.testAnalysisCompleted = true;
            result.testFilesFound = testFiles.size();

            System.out.println("Test Files Found: " + testFiles.size());

            if (testFiles.isEmpty()) {
                System.out.println("Test Files: Not detected");
            } else {
                System.out.println("Test Files:");

                for (String file : testFiles) {
                    System.out.println("- " + file);
                }
            }

            System.out.println("Test Directories Found: "
                    + testDirectories.size());

            if (testDirectories.isEmpty()) {
                System.out.println("Test Directories: Not detected");
            } else {
                System.out.println("Test Directories:");

                for (String directory : testDirectories) {
                    System.out.println("- " + directory);
                }
            }

        } catch (Exception e) {
            System.out.println("Test analysis failed: "
                    + e.getMessage());
        }

        System.out.println("========================================");
    }
}
