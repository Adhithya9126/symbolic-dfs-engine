# Contributing to Symbolic DFS Engine

Thank you for your interest in contributing! This project combines a "Rules as Physical Objects" logic puzzle engine with live AI graph-search visualization (DFS, BFS, A*).

## Development Setup

1. **Java 21+** (JDK 21 LTS recommended; also builds cleanly with Maven on JDK 21–27)
2. **Build & Run Tests**:
   ```bash
   mvn test
   ```
   Or with Gradle (on JDK 21):
   ```bash
   gradle test
   ```
3. **Run the Application**:
   ```bash
   mvn javafx:run
   ```

## Architecture Guidelines

- **Design Patterns**: Preserve the Command (`MoveCommand`, `HistoryManager`), Flyweight (`TileSprite`, `SpriteFactory`), Interpreter (`RuleExpression`), Observer (`Grid`/`GridRenderer`), Factory (`EntityFactory`), and Singleton (`SpriteFactory`, `GameSettings`) patterns.
- **Level Design**: All new campaign levels in `src/main/resources/levels/` must be validated by `SolverAndCampaignTest` to ensure solvability via BFS, DFS, and A*.
- **Testing**: Add JUnit 5 unit tests in `src/test/java/` for any new rules, entity interactions, or search heuristics.

## Submitting Pull Requests

1. Fork the repository and create a feature branch (`git checkout -b feature/my-feature`).
2. Ensure `mvn test` passes with zero failures.
3. Open a Pull Request describing your changes and test results.
