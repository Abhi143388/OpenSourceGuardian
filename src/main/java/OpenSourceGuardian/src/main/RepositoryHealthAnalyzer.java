
package OpenSourceGuardian.src.main;

public class RepositoryHealthAnalyzer {

    public static void analyze(RepositoryAnalysisResult result) {

        System.out.println("\n========== REPOSITORY HEALTH SCORE ==========");

        int totalEarned = 0;
        int totalAvailable = 0;

        if (result.readmeAnalyzed) {
            int score = (result.readmeScore * 25) / 100;
            totalEarned += score;
            totalAvailable += 25;
            System.out.println("README Documentation: " + score + "/25");
        } else {
            System.out.println("README Documentation: Not available");
        }

        if (result.licenseAnalyzed) {
            int score = result.licenseDetected ? 15 : 0;
            totalEarned += score;
            totalAvailable += 15;
            System.out.println("License Availability: " + score + "/15");
        } else {
            System.out.println("License Availability: Not available");
        }

        if (result.testAnalysisCompleted) {
            int score = result.testFilesFound > 0 ? 20 : 0;
            totalEarned += score;
            totalAvailable += 20;
            System.out.println("Test File Indicators: " + score + "/20");
        } else {
            System.out.println("Test File Indicators: Not available");
        }

        if (result.activityAnalysisCompleted) {
            int score = result.recentCommits > 0 ? 20 : 0;
            totalEarned += score;
            totalAvailable += 20;
            System.out.println("Commit History Indicator: " + score + "/20");
        } else {
            System.out.println("Commit History Indicator: Not available");
        }

        if (result.issuesAnalysisCompleted) {
            int interactions = result.totalIssues + result.totalPullRequests;
            int score = interactions > 0 ? 20 : 10;
            totalEarned += score;
            totalAvailable += 20;
            System.out.println("Community Interaction Indicator: " + score + "/20");
        } else {
            System.out.println("Community Interaction Indicator: Not available");
        }

        System.out.println("---------------------------------------------");

        if (totalAvailable == 0) {
            System.out.println("Repository Health Score: Not available");
        } else {
            int finalScore = (totalEarned * 100) / totalAvailable;

            System.out.println("Points Earned: " + totalEarned + "/" + totalAvailable);
            System.out.println("Repository Health Score: " + finalScore + "/100");
            System.out.println("Health Indicator: " + getHealthLabel(finalScore));
        }

        System.out.println("---------------------------------------------");
        System.out.println("Important Notes:");
        System.out.println("- This is a heuristic health indicator.");
        System.out.println("- Test file detection does not measure coverage.");
        System.out.println("- Commit count does not prove recent maintenance.");
        System.out.println("- Issues and PR counts do not prove collaboration.");
        System.out.println("- Unavailable categories are excluded.");
        System.out.println("=============================================");
    }

    private static String getHealthLabel(int score) {

        if (score >= 80)
            return "Strong Indicators";
        else if (score >= 60)
            return "Moderate Indicators";
        else if (score >= 40)
            return "Needs Improvement";
        else
            return "Significant Improvements Needed";
    }
}
