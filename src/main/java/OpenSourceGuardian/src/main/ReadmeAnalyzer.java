
package OpenSourceGuardian.src.main;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ReadmeAnalyzer {

    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    public static void analyze(
            String owner,
            String repo,
            RepositoryAnalysisResult result) {

        try {
            String apiUrl = "https://api.github.com/repos/"
                    + owner + "/" + repo + "/readme";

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
                System.out.println("README file not found!");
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

            String downloadUrl = extractValue(
                    response.body(), "download_url");

            if (downloadUrl == null || downloadUrl.isBlank()) {
                System.out.println(
                        "Unable to locate README download URL.");
                return;
            }

            HttpRequest readmeRequest = HttpRequest.newBuilder()
                    .uri(URI.create(downloadUrl))
                    .header("User-Agent", "OpenSource-Guardian")
                    .timeout(Duration.ofSeconds(20))
                    .GET()
                    .build();

            HttpResponse<String> readmeResponse = client.send(
                    readmeRequest,
                    HttpResponse.BodyHandlers.ofString());

            if (readmeResponse.statusCode() != 200) {
                System.out.println("Unable to download README.");
                return;
            }

            displayReport(readmeResponse.body(), result);

        } catch (Exception e) {
            System.out.println(
                    "README analysis failed: " + e.getMessage());
        }
    }

    private static String extractValue(String json, String key) {

        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(key)
                + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");

        Matcher matcher = pattern.matcher(json);

        if (matcher.find()) {
            return matcher.group(1)
                    .replace("\\/", "/")
                    .replace("\\u0026", "&");
        }

        return null;
    }

    private static void displayReport(
            String readme,
            RepositoryAnalysisResult result) {

        int words = readme.trim().isEmpty()
                ? 0 : readme.trim().split("\\s+").length;

        int lines = readme.split("\\R", -1).length;

        boolean hasHeading = Pattern.compile(
                "(?m)^#{1,6}\\s+.+"
        ).matcher(readme).find();

        boolean hasInstallation = containsAny(readme,
                "installation",
                "getting started",
                "setup",
                "how to run",
                "requirements",
                "prerequisites",
                "git clone",
                "mvn clean package",
                "mvn install");

        boolean hasUsage = containsAny(readme,
                "usage", "how to use", "examples");

        boolean hasFeatures = containsAny(readme,
                "features", "key features");

        boolean hasContribution = containsAny(readme,
                "contributing", "contribution");

        boolean hasLicense = containsAny(readme,
                "license", "licence");

        boolean hasCodeExample = readme.contains("```");

        int score = 0;

        if (words >= 100) score += 15;
        if (hasHeading) score += 15;
        if (hasInstallation) score += 20;
        if (hasUsage) score += 15;
        if (hasFeatures) score += 10;
        if (hasContribution) score += 10;
        if (hasLicense) score += 10;
        if (hasCodeExample) score += 5;

        result.readmeAnalyzed = true;
        result.readmeScore = score;

        System.out.println("\n========== README ANALYSIS ==========");

        System.out.println("Word Count: " + words);
        System.out.println("Line Count: " + lines);

        System.out.println("\nSection Checks:");

        printCheck("Headings", hasHeading);
        printCheck("Installation / Setup Instructions",
                hasInstallation);
        printCheck("Usage Instructions", hasUsage);
        printCheck("Features Section", hasFeatures);
        printCheck("Contribution Guidelines", hasContribution);
        printCheck("License Information", hasLicense);
        printCheck("Code Examples", hasCodeExample);

        System.out.println("\nREADME Checklist Score: "
                + score + "/100");

        System.out.println("Note: This is a basic checklist score, "
                + "not an overall README quality judgement.");

        System.out.println("=====================================");
    }

    private static boolean containsAny(
            String text, String... keywords) {

        String lowerText = text.toLowerCase();

        for (String keyword : keywords) {
            if (lowerText.contains(keyword)) {
                return true;
            }
        }

        return false;
    }

    private static void printCheck(String label, boolean passed) {

        System.out.println(label + ": "
                + (passed ? "Present" : "Missing"));
    }
}
