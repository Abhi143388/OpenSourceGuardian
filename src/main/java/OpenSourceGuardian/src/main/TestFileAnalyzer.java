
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

                String path = matcher.group(1)
                        .replace("\\/", "/");

                String lowerPath = path.toLowerCase();

                if (lowerPath.endsWith(".java")
                        && (isInsideTestDirectory(lowerPath)
                        || hasTestClassName(lowerPath))) {

                    testFiles.add(path);
                }

                String testRoot = findTestDirectoryRoot(path);

                if (testRoot != null
                        && !testDirectories.contains(testRoot)) {

                    testDirectories.add(testRoot);
                }
            }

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

    private static boolean isInsideTestDirectory(String path) {

        String[] parts = path.split("/");

        for (String part : parts) {

            if (part.equals("test") || part.equals("tests")) {
                return true;
            }
        }

        return false;
    }

    private static boolean hasTestClassName(String path) {

        String fileName = path.substring(
                path.lastIndexOf("/") + 1);

        return fileName.matches(
                "(?i).*(Test|Tests|TestCase)\\.java");
    }

    private static String findTestDirectoryRoot(String path) {

        String[] parts = path.split("/");

        for (int i = 0; i < parts.length; i++) {

            if (parts[i].equalsIgnoreCase("test")
                    || parts[i].equalsIgnoreCase("tests")) {

                StringBuilder root = new StringBuilder();

                for (int j = 0; j <= i; j++) {

                    if (j > 0) {
                        root.append("/");
                    }

                    root.append(parts[j]);
                }

                return root.toString();
            }
        }

        return null;
    }
}
