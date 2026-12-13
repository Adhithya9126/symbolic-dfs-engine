# Running Symbolic DFS Engine

## Prerequisites
- **Java 21+** (JDK 21 LTS recommended; verified with Maven on JDK 21–27)
- **Maven 3.9+** (or **Gradle 8.5+** on JDK 21)

## Option 1: Using Maven (Recommended)
```bash
# Run the full JUnit 5 test suite (19 tests including campaign solvability)
mvn test

# Launch the interactive JavaFX application
mvn javafx:run

# Run the CLI AI solver benchmark across all 8 sectors
mvn test-compile exec:java -Dexec.mainClass="com.glitchgame.solver.SearchBenchmarkRunner"
```

## Option 2: Using Gradle (JDK 21)
```bash
gradle test
gradle run
```

## Option 3: Using an IDE (IntelliJ IDEA / VS Code)
1. Open the repository folder as a Maven or Gradle project.
2. Select JDK 21+ as the Project SDK.
3. Run `com.glitchgame.Main`.

---

## Controls & AI Inspector Guide
- **Move**: `W A S D` or Arrow Keys
- **Undo / Redo**: `Z` / `Y`
- **Hint (BFS)**: `H`
- **Restart Sector**: `R`
- **Return to Menu / Editor**: `ESC`
- **AI Inspector Panel**: Select `DFS`, `BFS`, or `A*`, click `SOLVE & TRACE` to animate the search tree, `PLAY AI` to watch auto-solve, or `COMPARE DFS vs BFS vs A*` for live telemetry.
- **Level Editor & DFS Lab**: Left-click to paint tiles/rules, right-click to erase, resize the grid (`12x9`, `15x10`, `18x12`), validate solvability with DFS/BFS, and click `TEST PLAY >`.
