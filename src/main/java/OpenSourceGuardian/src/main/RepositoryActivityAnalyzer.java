
package OpenSourceGuardian.src.main;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class RepositoryActivityAnalyzer {

    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    public static void analyze(
            String owner,
            String repo,
            RepositoryAnalysisResult result) {

        System.out.println(
                "\n========== REPOSITORY ACTIVITY ANALYSIS ==========");

        try {

            String apiUrl = "https://api.github.com/repos/"
                    + owner + "/" + repo + "/commits?per_page=10";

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
                System.out.println("Commit history not found.");
                return;
            }

            if (response.statusCode() != 200) {
                System.out.println("GitHub API error: "
                        + response.statusCode());
                return;
            }

            String json = response.body();

            JsonElement root = JsonParser.parseString(json);

            if (!root.isJsonArray()) {
                System.out.println("Invalid commit history response.");
                return;
            }

            JsonArray commits = root.getAsJsonArray();

            int commitCount = 0;
            String latestCommit = "Not available";

            for (JsonElement element : commits) {

                if (!element.isJsonObject()) {
                    continue;
                }

                JsonObject commitObject = element.getAsJsonObject();

                if (!commitObject.has("sha")
                        || !commitObject.get("sha").isJsonPrimitive()) {
                    continue;
                }

                String sha = commitObject.get("sha").getAsString();

                if (sha == null || sha.isBlank()) {
                    continue;
                }

                commitCount++;

                if (commitCount == 1) {
                    latestCommit = sha;
                }
            }

            result.activityAnalysisCompleted = true;
            result.recentCommits = commitCount;

            System.out.println("Recent Commits Retrieved: "
                    + commitCount);

            System.out.println("Latest Commit SHA: "
                    + latestCommit);

            System.out.println(
                    "Activity Status: "
                            + (commitCount > 0
                            ? "Commit activity detected"
                            : "No commits detected"));

            System.out.println(
                    "Note: This analyzer retrieves up to 10 recent commits.");

        } catch (Exception e) {

            System.out.println("Activity analysis failed: "
                    + e.getMessage());

        }

        System.out.println(
                "==================================================");
    }
}
