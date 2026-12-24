
package OpenSourceGuardian.src.main;

import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        boolean running = true;

        while (running) {

            displayHeader();
            displayMenu();

            System.out.print("\nEnter your choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    analyzeRepository();
                    break;

                case "2":
                    ProjectFeatures.displayFeatures();
                    break;

                case "3":
                    displayAbout();
                    break;

                case "4":
                    running = false;
                    System.out.println(
                            "\nThank you for using OpenSource Guardian!");
                    break;

                default:
                    System.out.println(
                            "\nInvalid choice! Please enter 1 to 4.");
            }

            if (running) {
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
            }
        }

        scanner.close();
    }

    private static void displayHeader() {

        System.out.println("\n==================================================");
        System.out.println("             OPENSOURCE GUARDIAN");
        System.out.println("      GitHub Repository Health Analyzer");
        System.out.println("==================================================");

        System.out.println("\nVersion : 1.0.0");
        System.out.println("Runtime : Java 26");
        System.out.println("Mode : Command Line Interface");
    }

    private static void displayMenu() {

        System.out.println("\n\n---------------- MAIN MENU ----------------");

        System.out.println("\n1. Analyze GitHub Repository");
        System.out.println("2. View Project Features");
        System.out.println("3. About OpenSource Guardian");
        System.out.println("4. Exit");

        System.out.println("\n-------------------------------------------");
    }

    private static void analyzeRepository() {

        System.out.println("\n========== REPOSITORY ANALYSIS ==========");

        System.out.print("Enter GitHub Repository URL: ");

        String url = scanner.nextLine().trim();

        if (url.isEmpty()) {
            System.out.println("Repository URL cannot be empty!");
            return;
        }

        System.out.println("\nConnecting to GitHub...");

        // Call actual GitHub Repository Analyzer
        GitHubRepositoryAnalyzer.analyze(url);
    }

    private static void displayAbout() {

        System.out.println("\n========== ABOUT OPEN SOURCE GUARDIAN ==========");

        System.out.println("OpenSource Guardian is a Java-based");
        System.out.println("GitHub Repository Health Analyzer.");

        System.out.println("\nIts goal is to help developers understand");
        System.out.println("the documentation, activity, testing and");
        System.out.println("overall health of open-source repositories.");

        System.out.println("\nDeveloped using : Java 26");
        System.out.println("Application Type : CLI");

        System.out.println("================================================");
    }
}
