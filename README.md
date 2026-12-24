# OpenSource Guardian

**GitHub Repository Health Analyzer**

OpenSource Guardian is a Java-based command-line application that analyzes public GitHub repositories and provides insights into their documentation, licensing, testing indicators, commit activity, community interactions, and overall repository health.

## Features

1. **GitHub Repository Analysis** – Retrieves repository information using the GitHub REST API.
2. **README Analysis** – Checks README documentation using basic quality indicators.
3. **License Analysis** – Detects repository license information.
4. **Test File Analysis** – Identifies potential test files and test directories.
5. **Repository Activity Analysis** – Retrieves recent commit information.
6. **Issues and Pull Requests Analysis** – Examines open and closed issues and pull requests.
7. **Repository Health Analysis** – Calculates a heuristic health score based on the collected indicators.

## Technology Stack

- Java 26
- Apache Maven
- Gson
- JUnit 5
- GitHub REST API
- Java HttpClient
- VS Code

## Requirements

Before installing the project, make sure you have:

- JDK 26 or a compatible version supporting the APIs used.
- Apache Maven 3.10.3 or compatible version.
- Git.
- Internet connection.
- A public GitHub repository URL to analyze.

## Installation

### 1. Clone the Repository

```bash
git clone https://github.com/Abhi143388/OpenSourceGuardian.git
```

### 2. Navigate to the Project Directory

```bash
cd OpenSourceGuardian
```

### 3. Build the Project

```bash
mvn clean package
```

Maven downloads the required dependencies and compiles the project.

## Running the Application

Execute the following command from the project root directory:

```bash
mvn exec:java '-Dexec.mainClass=OpenSourceGuardian.src.main.Main'
```

## Running Tests

Run the automated unit tests using:

```bash
mvn clean test
```

The project uses JUnit 5 for automated testing.

## How to Use

1. Launch the application.
2. Select **Analyze GitHub Repository** from the main menu.
3. Enter a valid public GitHub repository URL.
4. Wait for the analysis to complete.
5. Review the repository