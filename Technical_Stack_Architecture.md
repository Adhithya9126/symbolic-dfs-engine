# Technical Stack & Architecture Document
## 2D Grid-Based Logic Puzzle Game
### Java Design Patterns Implementation Guide

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Target Language:** Java 21  
**Architecture Focus:** Object-Oriented Design Patterns

---

## 1. Technology Stack Overview

### 1.1 Core Technologies

| Component | Technology | Version | Justification |
|-----------|-----------|---------|---------------|
| **Programming Language** | Java | 21 LTS | Modern features (Records, Pattern Matching), enterprise-grade stability |
| **Graphics Framework** | JavaFX | 21+ | Hardware-accelerated 2D rendering, mature UI toolkit, Scene Graph |
| **Alternative Graphics** | LibGDX | 1.12+ | Lightweight, performance-focused (fallback option) |
| **Build Tool** | Gradle | 8.5+ | Modern, flexible, better performance than Maven |
| **Testing Framework** | JUnit | 5.10+ | Industry standard for Java unit testing |
| **Logging** | SLF4J + Logback | 2.0+ | Flexible logging abstraction |
| **JSON Processing** | Gson / Jackson | 2.10+ | Level file serialization/deserialization |

### 1.2 Development Tools

| Tool | Purpose |
|------|---------|
| **IntelliJ IDEA** | Primary IDE (Community or Ultimate) |
| **Git** | Version control |
| **Scene Builder** | JavaFX UI layout design (optional) |
| **Tiled Map Editor** | Level design tool (export to JSON) |
| **JProfiler / VisualVM** | Performance profiling |
| **Checkstyle** | Code quality enforcement |

### 1.3 Java 21 Features Utilized

**Records (JEP 395)**
```java
// Immutable coordinate data
public record Position(int x, int y) {
    public Position move(Direction dir) {
        return switch(dir) {
            case UP -> new Position(x, y - 1);
            case DOWN -> new Position(x, y + 1);
            case LEFT -> new Position(x - 1, y);
            case RIGHT -> new Position(x + 1, y);
        };
    }
}

// Grid state snapshots for undo/redo
public record GridSnapshot(
    Map<Position, List<Entity>> entityMap,
    Set<Rule> activeRules,
    int moveCount
) {}
```

**Pattern Matching for switch (JEP 441)**
```java
public void handleEntity(Entity entity) {
    switch(entity) {
        case PlayerEntity p when p.hasProperty(Property.YOU) -> 
            handlePlayerInput(p);
        case TextBlock t when t.isPartOfRule() -> 
            highlightRule(t);
        case WallEntity w -> 
            renderSolid(w);
        default -> 
            renderStandard(entity);
    }
}
```

**Sealed Classes (JEP 409)**
```java
public sealed interface Entity 
    permits PlayerEntity, WallEntity, RockEntity, FlagEntity, TextBlock {
    Position getPosition();
    void setPosition(Position pos);
}
```

---

## 2. Architecture Overview

### 2.1 High-Level Architecture

```
┌─────────────────────────────────────────────────┐
│              Presentation Layer                 │
│  (JavaFX UI, Rendering, Input Handling)        │
└────────────────┬────────────────────────────────┘
                 │
┌────────────────▼────────────────────────────────┐
│           Application Layer                     │
│  (Game Loop, State Management, Controllers)    │
└────────────────┬────────────────────────────────┘
                 │
┌────────────────▼────────────────────────────────┐
│              Domain Layer                       │
│  (Game Logic, Entities, Rules, Grid)           │
└────────────────┬────────────────────────────────┘
                 │
┌────────────────▼────────────────────────────────┐
│          Infrastructure Layer                   │
│  (File I/O, Persistence, Logging)              │
└─────────────────────────────────────────────────┘
```

### 2.2 Package Structure

```
src/main/java/com/glitchgame/
├── core/
│   ├── engine/
│   │   ├── GameEngine.java           # Main game loop
│   │   ├── GameState.java            # Game state management
│   │   └── InputManager.java         # Input handling
│   ├── grid/
│   │   ├── Grid.java                 # 2D grid data structure
│   │   ├── GridLayer.java            # Layer enum (Background, Text, Entity)
│   │   └── Position.java             # Coordinate record
│   └── entity/
│       ├── Entity.java               # Base entity interface
│       ├── EntityFactory.java        # Factory for entity creation
│       ├── PlayerEntity.java
│       ├── WallEntity.java
│       ├── RockEntity.java
│       ├── FlagEntity.java
│       └── TextBlock.java
├── rules/
│   ├── RuleEngine.java               # Rule parsing and management
│   ├── Rule.java                     # Rule representation
│   ├── RuleParser.java               # Sentence detection (Interpreter Pattern)
│   ├── Property.java                 # Enum: WIN, STOP, PUSH, YOU, etc.
│   └── Verb.java                     # Enum: IS, HAS, MAKE
├── movement/
│   ├── MovementSystem.java           # Movement logic coordinator
│   ├── CollisionResolver.java        # Collision detection
│   ├── MoveCommand.java              # Command Pattern implementation
│   └── Direction.java                # Enum: UP, DOWN, LEFT, RIGHT
├── solver/
│   ├── BFSSolver.java                # Breadth-First Search for hints
│   ├── DFSTester.java                # Depth-First Search for level validation
│   └── GameState.java                # State representation for search
├── history/
│   ├── HistoryManager.java           # Undo/Redo stack (Command Pattern)
│   ├── Command.java                  # Command interface
│   └── MoveCommand.java              # Concrete command
├── rendering/
│   ├── Renderer.java                 # Main rendering coordinator
│   ├── TileRenderer.java             # Flyweight Pattern for tiles
│   ├── EffectsRenderer.java          # Particle effects, glitches
│   └── SpriteCache.java              # Texture/sprite management
├── ui/
│   ├── MainMenuController.java
│   ├── GameViewController.java
│   ├── PauseMenuController.java
│   └── LevelEditorController.java
├── persistence/
│   ├── LevelLoader.java              # Load levels from JSON
│   ├── LevelSaver.java               # Save levels to JSON
│   └── SaveGameManager.java          # Save/load game state
└── util/
    ├── ObserverPattern/
    │   ├── Observable.java
    │   └── Observer.java
    └── Logger.java

src/main/resources/
├── levels/                           # JSON level files
├── sprites/                          # PNG sprite sheets
├── fonts/                            # VT323.ttf
├── sounds/                           # Audio effects
└── config/                           # Game configuration
```

---

## 3. Design Patterns Implementation

### 3.1 Command Pattern (Undo/Redo System)

**Purpose:** Enable unlimited undo/redo by encapsulating each move as a command object.

**Implementation:**

```java
// Command interface
public interface Command {
    void execute();
    void undo();
}

// Concrete command for player movement
public class MoveCommand implements Command {
    private final Grid grid;
    private final Entity entity;
    private final Direction direction;
    private final GridSnapshot beforeState;
    
    public MoveCommand(Grid grid, Entity entity, Direction direction) {
        this.grid = grid;
        this.entity = entity;
        this.direction = direction;
        this.beforeState = grid.createSnapshot(); // Capture state
    }
    
    @Override
    public void execute() {
        Position newPos = entity.getPosition().move(direction);
        grid.moveEntity(entity, newPos);
        grid.updateRules(); // Re-parse rules after move
    }
    
    @Override
    public void undo() {
        grid.restoreSnapshot(beforeState); // Restore previous state
    }
}

// History manager
public class HistoryManager {
    private final Stack<Command> undoStack = new Stack<>();
    private final Stack<Command> redoStack = new Stack<>();
    private static final int MAX_HISTORY = 1000;
    
    public void executeCommand(Command cmd) {
        cmd.execute();
        undoStack.push(cmd);
        redoStack.clear(); // Clear redo stack on new action
        
        if (undoStack.size() > MAX_HISTORY) {
            undoStack.remove(0); // Remove oldest
        }
    }
    
    public void undo() {
        if (!undoStack.isEmpty()) {
            Command cmd = undoStack.pop();
            cmd.undo();
            redoStack.push(cmd);
        }
    }
    
    public void redo() {
        if (!redoStack.isEmpty()) {
            Command cmd = redoStack.pop();
            cmd.execute();
            undoStack.push(cmd);
        }
    }
}
```

**Usage in Game Loop:**
```java
// In InputManager
public void handleInput(KeyEvent event) {
    Direction dir = mapKeyToDirection(event.getCode());
    if (dir != null) {
        List<Entity> youEntities = grid.getEntitiesWithProperty(Property.YOU);
        Command moveCmd = new MoveCommand(grid, youEntities, dir);
        historyManager.executeCommand(moveCmd);
    }
    
    if (event.getCode() == KeyCode.Z) {
        historyManager.undo();
    }
    if (event.getCode() == KeyCode.Y) {
        historyManager.redo();
    }
}
```

---

### 3.2 Flyweight Pattern (Tile Rendering Optimization)

**Purpose:** Share sprite data among thousands of tiles to reduce memory usage.

**Implementation:**

```java
// Flyweight interface
public interface TileSprite {
    void render(GraphicsContext gc, Position pos, int scale);
}

// Concrete flyweight
public class ConcreteTileSprite implements TileSprite {
    private final Image image;      // Intrinsic state (shared)
    private final String name;
    
    public ConcreteTileSprite(String name, Image image) {
        this.name = name;
        this.image = image;
    }
    
    @Override
    public void render(GraphicsContext gc, Position pos, int scale) {
        gc.drawImage(image, 
                     pos.x() * 32 * scale, 
                     pos.y() * 32 * scale, 
                     32 * scale, 
                     32 * scale);
    }
}

// Flyweight factory
public class SpriteFactory {
    private final Map<String, TileSprite> spriteCache = new HashMap<>();
    private static SpriteFactory instance;
    
    private SpriteFactory() {
        loadSprites();
    }
    
    public static SpriteFactory getInstance() {
        if (instance == null) {
            instance = new SpriteFactory();
        }
        return instance;
    }
    
    private void loadSprites() {
        spriteCache.put("FLOOR", new ConcreteTileSprite("FLOOR", 
            new Image("/sprites/floor.png")));
        spriteCache.put("WALL", new ConcreteTileSprite("WALL", 
            new Image("/sprites/wall.png")));
        // ... load all sprites
    }
    
    public TileSprite getSprite(String name) {
        return spriteCache.get(name);
    }
}

// Usage in renderer
public class TileRenderer {
    private final SpriteFactory spriteFactory = SpriteFactory.getInstance();
    
    public void renderGrid(Grid grid, GraphicsContext gc, int scale) {
        for (int y = 0; y < grid.getHeight(); y++) {
            for (int x = 0; x < grid.getWidth(); x++) {
                Position pos = new Position(x, y);
                Entity entity = grid.getEntityAt(pos, GridLayer.ENTITY);
                
                if (entity != null) {
                    TileSprite sprite = spriteFactory.getSprite(entity.getType());
                    sprite.render(gc, pos, scale); // Extrinsic state: position
                }
            }
        }
    }
}
```

**Memory Savings:**
- **Without Flyweight:** 50×50 grid × 4 bytes/sprite reference = 10,000 sprite instances
- **With Flyweight:** ~20 unique sprite objects shared across grid

---

### 3.3 Interpreter Pattern (Rule Parsing Engine)

**Purpose:** Interpret grid text blocks as executable game rules.

**Implementation:**

```java
// Abstract expression
public interface RuleExpression {
    boolean interpret(Grid grid);
    void apply(Grid grid);
}

// Terminal expression: Subject
public class SubjectExpression implements RuleExpression {
    private final String subject; // e.g., "PLAYER", "ROCK"
    
    public SubjectExpression(String subject) {
        this.subject = subject;
    }
    
    @Override
    public boolean interpret(Grid grid) {
        return grid.hasEntityType(subject);
    }
    
    @Override
    public void apply(Grid grid) {
        // Subjects don't apply by themselves
    }
}

// Non-terminal expression: IS rule
public class IsRuleExpression implements RuleExpression {
    private final String subject;
    private final String target; // Property or another subject
    
    public IsRuleExpression(String subject, String target) {
        this.subject = subject;
        this.target = target;
    }
    
    @Override
    public boolean interpret(Grid grid) {
        // Check if the sentence exists on grid
        return grid.hasTextSequence(subject, "IS", target);
    }
    
    @Override
    public void apply(Grid grid) {
        if (Property.isProperty(target)) {
            // Apply property to all entities of subject type
            Property prop = Property.valueOf(target);
            grid.getEntitiesOfType(subject).forEach(e -> e.addProperty(prop));
        } else {
            // Transform subject entities into target type
            grid.transformEntities(subject, target);
        }
    }
}

// Rule parser (context)
public class RuleParser {
    private final Grid grid;
    
    public RuleParser(Grid grid) {
        this.grid = grid;
    }
    
    public Set<RuleExpression> parseAllRules() {
        Set<RuleExpression> rules = new HashSet<>();
        
        // Scan grid for text blocks
        List<TextBlock> textBlocks = grid.getEntitiesOfType(TextBlock.class);
        
        // Find horizontal rules
        rules.addAll(findHorizontalRules(textBlocks));
        
        // Find vertical rules
        rules.addAll(findVerticalRules(textBlocks));
        
        return rules;
    }
    
    private Set<RuleExpression> findHorizontalRules(List<TextBlock> blocks) {
        Set<RuleExpression> rules = new HashSet<>();
        
        for (int y = 0; y < grid.getHeight(); y++) {
            for (int x = 0; x < grid.getWidth() - 2; x++) {
                Position pos1 = new Position(x, y);
                Position pos2 = new Position(x + 1, y);
                Position pos3 = new Position(x + 2, y);
                
                TextBlock block1 = grid.getTextBlockAt(pos1);
                TextBlock block2 = grid.getTextBlockAt(pos2);
                TextBlock block3 = grid.getTextBlockAt(pos3);
                
                if (block1 != null && block2 != null && block3 != null) {
                    if (block1.isSubject() && 
                        block2.isVerb() && 
                        (block3.isProperty() || block3.isSubject())) {
                        
                        RuleExpression rule = createRule(
                            block1.getText(), 
                            block2.getText(), 
                            block3.getText()
                        );
                        rules.add(rule);
                    }
                }
            }
        }
        
        return rules;
    }
    
    private RuleExpression createRule(String subject, String verb, String target) {
        return switch(verb) {
            case "IS" -> new IsRuleExpression(subject, target);
            case "HAS" -> new HasRuleExpression(subject, target);
            case "MAKE" -> new MakeRuleExpression(subject, target);
            default -> throw new IllegalArgumentException("Unknown verb: " + verb);
        };
    }
}

// Usage in game engine
public class RuleEngine {
    private final RuleParser parser;
    private Set<RuleExpression> activeRules;
    
    public void updateRules(Grid grid) {
        // Clear previous properties
        grid.clearAllDynamicProperties();
        
        // Parse new rules
        activeRules = parser.parseAllRules();
        
        // Apply all rules
        activeRules.forEach(rule -> rule.apply(grid));
        
        // Notify observers of rule change
        notifyRuleChange();
    }
}
```

---

### 3.4 Observer Pattern (Model-View Synchronization)

**Purpose:** Automatically update the UI when game state changes without tight coupling.

**Implementation:**

```java
// Observer interface
public interface Observer {
    void update(Observable observable, Object data);
}

// Observable interface
public interface Observable {
    void addObserver(Observer observer);
    void removeObserver(Observer observer);
    void notifyObservers(Object data);
}

// Concrete observable: Grid
public class Grid implements Observable {
    private final List<Observer> observers = new ArrayList<>();
    private final Entity[][] entityMap;
    
    @Override
    public void addObserver(Observer observer) {
        observers.add(observer);
    }
    
    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }
    
    @Override
    public void notifyObservers(Object data) {
        for (Observer observer : observers) {
            observer.update(this, data);
        }
    }
    
    public void moveEntity(Entity entity, Position newPos) {
        // ... movement logic
        notifyObservers(new GridChangeEvent(GridChangeType.ENTITY_MOVED, entity));
    }
    
    public void updateRules() {
        ruleEngine.parseRules(this);
        notifyObservers(new GridChangeEvent(GridChangeType.RULES_UPDATED));
    }
}

// Concrete observer: Renderer
public class GridRenderer implements Observer {
    private final Canvas canvas;
    private boolean needsRepaint = false;
    
    @Override
    public void update(Observable observable, Object data) {
        if (data instanceof GridChangeEvent event) {
            switch(event.type()) {
                case ENTITY_MOVED, ENTITY_TRANSFORMED, RULES_UPDATED:
                    needsRepaint = true;
                    break;
            }
        }
    }
    
    public void render() {
        if (needsRepaint) {
            repaintGrid();
            needsRepaint = false;
        }
    }
}

// Usage
Grid grid = new Grid(20, 15);
GridRenderer renderer = new GridRenderer(canvas);
grid.addObserver(renderer);

// When grid changes, renderer is automatically notified
grid.moveEntity(player, newPosition); // Triggers observer notification
```

**Alternative: Java's Built-in Observable (Deprecated)**
Use custom implementation as shown above, since `java.util.Observable` is deprecated.

---

### 3.5 Factory Pattern (Entity Creation)

**Purpose:** Centralize entity creation logic for consistency and flexibility.

**Implementation:**

```java
public class EntityFactory {
    public static Entity createEntity(EntityType type, Position pos) {
        return switch(type) {
            case PLAYER -> new PlayerEntity(pos);
            case WALL -> new WallEntity(pos);
            case ROCK -> new RockEntity(pos);
            case FLAG -> new FlagEntity(pos);
            case TEXT_PLAYER -> new TextBlock(pos, "PLAYER", TextType.SUBJECT);
            case TEXT_IS -> new TextBlock(pos, "IS", TextType.VERB);
            case TEXT_WIN -> new TextBlock(pos, "WIN", TextType.PROPERTY);
            // ... more types
        };
    }
    
    public static Entity createFromString(String typeStr, Position pos) {
        EntityType type = EntityType.valueOf(typeStr.toUpperCase());
        return createEntity(type, pos);
    }
}

// Usage in level loader
public class LevelLoader {
    public Grid loadLevel(String filePath) {
        JsonObject levelData = parseJson(filePath);
        Grid grid = new Grid(levelData.getWidth(), levelData.getHeight());
        
        for (JsonObject entityData : levelData.getEntities()) {
            String type = entityData.get("type").getAsString();
            int x = entityData.get("x").getAsInt();
            int y = entityData.get("y").getAsInt();
            
            Entity entity = EntityFactory.createFromString(type, new Position(x, y));
            grid.addEntity(entity);
        }
        
        return grid;
    }
}
```

---

### 3.6 State Pattern (Game State Management)

**Purpose:** Manage different game states (Menu, Playing, Paused, Victory) cleanly.

**Implementation:**

```java
// State interface
public interface GameState {
    void enter();
    void update(double deltaTime);
    void render(GraphicsContext gc);
    void handleInput(KeyEvent event);
    void exit();
}

// Concrete state: Playing
public class PlayingState implements GameState {
    private final GameEngine engine;
    private final Grid grid;
    
    @Override
    public void enter() {
        System.out.println("Entering playing state");
    }
    
    @Override
    public void update(double deltaTime) {
        grid.update(deltaTime);
    }
    
    @Override
    public void render(GraphicsContext gc) {
        renderer.render(grid, gc);
    }
    
    @Override
    public void handleInput(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            engine.changeState(new PausedState(engine));
        } else {
            inputManager.processMovement(event);
        }
    }
    
    @Override
    public void exit() {
        // Cleanup if needed
    }
}

// Game engine with state
public class GameEngine {
    private GameState currentState;
    
    public void changeState(GameState newState) {
        if (currentState != null) {
            currentState.exit();
        }
        currentState = newState;
        currentState.enter();
    }
    
    public void gameLoop() {
        AnimationTimer timer = new AnimationTimer() {
            private long lastUpdate = 0;
            
            @Override
            public void handle(long now) {
                double deltaTime = (now - lastUpdate) / 1_000_000_000.0;
                lastUpdate = now;
                
                currentState.update(deltaTime);
                currentState.render(gc);
            }
        };
        timer.start();
    }
}
```

---

## 4. AI Component: Automated Level Tester

### 4.1 DFS-Based Level Validator

**Purpose:** Verify user-created levels are solvable before saving.

**Implementation:**

```java
public class DFSTester {
    private static final int MAX_DEPTH = 200;
    private final Set<String> visitedStates = new HashSet<>();
    
    public boolean isSolvable(Grid initialGrid) {
        return dfs(initialGrid, 0);
    }
    
    private boolean dfs(Grid grid, int depth) {
        // Check depth limit
        if (depth > MAX_DEPTH) {
            return false;
        }
        
        // Check win condition
        if (grid.isVictoryConditionMet()) {
            return true;
        }
        
        // Generate state hash for cycle detection
        String stateHash = grid.generateHash();
        if (visitedStates.contains(stateHash)) {
            return false; // Already explored this state
        }
        visitedStates.add(stateHash);
        
        // Try all possible moves
        for (Direction dir : Direction.values()) {
            Grid clonedGrid = grid.deepCopy();
            
            if (clonedGrid.tryMove(dir)) {
                if (dfs(clonedGrid, depth + 1)) {
                    return true; // Solution found
                }
            }
        }
        
        return false; // No solution from this state
    }
}

// Usage in level editor
public class LevelEditor {
    private final DFSTester tester = new DFSTester();
    
    public void validateLevel(Grid grid) {
        boolean solvable = tester.isSolvable(grid);
        
        if (solvable) {
            showMessage("Level is solvable!");
        } else {
            showWarning("Warning: Level appears unsolvable. Save anyway?");
        }
    }
}
```

### 4.2 BFS Hint System

**Purpose:** Provide hints by finding shortest path to victory.

**Implementation:**

```java
public class BFSSolver {
    private static final int MAX_STATES = 10000;
    
    public record SearchResult(boolean solvable, List<Direction> solution) {}
    
    public SearchResult findSolution(Grid initialGrid) {
        Queue<SearchNode> queue = new LinkedList<>();
        Set<String> visited = new HashSet<>();
        
        queue.add(new SearchNode(initialGrid, new ArrayList<>()));
        
        while (!queue.isEmpty() && visited.size() < MAX_STATES) {
            SearchNode current = queue.poll();
            
            if (current.grid.isVictoryConditionMet()) {
                return new SearchResult(true, current.path);
            }
            
            String hash = current.grid.generateHash();
            if (visited.contains(hash)) {
                continue;
            }
            visited.add(hash);
            
            for (Direction dir : Direction.values()) {
                Grid nextGrid = current.grid.deepCopy();
                
                if (nextGrid.tryMove(dir)) {
                    List<Direction> newPath = new ArrayList<>(current.path);
                    newPath.add(dir);
                    queue.add(new SearchNode(nextGrid, newPath));
                }
            }
        }
        
        return new SearchResult(false, Collections.emptyList());
    }
    
    private record SearchNode(Grid grid, List<Direction> path) {}
}

// Async hint provider
public class HintProvider {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    
    public CompletableFuture<Direction> getNextHint(Grid grid) {
        return CompletableFuture.supplyAsync(() -> {
            BFSSolver solver = new BFSSolver();
            var result = solver.findSolution(grid);
            
            if (result.solvable() && !result.solution().isEmpty()) {
                return result.solution().get(0); // First move
            }
            return null; // No solution
        }, executor);
    }
}
```

---

## 5. Performance Optimization Strategies

### 5.1 Grid State Hashing

**Purpose:** Fast state comparison for cycle detection in search algorithms.

```java
public class Grid {
    public String generateHash() {
        StringBuilder hash = new StringBuilder();
        
        // Hash entity positions
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Entity entity = getEntityAt(x, y);
                hash.append(entity != null ? entity.getType().ordinal() : 0);
                hash.append(',');
            }
        }
        
        // Hash active rules
        activeRules.stream()
            .sorted()
            .forEach(rule -> hash.append(rule.hashCode()).append(';'));
        
        return hash.toString();
    }
}
```

### 5.2 Dirty Rectangle Rendering

**Purpose:** Only redraw changed portions of the grid.

```java
public class Renderer {
    private final Set<Position> dirtyTiles = new HashSet<>();
    
    public void markDirty(Position pos) {
        dirtyTiles.add(pos);
        // Also mark neighbors (for effects spillover)
        dirtyTiles.add(new Position(pos.x() - 1, pos.y()));
        dirtyTiles.add(new Position(pos.x() + 1, pos.y()));
        dirtyTiles.add(new Position(pos.x(), pos.y() - 1));
        dirtyTiles.add(new Position(pos.x(), pos.y() + 1));
    }
    
    public void render(GraphicsContext gc) {
        if (dirtyTiles.isEmpty()) {
            return; // Nothing to redraw
        }
        
        for (Position pos : dirtyTiles) {
            renderTile(gc, pos);
        }
        
        dirtyTiles.clear();
    }
}
```

### 5.3 Object Pooling for Particles

**Purpose:** Reuse particle objects instead of creating new ones.

```java
public class ParticlePool {
    private final Queue<Particle> pool = new LinkedList<>();
    private static final int INITIAL_SIZE = 100;
    
    public ParticlePool() {
        for (int i = 0; i < INITIAL_SIZE; i++) {
            pool.add(new Particle());
        }
    }
    
    public Particle acquire() {
        if (pool.isEmpty()) {
            return new Particle();
        }
        return pool.poll();
    }
    
    public void release(Particle particle) {
        particle.reset();
        pool.offer(particle);
    }
}
```

---

## 6. Build Configuration

### 6.1 Gradle Build Script

**File:** `build.gradle`

```gradle
plugins {
    id 'java'
    id 'application'
    id 'org.openjfx.javafxplugin' version '0.1.0'
}

group = 'com.glitchgame'
version = '1.0.0'

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

application {
    mainModule = 'com.glitchgame.main'
    mainClass = 'com.glitchgame.Main'
}

javafx {
    version = '21'
    modules = ['javafx.controls', 'javafx.fxml', 'javafx.media']
}

repositories {
    mavenCentral()
}

dependencies {
    // JSON processing
    implementation 'com.google.code.gson:gson:2.10.1'
    
    // Logging
    implementation 'org.slf4j:slf4j-api:2.0.9'
    implementation 'ch.qos.logback:logback-classic:1.4.11'
    
    // Testing
    testImplementation 'org.junit.jupiter:junit-jupiter:5.10.0'
    testImplementation 'org.mockito:mockito-core:5.5.0'
}

test {
    useJUnitPlatform()
}

jar {
    manifest {
        attributes(
            'Main-Class': 'com.glitchgame.Main',
            'Implementation-Version': version
        )
    }
}

// Create distributable package
task dist(type: Zip) {
    from jar
    from('src/main/resources') {
        into 'resources'
    }
}
```

### 6.2 Module Configuration

**File:** `module-info.java`

```java
module com.glitchgame.main {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires com.google.gson;
    requires org.slf4j;
    
    exports com.glitchgame;
    exports com.glitchgame.core.engine;
    exports com.glitchgame.ui;
    
    opens com.glitchgame.ui to javafx.fxml;
    opens com.glitchgame.persistence to com.google.gson;
}
```

---

## 7. Testing Strategy

### 7.1 Unit Testing

**Test Coverage Goals:**
- Core Logic (Grid, Entities, Rules): 90%+
- Movement System: 85%+
- Rule Parser: 90%+
- AI Solvers: 75%+

**Example Test:**

```java
@Test
void testRuleActivation() {
    Grid grid = new Grid(5, 5);
    
    // Arrange: Place "PLAYER IS YOU" text blocks
    grid.addEntity(new TextBlock(new Position(0, 0), "PLAYER", TextType.SUBJECT));
    grid.addEntity(new TextBlock(new Position(1, 0), "IS", TextType.VERB));
    grid.addEntity(new TextBlock(new Position(2, 0), "YOU", TextType.PROPERTY));
    
    PlayerEntity player = new PlayerEntity(new Position(3, 3));
    grid.addEntity(player);
    
    // Act: Update rules
    RuleEngine engine = new RuleEngine(grid);
    engine.updateRules();
    
    // Assert: Player should have YOU property
    assertTrue(player.hasProperty(Property.YOU));
}
```

### 7.2 Integration Testing

**Focus Areas:**
- End-to-end level completion
- Save/load functionality
- Level editor → playtesting workflow

### 7.3 Performance Testing

**Benchmarks:**
- Grid rendering: < 16ms per frame (60 FPS)
- Rule parsing (50×50 grid): < 100ms
- BFS solver (100 moves): < 5s

---

## 8. Deployment & Distribution

### 8.1 Platform-Specific Packaging

**Windows:**
```bash
jpackage --type msi \
  --name "Glitch in the System" \
  --app-version 1.0.0 \
  --input build/libs \
  --main-jar glitch-game-1.0.0.jar \
  --icon assets/icon.ico
```

**macOS:**
```bash
jpackage --type dmg \
  --name "Glitch in the System" \
  --app-version 1.0.0 \
  --input build/libs \
  --main-jar glitch-game-1.0.0.jar \
  --icon assets/icon.icns
```

**Linux:**
```bash
jpackage --type deb \
  --name glitch-in-the-system \
  --app-version 1.0.0 \
  --input build/libs \
  --main-jar glitch-game-1.0.0.jar \
  --icon assets/icon.png
```

### 8.2 Minimum System Requirements

| Component | Requirement |
|-----------|-------------|
| OS | Windows 10+, macOS 11+, Ubuntu 20.04+ |
| CPU | Dual-core 2.0 GHz |
| RAM | 2 GB |
| GPU | OpenGL 2.1+ support |
| Storage | 100 MB |
| Java | JRE 21+ (bundled in installer) |

---

## 9. Development Roadmap

### Phase 1: Core Engine (Weeks 1-4)
- [x] Define project structure
- [ ] Implement Grid system
- [ ] Implement Entity base classes
- [ ] Implement Command Pattern for moves
- [ ] Basic rendering (no effects)

### Phase 2: Game Logic (Weeks 5-8)
- [ ] Implement Interpreter Pattern for rule parsing
- [ ] Implement Observer Pattern for UI updates
- [ ] Movement system with collision detection
- [ ] Undo/Redo system
- [ ] Basic level loading

### Phase 3: AI & Advanced Features (Weeks 9-12)
- [ ] BFS hint system
- [ ] DFS level validator
- [ ] State compression/hashing
- [ ] Performance optimization

### Phase 4: Visuals & Polish (Weeks 13-16)
- [ ] Implement Flyweight for sprites
- [ ] Visual effects (glitches, particles, trails)
- [ ] Sound effects integration
- [ ] UI menus and screens

### Phase 5: Content & Testing (Weeks 17-20)
- [ ] Design 30 levels
- [ ] Level editor implementation
- [ ] Playtesting and balancing
- [ ] Bug fixes

### Phase 6: Release (Week 21+)
- [ ] Final polish
- [ ] Platform-specific builds
- [ ] Documentation
- [ ] Release!

---

## 10. Code Quality Standards

### 10.1 Naming Conventions

| Element | Convention | Example |
|---------|-----------|---------|
| Classes | PascalCase | `GridRenderer`, `RuleEngine` |
| Interfaces | PascalCase | `Observable`, `Command` |
| Methods | camelCase | `moveEntity()`, `parseRules()` |
| Variables | camelCase | `activeRules`, `entityMap` |
| Constants | UPPER_SNAKE_CASE | `MAX_HISTORY`, `GRID_SIZE` |
| Packages | lowercase | `com.glitchgame.core` |

### 10.2 Documentation Standards

**Javadoc for all public APIs:**

```java
/**
 * Parses the grid to identify and activate game rules.
 * 
 * <p>Scans all text blocks in horizontal and vertical directions
 * to form valid rule sentences (e.g., "PLAYER IS YOU"). Applies
 * properties to entities based on active rules.</p>
 * 
 * @param grid the game grid to scan
 * @return set of active rule expressions
 * @throws IllegalStateException if grid is not initialized
 * @see RuleExpression
 * @see Grid#updateRules()
 */
public Set<RuleExpression> parseRules(Grid grid) {
    // ...
}
```

### 10.3 Error Handling

**Use specific exceptions:**

```java
public class InvalidLevelFormatException extends RuntimeException {
    public InvalidLevelFormatException(String message) {
        super(message);
    }
}

public class RuleParsingException extends RuntimeException {
    public RuleParsingException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

---

## 11. Extension Points

### 11.1 Modding Support (Future)

**Allow custom entities:**

```java
public interface ModdableEntity extends Entity {
    String getModId();
    Properties getCustomProperties();
}
```

**Plugin system:**

```java
public interface GamePlugin {
    void onLoad(GameEngine engine);
    void onUnload();
    String getPluginName();
    String getVersion();
}
```

### 11.2 Scripting Support (Future)

**Lua integration for level scripting:**

```lua
-- custom_level.lua
function onLevelStart()
    spawnEntity("ROCK", 5, 5)
    setRule("PLAYER IS YOU")
end

function onVictory()
    playSound("victory_fanfare")
    unlockAchievement("FIRST_WIN")
end
```

---

## 12. Learning Objectives Achieved

By implementing this project, you will gain hands-on experience with:

### Design Patterns Mastered
1. ✅ **Command Pattern** - Undo/Redo system
2. ✅ **Flyweight Pattern** - Sprite rendering optimization
3. ✅ **Interpreter Pattern** - Rule parsing engine
4. ✅ **Observer Pattern** - Model-View synchronization
5. ✅ **Factory Pattern** - Entity creation
6. ✅ **State Pattern** - Game state management
7. ✅ **Singleton Pattern** - Sprite cache, factories

### AI/ML Algorithms
1. ✅ **Breadth-First Search** - Hint system
2. ✅ **Depth-First Search** - Level validation
3. ✅ **State Space Search** - Puzzle solving

### Software Engineering Practices
1. ✅ **SOLID Principles** - Clean architecture
2. ✅ **Unit Testing** - TDD approach
3. ✅ **Documentation** - Javadoc standards
4. ✅ **Build Automation** - Gradle
5. ✅ **Version Control** - Git workflow

---

**End of Technical Stack & Architecture Document**
