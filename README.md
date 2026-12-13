# Symbolic DFS Engine

> An interactive **Symbolic Rule-Manipulation Puzzle Engine** and **AI Graph-Search Visualizer (DFS · BFS · A*)** built with **Java 21+** and **JavaFX 21**.

![Java](https://img.shields.io/badge/Java-21%2B-00F0FF?style=flat-square)
![JavaFX](https://img.shields.io/badge/JavaFX-21-FF00FF?style=flat-square)
![Tests](https://img.shields.io/badge/JUnit_5-Passing-39FF14?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-FFD700?style=flat-square)

---

## 🧠 Overview: Formal AI State-Space Search Meets Symbolic Rules

**Symbolic DFS Engine** models puzzle gameplay formally as a dynamic state-space search problem $(S, A, T, G)$ where physical text blocks on a 2D grid act as an executable rule grammar. Pushing rule blocks mutates the environment's transition function $T(s, a)$ and goal predicate $G(s)$ in real time, while an integrated AI inspector visualizes how **DFS**, **BFS**, and **A\*** explore, prune, and solve the resulting state graph.

### Core AI & CS Concepts Built Into Gameplay
1. **Formal State-Space Modeling $(S, A, T, G)$**:
   - **State ($S$)**: Multi-layer 2D grid (`BACKGROUND`, `ENTITY`, `TEXT`, `OVERLAY`) + canonical collision-free state hash (`Grid.generateHash()`).
   - **Actions ($A$)**: Cardinal movements `{UP, DOWN, LEFT, RIGHT}` with atomic multi-layer chain pushing.
   - **Transition ($T(s, a)$)**: `MovementSystem` + two-phase deterministic `RuleEngine` (transformations first, properties second).
   - **Goal ($G$)**: Overlap between any entity with `Property.YOU` and any entity with `Property.WIN`.
2. **Depth-First Search (DFS / IDDFS)** (`DFSTester`):
   - Stack-based deep branch exploration with depth-aware cycle pruning (`Map<String, Integer> bestDepthVisited`), defeat dead-end pruning, and explicit backtracking trace (`BACKTRACK` steps).
   - Powers both live gameplay tracing and **Level Editor Solvability Validation**.
3. **Breadth-First Search (BFS)** (`BFSSolver`):
   - FIFO level-order expansion guaranteeing shortest optimal move sequences and powering the real-time **Hint System**.
4. **Informed A\* Heuristic Search** (`AStarSolver`):
   - Minimizes $f(n) = g(n) + h(n)$ using an admissible Manhattan distance heuristic toward `WIN` targets and incomplete `X IS _` transmutation targets—achieving up to **790× fewer expanded states** than uninformed BFS while preserving path optimality.
5. **Live Search Tree & Ghost Path Visualizer** (`SearchTreeCanvas`, `GridRenderer`):
   - Watch DFS dive, hit dead-ends (`PRUNE_DEFEAT`), detect repeated hashes (`PRUNE_CYCLE`), backtrack (`BACKTRACK`), and light up the solution path (`GOAL_FOUND`) in neon green.
   - Benchmark **DFS vs. BFS vs. A\*** side-by-side on any board state, or let the AI auto-play its solution move-by-move.

---

## 🎮 Gameplay & Features

### Dynamic Rule Engine (`IS`, `HAS`, `MAKE`)
- **Property Assignment**: `PLAYER IS YOU`, `FLAG IS WIN`, `WALL IS STOP`, `ROCK IS PUSH`, `WATER IS SINK`, `LAVA IS DEFEAT`, `KEY IS OPEN`, `DOOR IS SHUT`, `HOT`/`MELT`, `FLOAT`, `WEAK`.
- **Entity Transmutation**: `ROCK IS FLAG` transforms entities in real time and chains into `FLAG IS WIN` (respecting `X IS X` identity locks).
- **Possession & Creation**: `HAS` drops target entities on destruction; `MAKE` spawns target entities per turn.
- **Multi-Agent Control**: Control multiple `YOU` entities simultaneously (`PLAYER IS YOU` + `ROCK IS YOU`).

### Full Suite of Screens & Tools
- **Main Menu**: Animated cyberpunk graph-node canvas with quick access to Campaign, Sector Select, Level Editor & DFS Lab, and Options.
- **Gameplay View + AI Inspector**: Responsive canvas with CRT scanlines, grid coordinates `(x, y)`, active rule glow, ghost-path breadcrumbs, live search-tree visualization, and algorithm benchmarking.
- **8 Progressive Campaign Sectors**:
  1. **Boot Sector** — *State Space Basics $(S, A, T, G)$*
  2. **Push Protocol** — *Branching Factor & Chain Pushing*
  3. **Rule Breaker** — *Rule Mutation & Graph Edge Unlocking*
  4. **Parallel Agents** — *Multi-Agent Synchronous Transitions*
  5. **Hazard Pruning** — *Dead-End Pruning (`SINK` & `DEFEAT`)*
  6. **Key & Firewall** — *Subgoal Decomposition (`OPEN` / `SHUT`)*
  7. **Polymorph Kernel** — *Entity Transmutation (`X IS Y`)*
  8. **Mainframe Core** — *DFS vs. BFS vs. A\* Benchmark Labyrinth*
- **Level Editor & DFS Solvability Lab**: Paint entities and rule blocks, validate solvability live with DFS/BFS, test-play custom puzzles immediately, and import/export JSON levels.
- **Options & AI Guide**: Toggle scanlines, grid coordinates, ghost path, rule glow, auto-undo on defeat, and AI playback speed.

---

## 📊 Verified AI Solver Benchmarks (DFS vs. BFS vs. A*)

Measured across all 8 campaign sectors (`SearchBenchmarkRunner` / `SolverAndCampaignTest`):

| Sector | Name | BFS (Moves / States) | A* (Moves / States) | DFS (Moves / States) | A* Speedup vs BFS |
|---|---|---|---|---|---|
| 01 | Boot Sector | 15 / 923 | 15 / 33 | 17 / 1,029 | **28.0×** |
| 02 | Push Protocol | 13 / 3,022 | 13 / 38 | 15 / 2,686 | **79.5×** |
| 03 | Rule Breaker | 11 / 5,263 | 11 / 12 | 11 / 33 | **438.6×** |
| 04 | Parallel Agents | 7 / 89 | 7 / 8 | 11 / 15 | **11.1×** |
| 05 | Hazard Pruning | 15 / 35,653 | 15 / 45 | 17 / 9,200 | **792.3×** |
| 06 | Key & Firewall | 11 / 1,177 | 11 / 12 | 11 / 12 | **98.1×** |
| 07 | Polymorph Kernel | 10 / 1,884 | 10 / 149 | 12 / 2,593 | **12.6×** |
| 08 | Mainframe Core | 20 / 4,005 | 20 / 89 | 24 / 24,515 | **45.0×** |

Run the benchmark utility directly:
```bash
mvn test-compile exec:java -Dexec.mainClass="com.glitchgame.solver.SearchBenchmarkRunner"
```

---

## 🏗️ Software Architecture & Design Patterns

```mermaid
flowchart LR
    UI["JavaFX UI & SearchTreeCanvas"] --> Cmd["MoveCommand / HistoryManager (Command)"]
    UI --> Solvers["DFSTester · BFSSolver · AStarSolver"]
    Cmd --> Move["MovementSystem & CollisionResolver"]
    Move --> Grid["Grid (Observable Multi-Layer State)"]
    Grid --> Rules["RuleEngine & RuleParser (Interpreter)"]
    Grid --> Render["GridRenderer (Observer) & SpriteFactory (Flyweight/Singleton)"]
    Level["LevelLoader & EntityFactory (Factory)"] --> Grid
```

| Pattern | Implementation | Role |
|---|---|---|
| **Command** | `Command`, `MoveCommand`, `HistoryManager` | Unlimited undo/redo with atomic state snapshots |
| **Interpreter** | `RuleExpression`, `Is/Has/MakeRuleExpression`, `RuleParser` | Parses contiguous grid text into executable two-phase rules |
| **Observer** | `Observable`, `Observer`, `Grid`, `GridRenderer` | Decouples grid state mutations from JavaFX canvas repainting |
| **Flyweight** | `TileSprite`, `ConcreteTileSprite`, `SpriteFactory` | Shares intrinsic sprite definitions across grid tiles |
| **Factory** | `EntityFactory` | Centralized creation of `GameEntity` and `TextBlock` instances |
| **Singleton** | `SpriteFactory`, `GameSettings` | Global sprite cache and runtime visual/AI settings |

---

## 🚀 Getting Started

### Prerequisites
- **Java 21+** (JDK 21 LTS recommended; verified with Maven on JDK 21–27)
- **Maven 3.9+** (or **Gradle 8.5+** on JDK 21)

### Run with Maven (Recommended)
```bash
# Run the full JUnit 5 test suite (including campaign solvability verification)
mvn test

# Launch the JavaFX application
mvn javafx:run
```

### Run with Gradle (JDK 21)
```bash
gradle test
gradle run
```

---

## ⌨️ Controls

| Key | Action |
|---|---|
| `W A S D` / `Arrow Keys` | Move all `YOU` entities |
| `Z` | Undo last move |
| `Y` | Redo undone move |
| `H` | Compute & display optimal BFS hint |
| `R` | Restart current sector |
| `ESC` | Return to menu / editor |

---

## 📁 Project Structure

```text
src/
├── main/
│   ├── java/com/glitchgame/
│   │   ├── Main.java                 # JavaFX entry point
│   │   ├── core/entity/              # Sealed Entity hierarchy, GameEntity, TextBlock, EntityFactory
│   │   ├── core/grid/                # Multi-layer Grid, Position, Direction, GridSnapshot
│   │   ├── history/                  # HistoryManager (undo/redo stacks)
│   │   ├── level/                    # LevelData, LevelLoader (JSON), LevelManager
│   │   ├── movement/                 # MovementSystem, CollisionResolver, MoveCommand
│   │   ├── rendering/                # GridRenderer, SpriteFactory, ConcreteTileSprite
│   │   ├── rules/                    # RuleEngine, RuleParser, Is/Has/MakeRuleExpression
│   │   ├── solver/                   # DFSTester, BFSSolver, AStarSolver, SearchTelemetry, HintProvider
│   │   ├── ui/                       # MainMenu, GameView, SearchTreeCanvas, LevelSelect, LevelEditor, Options, Victory
│   │   └── util/                     # Observable, Observer, GameSettings
│   └── resources/
│       ├── levels/                   # level_01.json .. level_08.json
│       └── styles/                   # Cyberpunk CSS theme
└── test/java/com/glitchgame/         # JUnit 5 unit & AI campaign verification suites
```

---

## 📄 License

Distributed under the MIT License. See [LICENSE](LICENSE) for details.
