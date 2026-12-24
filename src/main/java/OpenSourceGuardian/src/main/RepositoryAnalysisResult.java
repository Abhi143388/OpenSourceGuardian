
package OpenSourceGuardian.src.main;

public class RepositoryAnalysisResult {

    public boolean readmeAnalyzed;
    public int readmeScore;

    public boolean licenseAnalyzed;
    public boolean licenseDetected;

    public boolean testAnalysisCompleted;
    public int testFilesFound;

    public boolean activityAnalysisCompleted;
    public int recentCommits;

    public boolean issuesAnalysisCompleted;
    public int totalIssues;
    public int totalPullRequests;
}
