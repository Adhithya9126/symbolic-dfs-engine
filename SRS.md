# Software Requirement Specification (SRS)
## 2D Grid-Based Logic Puzzle Game - "Rules as Physical Objects"

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Project Code Name:** Glitch in the System

---

## 1. Introduction

### 1.1 Purpose
This document specifies the functional and non-functional requirements for a 2D grid-based logic puzzle game where the core mechanic revolves around "Rules as Physical Objects". The game allows players to manipulate text blocks on a grid to dynamically alter game rules in real-time.

### 1.2 Scope
The system shall implement a turn-based puzzle game engine featuring:
- Dynamic rule interpretation from grid-based text arrangements
- Real-time entity property changes based on active rules
- A solvability analysis system using graph search algorithms
- Complete move history with undo/redo capabilities

### 1.3 Definitions and Acronyms
- **SRS**: Software Requirement Specification
- **BFS**: Breadth-First Search
- **DFS**: Depth-First Search
- **Entity**: Any game object that occupies grid cells
- **Text Block**: A special entity type representing words (Subjects, Verbs, Properties)
- **Rule**: A horizontal or vertical sentence formed by text blocks (e.g., "FLAG IS WIN")

---

## 2. Overall Description

### 2.1 Product Perspective
The game is a standalone desktop application inspired by the innovative mechanics of "Baba Is You" but with a cyberpunk "Neon Noir" aesthetic. Players manipulate the rules of the game world by physically moving text blocks to form logical sentences.

### 2.2 Product Functions
- **Grid-based gameplay**: All game objects exist on a 2D grid with multiple layers
- **Dynamic rule parsing**: The game interprets text arrangements as executable rules
- **Entity transformation**: Objects change behavior and appearance based on active rules
- **Puzzle solving**: Players must reach win conditions by manipulating rules and entities
- **Level progression**: Multiple pre-designed levels with increasing complexity
- **Level editor**: Users can create and share custom levels

### 2.3 User Characteristics
- **Primary Audience**: Logic puzzle enthusiasts, ages 12+
- **Skill Level**: No programming knowledge required, but abstract thinking is beneficial
- **Accessibility**: Keyboard-only controls with optional gamepad support

---

## 3. Functional Requirements

### 3.1 Grid System (FR-GRID)

#### FR-GRID-01: Grid Structure
**Priority:** Critical  
**Description:** The system shall maintain a 2D grid of configurable dimensions (minimum 10×10, maximum 50×50).

**Specifications:**
- Each grid cell must support multiple object layers:
  - **Background Layer**: Terrain tiles (floor, grass, water, etc.)
  - **Text Layer**: Text block objects (PLAYER, IS, WIN, etc.)
  - **Entity Layer**: Game objects (player character, rocks, walls, etc.)
  - **Overlay Layer**: Visual effects (glitch effects, particle systems)
- Grid coordinates shall be zero-indexed using (x, y) notation
- The system shall enforce a maximum of one entity per layer per cell

#### FR-GRID-02: Grid Initialization
**Priority:** Critical  
**Description:** The system shall load level data from configuration files and populate the grid accordingly.

**Specifications:**
- Support JSON or custom text-based level format
- Validate level data for structural integrity before loading
- Report specific errors if level data is malformed

#### FR-GRID-03: Grid Persistence
**Priority:** High  
**Description:** The system shall save and restore grid state for save/load functionality.

**Specifications:**
- Serialize complete grid state including all layers
- Preserve rule state and entity properties
- Support multiple save slots (minimum 5)

---

### 3.2 Rule Parsing Engine (FR-RULE)

#### FR-RULE-01: Text Block Detection
**Priority:** Critical  
**Description:** After each player move, the system shall scan the entire grid to identify text blocks and their positions.

**Specifications:**
- Scan all grid cells in the Text Layer
- Identify three types of text blocks:
  - **Subjects** (nouns): PLAYER, WALL, ROCK, FLAG, etc.
  - **Verbs** (operators): IS, HAS, MAKE, etc.
  - **Properties** (adjectives/states): WIN, STOP, PUSH, YOU, DEFEAT, etc.

#### FR-RULE-02: Sentence Formation
**Priority:** Critical  
**Description:** The system shall identify valid sentences from adjacent text blocks in horizontal and vertical directions.

**Specifications:**
- A valid sentence must follow the pattern: SUBJECT + VERB + PROPERTY/SUBJECT
- Examples:
  - `FLAG IS WIN` (Property assignment)
  - `WALL IS STOP` (Collision behavior)
  - `ROCK IS PUSH` (Interaction behavior)
  - `PLAYER IS YOU` (Player control assignment)
- Sentences must be contiguous (no gaps between words)
- Support multiple sentences with shared words (e.g., cross-shaped arrangements)

#### FR-RULE-03: Rule Interpretation
**Priority:** Critical  
**Description:** The system shall parse valid sentences and convert them into executable game rules.

**Specifications:**
- Maintain a dynamic rule set that updates after every move
- Apply rules in order of discovery (top-to-bottom, left-to-right)
- Handle rule conflicts (later rules override earlier ones)
- Support the following rule types:

| Verb | Property Type | Effect |
|------|---------------|---------|
| IS   | YOU           | Player gains control of this entity type |
| IS   | WIN           | Touching this entity triggers victory |
| IS   | DEFEAT        | Touching this entity triggers failure |
| IS   | STOP          | Entity blocks movement |
| IS   | PUSH          | Entity can be pushed |
| IS   | [SUBJECT]     | Transformation: all entities of type A become type B |
| IS   | SINK          | Entity destroys itself and one other entity on contact |
| IS   | HOT/MELT      | Hot entities destroy MELT entities |
| HAS  | [SUBJECT]     | Entity spawns another entity |

#### FR-RULE-04: Rule Application
**Priority:** Critical  
**Description:** The system shall apply all active rules to entities immediately after rule parsing completes.

**Specifications:**
- Transform entities based on "IS [SUBJECT]" rules
- Update collision behaviors based on STOP/PUSH rules
- Update control scheme based on "IS YOU" rules
- Highlight or visually indicate rule changes with glitch effects

---

### 3.3 Entity Management (FR-ENTITY)

#### FR-ENTITY-01: Entity Types
**Priority:** Critical  
**Description:** The system shall support a configurable set of entity types with unique visual representations.

**Specifications:**
- Minimum entity types: PLAYER, WALL, ROCK, FLAG, WATER, LAVA
- Each entity type must have:
  - Unique sprite/texture
  - Default properties (e.g., WALL defaults to STOP)
  - Layer assignment (entity layer by default)

#### FR-ENTITY-02: Dynamic Property Assignment
**Priority:** Critical  
**Description:** Entities shall dynamically receive properties based on active rules.

**Specifications:**
- Properties are not permanent; they exist only while the rule is active
- An entity can have multiple properties simultaneously
- Property removal: When a rule is broken (text blocks separated), properties are immediately revoked

#### FR-ENTITY-03: Entity Transformation
**Priority:** High  
**Description:** The system shall support entity type transformation via "IS [SUBJECT]" rules.

**Specifications:**
- Example: If "ROCK IS FLAG" is active, all rocks become flags
- Transformation is reversible: breaking the rule reverts entities
- Preserve entity position during transformation
- Play transformation animation/effect

#### FR-ENTITY-04: Entity Destruction
**Priority:** High  
**Description:** The system shall handle entity removal based on SINK, DEFEAT, and interaction rules.

**Specifications:**
- SINK: When two entities with one having SINK property occupy the same cell, both are destroyed
- HOT/MELT: HOT entities destroy MELT entities on contact
- DEFEAT: Entities with DEFEAT destroy YOU entities on contact

---

### 3.4 Movement Logic (FR-MOVE)

#### FR-MOVE-01: Turn-Based System
**Priority:** Critical  
**Description:** The system shall implement turn-based movement where one player input equals one game turn.

**Specifications:**
- Accept directional input: UP, DOWN, LEFT, RIGHT
- Process all "YOU" entity movements simultaneously in one turn
- After player movement, process secondary movements (falling objects, etc.)
- Update rules after all movements complete

#### FR-MOVE-02: Collision Detection
**Priority:** Critical  
**Description:** The system shall enforce collision rules based on active properties.

**Specifications:**
- **STOP**: Entity cannot be entered or pushed
- **PUSH**: Entity moves with the player if possible
- **OPEN/SHUT**: SHUT entities block movement unless YOU entity has OPEN property
- **Chain pushing**: Allow pushing multiple PUSH entities in a line
- **Push limit**: Prevent pushing if any entity in the chain would collide with STOP

#### FR-MOVE-03: Multi-Entity Control
**Priority:** High  
**Description:** When multiple entity types have the "YOU" property, all shall move simultaneously with player input.

**Specifications:**
- All YOU entities attempt to move in the input direction
- If any YOU entity cannot move (blocked by STOP), none of them move
- Example: If both PLAYER and ROCK have YOU property, pressing RIGHT moves both right simultaneously

#### FR-MOVE-04: Movement Validation
**Priority:** Critical  
**Description:** The system shall validate all movements before execution.

**Specifications:**
- Check boundary conditions (grid edges)
- Verify collision rules
- Ensure no illegal states result from the move
- Reject invalid moves with visual feedback

---

### 3.5 Graph Search Hint System (FR-HINT)

#### FR-HINT-01: Solvability Analysis
**Priority:** Medium  
**Description:** The system shall implement a background BFS worker that determines if the current game state can reach a WIN condition.

**Specifications:**
- Run BFS analysis after each move (asynchronously if possible)
- Search state space: (grid state, active rules)
- Goal state: Any configuration where a YOU entity occupies the same cell as a WIN entity
- Maximum search depth: configurable (default 100 moves)
- Timeout: maximum 5 seconds for analysis

#### FR-HINT-02: Hint Visualization
**Priority:** Low  
**Description:** If the player requests a hint, the system shall display the next optimal move.

**Specifications:**
- Extract first move from shortest path found by BFS
- Highlight the entity to move and direction
- Option to show full solution path (with spoiler warning)

#### FR-HINT-03: Unsolvable Detection
**Priority:** Medium  
**Description:** The system shall detect when a level becomes unsolvable from the current state.

**Specifications:**
- If BFS finds no path to victory, display "Unsolvable State" indicator
- Offer undo option to return to a solvable state
- Track which move made the level unsolvable

---

### 3.6 Undo/Redo Stack (FR-UNDO)

#### FR-UNDO-01: Move History
**Priority:** Critical  
**Description:** The system shall maintain a complete history of game states for undo functionality.

**Specifications:**
- Store snapshots after each valid move
- Include: grid state, active rules, entity positions and properties
- Use Command Pattern for implementation
- Maximum history depth: 1000 moves (configurable)

#### FR-UNDO-02: Undo Operation
**Priority:** Critical  
**Description:** Players shall be able to undo moves to restore previous game states.

**Specifications:**
- Keybind: 'Z' or Ctrl+Z
- Restore complete game state including visual effects
- Display move counter decrement
- No limit on consecutive undos (up to history depth)

#### FR-UNDO-03: Redo Operation
**Priority:** High  
**Description:** Players shall be able to redo moves after undoing.

**Specifications:**
- Keybind: 'Y' or Ctrl+Y
- Replay the previously undone move
- Clear redo stack when a new move is made

#### FR-UNDO-04: History Persistence
**Priority:** Medium  
**Description:** The undo history shall be preserved in save files.

**Specifications:**
- Save complete move history (or last N moves)
- Restore undo/redo capability when loading a save

---

## 4. Non-Functional Requirements

### 4.1 Performance (NFR-PERF)

#### NFR-PERF-01: Frame Rate
The game shall maintain a minimum of 60 FPS during normal gameplay on systems meeting minimum specifications.

#### NFR-PERF-02: Input Responsiveness
The system shall respond to player input within 16ms (one frame at 60 FPS).

#### NFR-PERF-03: Rule Parsing Performance
Rule parsing and application shall complete within 100ms for grids up to 50×50.

### 4.2 Usability (NFR-USE)

#### NFR-USE-01: Learning Curve
New players shall be able to understand basic mechanics within the first 3 tutorial levels (approximately 5-10 minutes).

#### NFR-USE-02: Visual Feedback
All state changes (rule activation, entity transformation, win/loss) shall have clear visual and audio feedback.

#### NFR-USE-03: Accessibility
- Support colorblind modes with alternative visual indicators
- Allow remapping of all keyboard controls
- Provide text-to-speech option for UI elements

### 4.3 Reliability (NFR-REL)

#### NFR-REL-01: Crash Prevention
The game shall handle all invalid level data gracefully without crashing.

#### NFR-REL-02: Save Data Integrity
The system shall validate save files and prevent corruption through checksums.

#### NFR-REL-03: Determinism
Given identical inputs, the game shall produce identical outputs (no randomness in core mechanics).

### 4.4 Maintainability (NFR-MAINT)

#### NFR-MAINT-01: Code Documentation
All public APIs shall have comprehensive Javadoc documentation.

#### NFR-MAINT-02: Design Patterns
The codebase shall implement established design patterns (Command, Observer, Flyweight, Interpreter) for maintainability.

#### NFR-MAINT-03: Modularity
Game components (Grid, RuleEngine, EntityManager, Renderer) shall be loosely coupled and independently testable.

---

## 5. System Constraints

### 5.1 Technical Constraints
- **Platform**: Desktop only (Windows, macOS, Linux)
- **Language**: Java 21 or higher
- **Memory**: Maximum 512MB RAM usage during gameplay
- **Storage**: Maximum 100MB installation size (excluding user-created levels)

### 5.2 Design Constraints
- Must use Object-Oriented Design Patterns as specified in technical architecture
- Must support keyboard-only control scheme
- Must be playable offline (no internet required)

---

## 6. Acceptance Criteria

### 6.1 Core Gameplay
- [ ] Player can complete all 30 tutorial/main levels
- [ ] Rule system correctly interprets all standard rule types
- [ ] Undo/redo works flawlessly for at least 100 consecutive moves
- [ ] No crashes during 1 hour of continuous gameplay

### 6.2 Level Editor
- [ ] Users can create custom levels with all available entities
- [ ] Levels can be saved, loaded, and shared as files
- [ ] Invalid levels are detected and reported with clear error messages

### 6.3 Performance
- [ ] Game maintains 60 FPS on minimum spec hardware
- [ ] BFS hint system returns results within 5 seconds for complex levels
- [ ] Load time for any level is under 2 seconds

---

## 7. Appendix

### 7.1 Example Rule Combinations
```
Scenario 1: Basic Win Condition
  PLAYER IS YOU
  FLAG IS WIN
  Result: Player controls PLAYER entity; touching FLAG wins the level

Scenario 2: Entity Transformation
  WALL IS ROCK
  ROCK IS PUSH
  Result: All walls become rocks, all rocks become pushable

Scenario 3: Multi-Control
  PLAYER IS YOU
  ROCK IS YOU
  Result: Player controls both PLAYER and ROCK entities simultaneously

Scenario 4: Conditional Destruction
  LAVA IS HOT
  PLAYER IS MELT
  Result: Touching lava destroys the player

Scenario 5: Recursive Transformation
  TEXT_WALL IS WALL
  WALL IS PUSH
  Result: The text block "WALL" becomes a wall entity, which becomes pushable
```

### 7.2 Grid Representation Example
```
Level: "Introduction to IS"
Grid (15×10):

┌─────────────────────────────────┐
│ WALL WALL WALL WALL WALL WALL   │
│ WALL PLAYER IS YOU . . WALL     │
│ WALL . . . . . WALL             │
│ WALL . ROCK . . . WALL          │
│ WALL . . . FLAG IS WIN WALL     │
│ WALL . . . . . WALL             │
│ WALL WALL WALL WALL WALL WALL   │
└─────────────────────────────────┘

Active Rules:
1. PLAYER IS YOU (controls player character)
2. FLAG IS WIN (touching flag wins)

Solution: Push ROCK onto FLAG position, then push ROCK text to break "PLAYER IS YOU",
          form "ROCK IS YOU", control rock to FLAG.
```

---

**End of Software Requirement Specification**
