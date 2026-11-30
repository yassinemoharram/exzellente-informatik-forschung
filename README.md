# Exzellente Informatik-Forschung

A digital strategy card game developed as part of the Software Engineering Lab (SoPra) at the Faculty of Computer Science, TU Dortmund University.

## Project Overview

Exzellente Informatik-Forschung is a competitive card game in which players develop research strategies, advance scientific research, publish findings, and compete for academic excellence.

The project was developed collaboratively in a team using agile software development practices.

## Features

- Interactive graphical user interface
- Turn-based gameplay
- Research and resource management
- Card management and publication mechanics
- Player action logging
- Game rules and scoring system
- Automated unit testing

## Technologies & Tools

| Technology | Purpose |
|---|---|
| Kotlin 2.3.0 | Programming language |
| Java 11 | JVM toolchain |
| BGW GUI 0.11 | Graphical user interface |
| Gradle | Build and dependency management |
| JUnit 5 | Unit testing |
| Detekt | Static code analysis |
| Git & GitLab | Version control |
| GitLab CI/CD | Continuous integration |
| UML | Software architecture and modeling |
| Scrum | Agile project management |

## Software Architecture

The project follows a layered architecture:

- **Entity Layer:** Game entities and data models.
- **Service Layer:** Game logic, player actions, and state management.
- **GUI Layer:** User interface and interaction.
- **Test Layer:** Automated verification of application behavior.

## My Contributions

My individual contributions to this team project include:

- Design and implementation of the ActionLogService.
- Development of the graphical action log component.
- Integration of the action log into the game interface.
- Implementation of automated unit tests.
- Work on the refresh mechanism between service and GUI layers.
- Improvement of code documentation using KDoc.
- Code quality improvements and Detekt fixes.
- Collaboration through Git branches, merge requests, and code reviews.
- Participation in sprint planning and retrospectives.

## Getting Started

### Requirements

- JDK 11
- Git
- IntelliJ IDEA (recommended)

### Run the application

Windows:

```bash
.\gradlew.bat run
```

Linux / macOS:

```bash
./gradlew run
```

### Run automated tests

```bash
./gradlew test
```

### Static code analysis

```bash
./gradlew detekt
```

## Project Management

The project was developed using agile software engineering practices, including:

- User stories and product backlog
- Sprint planning
- Task-based development
- Merge requests and code reviews
- Continuous integration
- Sprint reviews and retrospectives

## Academic Context

- **University:** TU Dortmund University
- **Faculty:** Faculty of Computer Science
- **Module:** Software Engineering Lab (Softwarepraktikum)
- **Semester:** Winter Semester 2026/27
- **Project:** Team Project 1

## Acknowledgments

This project was developed collaboratively as part of an academic team. The repository contains contributions from multiple team members and is not an individual software project.