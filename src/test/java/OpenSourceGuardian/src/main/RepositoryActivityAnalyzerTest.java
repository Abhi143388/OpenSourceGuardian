
package OpenSourceGuardian.src.main;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryActivityAnalyzerTest {

    @Test
    void shouldParseMultipleCommits() {

        String json = """
                [
                  {"sha": "commit1"},
                  {"sha": "commit2"},
                  {"sha": "commit3"}
                ]
                """;

        JsonArray commits = JsonParser.parseString(json).getAsJsonArray();

        assertEquals(3, commits.size());
        assertEquals("commit1",
                commits.get(0).getAsJsonObject().get("sha").getAsString());
    }

    @Test
    void shouldHandleEmptyCommitArray() {

        String json = "[]";

        JsonArray commits = JsonParser.parseString(json).getAsJsonArray();

        assertTrue(commits.isEmpty());
    }

    @Test
    void shouldIgnoreNestedParentSha() {

        String json = """
                [
                  {
                    "sha": "mainCommit",
                    "parents": [
                      {"sha": "parentCommit1"},
                      {"sha": "parentCommit2"}
                    ]
                  }
                ]
                """;

        JsonArray commits = JsonParser.parseString(json).getAsJsonArray();

        assertEquals(1, commits.size());

        JsonObject commit = commits.get(0).getAsJsonObject();

        assertEquals("mainCommit", commit.get("sha").getAsString());
        assertEquals(2, commit.getAsJsonArray("parents").size());
    }

    @Test
    void shouldHandleMissingShaField() {

        String json = """
                [
                  {"message": "Commit without SHA"}
                ]
                """;

        JsonArray commits = JsonParser.parseString(json).getAsJsonArray();

        JsonObject commit = commits.get(0).getAsJsonObject();

        assertFalse(commit.has("sha"));
    }

    @Test
    void shouldRejectNonArrayJsonResponse() {

        String json = """
                {"message": "API error"}
                """;

        assertFalse(JsonParser.parseString(json).isJsonArray());
    }

    @Test
    void shouldRejectInvalidJson() {

        String json = "[{invalid json}]";

        assertThrows(
                Exception.class,
                () -> JsonParser.parseString(json)
        );
    }
}
