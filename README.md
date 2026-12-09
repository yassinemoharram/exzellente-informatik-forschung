<img width="1257" height="700" alt="image" src="https://github.com/user-attachments/assets/bdf4fd56-4296-4a7f-97f6-a18d38429d88" /># Exzellente Informatik-Forschung

**A Digital Strategy Card Game | Software Engineering Lab (SoPra) | TU Dortmund University**

A turn-based strategy card game developed collaboratively as part of the **Software Engineering Lab (Softwarepraktikum)** at the Faculty of Computer Science, TU Dortmund University.

The project focuses on object-oriented software development, layered architecture, graphical user interfaces, automated testing, and collaborative development using agile methodologies.

<img width="1257" height="700" alt="image" src="https://github.com/user-attachments/assets/70c33c73-1c7a-49f0-9c7f-6498f3dd5823" />


## Project Overview

**Exzellente Informatik-Forschung** is a competitive digital strategy card game in which players build academic research strategies, manage resources, develop research projects, and compete for scientific excellence.

Players make strategic decisions to improve their research performance, collect resources, and earn points through different in-game actions.

The game combines turn-based mechanics, card management, resource management, and strategic decision-making.

The application was developed as a team project, following software engineering principles and agile development practices.

## Key Features

- **Turn-Based Gameplay:** Players take turns performing actions and making strategic decisions.
- **Interactive Graphical User Interface:** A desktop interface for interacting with the game, cards, and player actions.
- **Card Management:** Players manage cards and use them to perform research-related actions.
- **Research Management:** Strategic management of research activities and available resources.
- **Action Logging:** A text-based log records important player actions during gameplay.
- **Game State Management:** Centralized handling of the current game, players, and game progression.
- **Scoring System:** Evaluation of player performance according to the game rules.
- **Automated Unit Testing:** Tests verify application behavior and help prevent regressions.
- **GUI Refresh Mechanism:** Changes in the game state trigger updates to relevant interface components.

## Technologies & Tools

| Technology | Purpose |
|---|---|
| Kotlin 2.3.0 | Main programming language |
| Java / JVM | Runtime environment |
| BGW GUI Framework | Desktop graphical user interface |
| Gradle | Build automation and dependency management |
| JUnit 5 | Automated unit testing |
| Detekt | Static code analysis and code quality |
| Git | Version control |
| GitLab | Team collaboration, branches, and merge requests |
| GitLab CI/CD | Automated integration and build workflows |
| UML | Software architecture and class modeling |
| Scrum | Agile project management |

## Software Architecture

The project follows a layered software architecture that separates game data, application logic, and graphical presentation.

### 1. Entity Layer

Contains the core game entities and data models.

Responsibilities include:

- Representing players, cards, and research-related objects.
- Maintaining information about the game state.
- Modeling relationships between game entities.

### 2. Service Layer

Contains the core application logic and coordinates game actions.

Important components include:

- `RootService` – Central access point to application services and the current game state.
- `GameService` – Handles game initialization, progression, and game-related operations.
- `PlayerActionService` – Handles player actions and their effects on the game.
- `ActionLogService` – Maintains a chronological record of game actions.

The service layer separates business logic from the graphical interface.

### 3. GUI Layer

Provides the graphical interface through which players interact with the application.

Responsibilities include:

- Displaying the game board and cards.
- Handling user interactions.
- Presenting player information and game progression.
- Showing the action log.
- Updating interface components when game data changes.

### 4. Test Layer

Contains automated tests for verifying the correctness of application functionality.

Testing focuses on expected behavior, invalid operations, and game state changes.

## My Contributions

My individual contributions to this team project focused primarily on **service-layer development, action logging, GUI integration, automated testing, and code quality**.

### Action Logging System

- Designed and implemented the `ActionLogService` to maintain a chronological history of important player actions.
- Implemented functionality for storing and managing action log entries.
- Connected the action logging functionality with the central `RootService`.
- Worked on the integration of the action log into the graphical interface.
- Supported the presentation of player actions through an interactive log component.

### Service and GUI Integration

- Worked with the `Refreshable` mechanism to coordinate updates between the service and GUI layers.
- Implemented and integrated refresh callbacks for relevant application changes.
- Contributed to maintaining consistency between the game state and the graphical representation.

### Automated Testing and Code Quality

- Developed and extended automated unit tests to verify application behavior.
- Tested service functionality and changes in game state.
- Improved Kotlin code documentation using KDoc.
- Addressed Detekt findings and improved code structure and maintainability.
- Used Gradle to run automated tests and static code analysis.

### Collaborative Software Development

- Worked with feature branches and merge requests in GitLab.
- Participated in code reviews and implemented review feedback.
- Collaborated with team members on implementation and integration tasks.
- Participated in sprint planning, sprint reviews, and retrospectives.
- Followed team-based development workflows and coding conventions.

These contributions provided practical experience in building and maintaining a Kotlin application within a collaborative software development environment.

## Testing and Quality Assurance

Automated testing was an important part of the development process.

The project uses unit tests to verify individual components and ensure that changes do not introduce unexpected behavior.

**Testing activities included:**

- Verifying service-layer functionality.
- Checking expected behavior and invalid operations.
- Testing changes to the game state.
- Running automated tests with Gradle.
- Reviewing code quality with Detekt.
- Improving maintainability through documentation and code reviews.

The project also used GitLab-based development workflows to support continuous integration and collaborative verification.

## Getting Started

### Requirements

To build and run the project, you need:

- A compatible Java Development Kit (JDK)
- Git
- IntelliJ IDEA (recommended)

The required Java version should be verified against the Gradle build configuration.

### Clone the Repository

```bash
git clone https://github.com/yassinemoharram/exzellente-informatik-forschung.git
cd exzellente-informatik-forschung
```

### Run the Application

**Windows (PowerShell):**

```powershell
.\gradlew.bat run
```

**Linux / macOS:**

```bash
./gradlew run
```

### Run Automated Tests

**Windows:**

```powershell
.\gradlew.bat test
```

**Linux / macOS:**

```bash
./gradlew test
```

### Run Static Code Analysis

**Windows:**

```powershell
.\gradlew.bat detekt
```

**Linux / macOS:**

```bash
./gradlew detekt
```

## Development Workflow

The team followed an agile software development workflow based on Scrum principles.

The development process included:

1. Defining requirements through user stories.
2. Organizing tasks in a product backlog.
3. Planning and implementing features during sprints.
4. Developing functionality in separate Git branches.
5. Creating merge requests for code integration.
6. Reviewing code and addressing feedback.
7. Running automated tests and static code analysis.
8. Integrating reviewed changes into the main development branch.

This workflow supported collaboration, traceability, and continuous improvement throughout the project.

## Skills and Learning Outcomes

Through this project, I gained and strengthened practical experience in:

- Object-oriented programming with Kotlin.
- Layered software architecture and separation of concerns.
- Service-oriented application logic.
- Graphical user interface integration.
- Automated software testing.
- Code documentation and maintainability.
- Git-based version control.
- Code reviews and collaborative development.
- Agile software engineering methodologies.
- Debugging and problem-solving in a team environment.

## Academic Context

| Category | Details |
|---|---|
| University | TU Dortmund University |
| Faculty | Faculty of Computer Science |
| Module | Software Engineering Lab (Softwarepraktikum) |
| Semester | Winter Semester 2026/27 |
| Project | Team Project 1 |
| Development Approach | Agile team-based software development |
| Programming Language | Kotlin |

## Acknowledgments

This project was developed collaboratively by a student team as part of the Software Engineering Lab at TU Dortmund University.

The repository contains contributions from multiple team members and represents a collective development effort.

The **My Contributions** section highlights my individual responsibilities and technical contributions within the team.

Special thanks to my teammates and the SoPra teaching team for their collaboration, code reviews, guidance, and feedback.

---

**Academic Team Project – TU Dortmund University | Winter Semester 2026/27**
