
package OpenSourceGuardian.src.main;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LicenseAnalyzer {

    public static void analyze(
            String json,
            RepositoryAnalysisResult result) {

        System.out.println("\n========== LICENSE ANALYSIS ==========");

        Pattern licensePattern = Pattern.compile(
                "\"license\"\\s*:\\s*\\{(.*?)\\}",
                Pattern.DOTALL
        );

        Matcher licenseMatcher = licensePattern.matcher(json);

        if (licenseMatcher.find()) {

            String licenseObject = licenseMatcher.group(1);

            String licenseName = extractValue(licenseObject, "name");
            String licenseKey = extractValue(licenseObject, "key");
            String spdxId = extractValue(licenseObject, "spdx_id");

            System.out.println("License Name: " + licenseName);
            System.out.println("License Key: " + licenseKey);
            System.out.println("SPDX ID: " + spdxId);

            // Store license analysis results
            result.licenseAnalyzed = true;

            result.licenseDetected =
                    !"Not available".equals(licenseName)
                    || !"Not available".equals(spdxId);

        } else {

            System.out.println("License: Not available");

            // Analysis completed, but no license was detected
            result.licenseAnalyzed = true;
            result.licenseDetected = false;
        }

        System.out.println("======================================");
    }

    private static String extractValue(String json, String key) {

        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(key)
                + "\"\\s*:\\s*\"(.*?)\""
        );

        Matcher matcher = pattern.matcher(json);

        if (matcher.find()) {
            return matcher.group(1);
        }

        return "Not available";
    }
}
