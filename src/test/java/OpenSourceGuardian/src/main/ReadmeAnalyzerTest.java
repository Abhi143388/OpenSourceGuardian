
package OpenSourceGuardian.src.main;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class ReadmeAnalyzerTest {

    @Test
    void shouldGiveFullScoreWhenAllReadmeSectionsArePresent() {

        String readme = """
                # OpenSource Guardian

                This project analyzes GitHub repositories and evaluates their health.

                ## Features
                Provides repository analysis and documentation checks.

                ## Installation
                Clone the repository and run mvn clean package.

                ## Usage
                Run the application and enter a GitHub repository URL.

                ## Contributing
                Contributions are welcome.

                ## License
                This project uses the MIT License.

                ```java
                System.out.println("Hello World");
                ```
                """ + " additional documentation".repeat(40);

        RepositoryAnalysisResult result = new RepositoryAnalysisResult();

        String output = captureOutput(() ->
                ReadmeAnalyzer.displayReport(readme, result)
        );

        assertTrue(result.readmeAnalyzed);
        assertEquals(100, result.readmeScore);

        assertTrue(output.contains("Headings: Present"));
        assertTrue(output.contains("Installation / Setup Instructions: Present"));
        assertTrue(output.contains("Usage Instructions: Present"));
        assertTrue(output.contains("Features Section: Present"));
        assertTrue(output.contains("Contribution Guidelines: Present"));
        assertTrue(output.contains("License Information: Present"));
        assertTrue(output.contains("Code Examples: Present"));
    }

    @Test
    void shouldGiveZeroScoreWhenNoReadmeSectionsArePresent() {

        String readme = "This is a simple README without recognized sections.";

        RepositoryAnalysisResult result = new RepositoryAnalysisResult();

        String output = captureOutput(() ->
                ReadmeAnalyzer.displayReport(readme, result)
        );

        assertTrue(result.readmeAnalyzed);
        assertEquals(0, result.readmeScore);
        assertTrue(output.contains("README Checklist Score: 0/100"));
    }

    @Test
    void shouldHandleEmptyReadme() {

        RepositoryAnalysisResult result = new RepositoryAnalysisResult();

        String output = captureOutput(() ->
                ReadmeAnalyzer.displayReport("", result)
        );

        assertTrue(result.readmeAnalyzed);
        assertEquals(0, result.readmeScore);
        assertTrue(output.contains("Word Count: 0"));
    }

    private String captureOutput(Runnable action) {

        PrintStream originalOut = System.out;
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try (PrintStream testOut = new PrintStream(
                outputStream, true, StandardCharsets.UTF_8)) {

            System.setOut(testOut);
            action.run();

        } finally {
            System.setOut(originalOut);
        }

        return outputStream.toString(StandardCharsets.UTF_8);
    }
}
