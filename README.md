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
- GitHub REST API
- Java HttpClient
- Java Regular Expressions
- VS Code

## Requirements

- Java Development Kit (JDK) 26 or compatible version supporting the APIs used.
- Internet connection.
- A public GitHub repository URL to analyze.

## How to Run

Clone the repository:

```bash
git clone https://github.com/Abhi143388/OpenSourceGuardian.git
```

Navigate to the project directory:

```bash
cd OpenSourceGuardian
```

Compile the source files:

```bash
javac -d out src/main/*.java
```

Run the application:

```bash
java -cp out OpenSourceGuardian.src.main.Main
```

## How to Use

1. Launch the application.
2. Select **Analyze GitHub Repository** from the main menu.
3. Enter a valid public GitHub repository URL.
4. Wait for the analysis to complete.
5. Review the repository details and health report.

## Repository Health Score

The application currently evaluates five categories:

| Category | Maximum Score |
|---|---:|
| README Documentation | 25 |
| License Availability | 15 |
| Test File Indicators | 20 |
| Commit History Indicator | 20 |
| Community Interaction Indicator | 20 |
| **Total** | **100** |

The health score is a heuristic indicator, not an official GitHub quality rating or an industry-standard assessment.

## Current Limitations

- README quality is evaluated using basic indicators.
- Test file detection does not measure test coverage or execution.
- Commit analysis retrieves a limited number of recent commits.
- Issues and pull request retrieval is limited by API pagination.
- Repository activity indicators do not independently prove active maintenance or collaboration.
- The application currently uses basic regular-expression-based JSON extraction.

## Project Status

Version: **1.0.0**

Status: Initial development version.

## Future Improvements

- More reliable JSON parsing.
- Improved README quality evaluation.
- Better test detection.
- Commit recency analysis.
- Pagination support.
- More detailed repository health reports.

## Contributing

Contributions, suggestions, bug reports, and improvements are welcome.

Please open an issue before making significant changes.

## License

This project is licensed under the MIT License. See the `LICENSE` file for details.

---

**OpenSource Guardian – Helping developers understand GitHub repository health.**