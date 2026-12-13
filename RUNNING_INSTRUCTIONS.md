# Running Glitch in the System

## Current Issue: Java Version Mismatch

Your system has **Java 8** installed, but this project uses modern Java 21 features:
- Records (Position, GridSnapshot, etc.)
- Sealed interfaces (Entity)
- Pattern matching
- Switch expressions

## Option 1: Install Java 21 (Recommended)

1. Download Java 21 from:
   - **Oracle JDK 21**: https://www.oracle.com/java/technologies/downloads/#java21
   - **OpenJDK 21** (Temurin): https://adoptium.net/temurin/releases/?version=21

2. Install and set JAVA_HOME environment variable

3. Run the game:
   ```bash
   # If you install Gradle
   gradle run
   
   # Or using an IDE (IntelliJ IDEA recommended)
   # Open project → Run Main.java
   ```

## Option 2: Quick Test with IntelliJ IDEA

1. Download **IntelliJ IDEA Community Edition** (free): https://www.jetbrains.com/idea/download/
2. Open the project folder
3. IntelliJ will automatically download JDK 21 for you
4. Right-click `Main.java` → Run

## Option 3: Use VS Code with Java Extension

1. Install **Extension Pack for Java** in VS Code
2. Let VS Code install JDK 21 automatically
3. Press F5 to run

## Manual Compilation (After Installing Java 21)

If you have Java 21 but no Gradle:

```bash
# Create directories
mkdir -p out/production

# Compile (assuming JavaFX is on classpath)
javac -d out/production --module-path "C:\Path\To\javafx-sdk-21\lib" \
  --add-modules javafx.controls,javafx.fxml,javafx.media \
  src/main/java/com/glitchgame/**/*.java

# Run
java --module-path "C:\Path\To\javafx-sdk-21\lib" \
  --add-modules javafx.controls,javafx.fxml,javafx.media \
  -cp out/production com.glitchgame.Main
```

## Installing Gradle Wrapper (After Java 21 is installed)

```bash
# If you have Gradle installed globally
gradle wrapper --gradle-version 8.5

# Then you can use
./gradlew run
```

## Easiest Path Forward

**For immediate testing**: Use IntelliJ IDEA Community Edition - it handles everything automatically including JDK download!

1. Download: https://www.jetbrains.com/idea/download/
2. Open project
3. Click Run

The IDE will:
- Auto-detect the project structure
- Download JDK 21 if needed
- Download JavaFX dependencies
- Compile and run the game

---

## What You'll See When It Runs

1. **Main Menu** with neon cyan/magenta cyberpunk theme
2. Click "NEW_GAME" 
3. Test level loads with:
   - Player (cyan square)
   - Walls (gray)
   - Flag (gold)
   - Text blocks showing active rules

**Controls:**
- Arrow Keys or WASD - Move
- Z - Undo
- Y - Redo  
- R - Restart
- ESC - Menu

**Goal:** Move the player to the flag to win!
