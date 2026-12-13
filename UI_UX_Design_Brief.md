# UI/UX Design Brief
## Logic Puzzle Game - "Glitch in the System"
### Neon Noir / Night Runner Aesthetic

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Visual Direction:** Cyberpunk / Retro Terminal

---

## 1. Creative Vision

### 1.1 Core Concept
**Narrative Context:**  
The player is a rogue snippet of code navigating through a corrupted mainframe system. Each puzzle represents a section of damaged logic that must be repaired by manipulating fundamental system rules. The visual language should evoke:
- Digital archaeology (exploring ancient computer systems)
- Code as a physical, tangible substance
- The tension between order and chaos in computational systems

### 1.2 Emotional Tone
- **Mysterious**: The player is uncovering the secrets of a broken system
- **Focused**: Clean, distraction-free interface that promotes logical thinking
- **Empowering**: Visual feedback that makes the player feel like a master hacker
- **Atmospheric**: Moody, nocturnal ambiance with pulsing electronic undertones

---

## 2. Visual Design System

### 2.1 Color Palette

#### Primary Colors (Neon Logic Blocks)

| Element Type | Color | Hex Code | Usage |
|-------------|-------|----------|--------|
| **Subject Blocks** | Cyan | `#00F0FF` | Noun text blocks (PLAYER, WALL, ROCK, FLAG) |
| **Verb Blocks** | Magenta | `#FF00FF` | Operator text blocks (IS, HAS, MAKE) |
| **Property Blocks** | Lime Green | `#39FF14` | State/adjective blocks (WIN, STOP, PUSH, YOU) |
| **Active Rules** | White | `#FFFFFF` | Highlight for currently active rule sentences |

#### Environment Colors

| Element | Color | Hex Code | Usage |
|---------|-------|----------|--------|
| **Void Background** | Deep Black | `#0D0D0D` | Primary background, the "void" of the system |
| **Grid Lines** | Dark Gray (Subtle) | `#1A1A1A` | Faint grid lines, barely visible |
| **Floor Tiles** | Charcoal | `#1C1C1C` | Standard walkable terrain |
| **Walls** | Gunmetal | `#2A2A2A` | Barrier elements with cyan edge lighting |
| **Danger Zones** | Deep Red | `#8B0000` | Lava, defeat triggers with red glow |
| **Success Zones** | Golden Yellow | `#FFD700` | Win condition objects with pulsing aura |

#### UI Accent Colors

| Element | Color | Hex Code | Usage |
|---------|-------|----------|--------|
| **HUD Text** | Bright Cyan | `#00FFFF` | System information, move counter |
| **Warnings** | Amber | `#FFBF00` | Alert messages, unsolvable state indicators |
| **Success** | Neon Green | `#39FF14` | Victory screen, level complete notifications |
| **Error** | Hot Pink | `#FF1493` | Error messages, invalid move feedback |

### 2.2 Typography

#### Primary Font: **VT323** or **Consolas**
- **Type**: Monospaced, retro-terminal style
- **Usage**: All text (UI, text blocks, dialogue)
- **Sizes**:
  - Text Blocks: 24px (bold)
  - HUD: 18px
  - Menus: 20px
  - Tooltips: 14px

#### Text Effects
- **Scanline Overlay**: Subtle horizontal lines across all text (10% opacity)
- **Chromatic Aberration**: Slight RGB color separation on active text blocks
- **Flicker Effect**: Occasional random flicker on UI elements (subtle, 5% chance per frame)
- **Typewriter Animation**: Text appears character-by-character in dialogue boxes

### 2.3 Visual Effects Library

#### Grid & Gameplay Effects

**1. Rule Activation Glitch**
- **Trigger**: When a new rule is formed
- **Effect**: 
  - Grid briefly "tears" with horizontal displacement (3-5 frames)
  - Affected entities flash white for 2 frames
  - Emit cyan/magenta particle burst
  - Play digital "snap" sound effect

**2. CRT Scanline Overlay**
- **Constant Effect**: 
  - Horizontal scanlines scroll down at 60px/second
  - Opacity: 15%
  - Creates retro monitor aesthetic

**3. Movement Trails**
- **Trigger**: When YOU entities move
- **Effect**:
  - Leave fading light trail (like Tron light cycles)
  - Trail color matches entity's primary color
  - Fade duration: 0.3 seconds
  - Trail width: 80% of entity sprite size

**4. Entity Transformation**
- **Trigger**: When "X IS Y" rule transforms entities
- **Effect**:
  - Current sprite pixelates/fragments outward
  - New sprite materializes from center with neon glow
  - Duration: 0.4 seconds
  - Accompany with electronic "materialization" sound

**5. Victory Pulse**
- **Trigger**: WIN condition achieved
- **Effect**:
  - Radial shockwave emanates from WIN entity
  - Screen edges pulse with golden light
  - Grid cells light up in sequence (wave pattern)
  - Slow-motion effect (50% speed) for 1 second

**6. Defeat Corruption**
- **Trigger**: DEFEAT condition triggered
- **Effect**:
  - Red static noise overlay (increasing intensity)
  - Chromatic aberration intensifies
  - Screen shakes (subtle vibration)
  - Entities glitch and distort before reset

**7. Push Chain Visual**
- **Trigger**: Multiple PUSH entities moved simultaneously
- **Effect**:
  - Each entity in chain lights up sequentially (domino effect)
  - Connecting light beam between pushed entities
  - Direction arrow particles

#### UI Effects

**8. Terminal Cursor**
- **Location**: Menu selections, text input
- **Effect**: Blinking underscore character `_` (0.5s interval)

**9. Button Hover**
- **Trigger**: Mouse over menu buttons
- **Effect**:
  - Neon outline glow (cyan)
  - Slight scale increase (105%)
  - Scanline speed increases locally

**10. Level Transition**
- **Effect**: 
  - Screen "boots up" like a terminal
  - Black screen with loading text: `> LOADING SECTOR [XX]...`
  - Progress bar fills with cyan color
  - Fade in with vertical wipe effect

---

## 3. Sprite Design Guidelines

### 3.1 Art Style: Minimalist Pixel Art

**Resolution**: 32×32 pixels per grid tile  
**Scaling**: Integer scaling only (2x, 3x, 4x for different resolutions)

#### Entity Sprite Design Principles

**1. Geometric Foundations**
- Entities should be composed of simple geometric shapes
- Emphasize readability over detail
- Use strong silhouettes for instant recognition

**2. Lighting & Glow**
- Add neon edge lighting (1-2 pixel rim light)
- Inner glow for special properties (e.g., WIN entities have golden inner glow)
- Shadows are minimal (1-pixel drop shadow in dark gray)

**3. Animation States**
- **Idle**: Subtle pulsing glow (2-3 frame loop, 0.5s per cycle)
- **Moving**: 4-frame slide animation with motion blur trail
- **Transforming**: 6-frame morph sequence
- **Active Rule**: Pulsing outline (cyan for active, gray for inactive)

#### Example Entity Designs

**PLAYER Entity (Default Avatar)**
```
Visual: Small humanoid figure made of cyan light
- Head: 6×6px square with eye pixels
- Body: 8×12px rectangle with circuit pattern
- Idle animation: Gentle breathing (1px vertical oscillation)
- Color: Cyan (#00F0FF) with white core
```

**WALL Entity**
```
Visual: Solid block with grid pattern
- Base: 28×28px dark gray square
- Overlay: 4×4 grid pattern in cyan (dimmed)
- Edge: 1px cyan rim light
- Effect: Occasional electric arc across surface
```

**ROCK Entity**
```
Visual: Hexagonal crystalline structure
- Shape: 20×20px hexagon
- Color: Gray (#555555) with cyan veins
- Effect: Rotating internal pattern (suggests weight/inertia)
```

**FLAG Entity (WIN Object)**
```
Visual: Checkpoint beacon
- Base: 24×24px vertical pole with flag
- Color: Golden yellow (#FFD700)
- Effect: Waving animation (4 frames) + pulsing aura
```

**TEXT Blocks**
```
Visual: Floating word panels
- Background: Semi-transparent black (#000000 @ 60%)
- Text: Color-coded by type (Subject/Verb/Property)
- Border: 1px neon outline matching text color
- Effect: Hover 2px above ground with subtle float animation
```

### 3.2 Background & Environment

**Grid Floor**
- Base color: Deep black (#0D0D0D)
- Grid lines: Dark gray (#1A1A1A), 1px width
- Every 5th line slightly brighter (#2A2A2A) for orientation
- Optional: Faint hexagonal pattern overlay

**Terrain Variations**
- **Water**: Animated flowing pattern, blue-cyan gradient, translucent
- **Lava**: Animated bubbling, red-orange, emits particle effects
- **Ice**: Reflective surface, light blue tint, sliding mechanics visual
- **Grass**: Pixelated green texture with occasional blade sway

---

## 4. User Interface Design

### 4.1 HUD (Heads-Up Display)

**Layout**: Terminal-style overlay in top-left and bottom corners

```
┌─────────────────────────────────────────────────┐
│ > SECTOR: 07 | MOVES: 042 | STATUS: SOLVING    │ ← Top Bar
│                                                 │
│                 [GAME GRID]                     │
│                                                 │
│                                                 │
│ ACTIVE_RULES: [PLAYER IS YOU] [FLAG IS WIN]    │ ← Bottom Bar
└─────────────────────────────────────────────────┘
```

**Top Bar Components:**
- **Sector Number**: Current level identifier (e.g., "SECTOR: 07")
- **Move Counter**: Number of moves taken (e.g., "MOVES: 042")
- **Status**: Current game state (SOLVING / VICTORY / DEFEAT / UNSOLVABLE)
- **Hint Indicator**: BFS status (ANALYZING / SOLVABLE / UNSOLVABLE)

**Bottom Bar Components:**
- **Active Rules Display**: Scrolling list of currently active rules
- **Undo Availability**: Indicator showing undo stack depth (e.g., "⟲ ×15")

**Visual Style:**
- Background: Black with 80% opacity
- Text: Cyan (#00FFFF)
- Borders: 2px neon cyan lines
- Blinking cursor after status text

### 4.2 Main Menu

**Design**: Full-screen terminal boot sequence

```
╔═══════════════════════════════════════════════╗
║  SYSTEM BOOT SEQUENCE v3.14.2026             ║
║  MAINFRAME STATUS: CORRUPTED                  ║
║                                               ║
║  > NEW_GAME                                   ║  ← Highlighted
║    CONTINUE                                   ║
║    LEVEL_EDITOR                               ║
║    OPTIONS                                    ║
║    EXIT_SYSTEM                                ║
║                                               ║
║  [Press ENTER to execute]                     ║
╚═══════════════════════════════════════════════╝
```

**Features:**
- Typewriter animation on first load
- Blinking cursor next to selected option
- Selection highlight: Cyan background with black text
- Ambient background: Animated matrix-style code rain (slow, subtle)

### 4.3 Pause Menu

**Design**: Overlay with blur effect on background

```
┌─────────────────────────────────────┐
│  ╔═══════════════════════════════╗  │
│  ║    SYSTEM PAUSED              ║  │
│  ║                               ║  │
│  ║    > RESUME                   ║  │
│  ║      RESTART_SECTOR           ║  │
│  ║      OPTIONS                  ║  │
│  ║      RETURN_TO_MENU           ║  │
│  ╚═══════════════════════════════╝  │
└─────────────────────────────────────┘
```

**Effects:**
- Background game grid: Frozen with 50% brightness, 5px blur
- Menu: Solid black background with cyan border
- Pulse effect on border

### 4.4 Level Complete Screen

**Design**: Glitch-out victory screen

```
╔═══════════════════════════════════════════════╗
║                                               ║
║    ███████╗ ██╗   ██╗  ██████╗  ██████╗      ║
║    ██╔════╝ ██║   ██║ ██╔════╝ ██╔════╝      ║
║    ███████╗ ██║   ██║ ██║      ██║           ║
║    ╚════██║ ██║   ██║ ██║      ██║           ║
║    ███████║ ╚██████╔╝ ╚██████╗ ╚██████╗      ║
║    ╚══════╝  ╚═════╝   ╚═════╝  ╚═════╝      ║
║                                               ║
║    SECTOR 07 REPAIRED                         ║
║                                               ║
║    MOVES: 042                                 ║
║    TIME: 03:47                                ║
║    EFFICIENCY: ★★★☆☆                         ║
║                                               ║
║    [CONTINUE] [RETRY] [MENU]                  ║
╚═══════════════════════════════════════════════╝
```

**Effects:**
- ASCII art "SUCCESS" with glitch animation
- Particle effects raining down
- Golden color scheme (#FFD700)
- Stats fade in sequentially

### 4.5 Level Editor Interface

**Layout**: Split-screen with toolbar

```
┌─────────────────────────────────────────────────┐
│ TOOLBAR:                                        │
│ [ENTITIES] [TEXT] [TERRAIN] [TEST] [SAVE]      │
├─────────────────────────────────────────────────┤
│                                                 │
│  [GRID EDITOR - 20×15]        [PALETTE]        │
│                                                 │
│  Click to place               ┌─────────────┐  │
│  Right-click to delete        │  PLAYER     │  │
│                                │  WALL       │  │
│                                │  ROCK       │  │
│                                │  FLAG       │  │
│                                │  TEXT_IS    │  │
│                                │  TEXT_WIN   │  │
│                                └─────────────┘  │
│                                                 │
│ [UNDO] [REDO] [CLEAR] [PROPERTIES]             │
└─────────────────────────────────────────────────┘
```

**Features:**
- Drag-and-drop entity placement
- Grid snapping
- Multi-select for bulk operations
- Live rule preview (shows active rules as you place text)
- Playtest mode (Test button runs BFS solver to verify solvability)

---

## 5. Animation Specifications

### 5.1 Timing Standards

| Action Type | Duration | Easing Function |
|------------|----------|-----------------|
| Entity Movement | 150ms | Ease-out quad |
| Rule Activation | 200ms | Ease-in-out cubic |
| Transformation | 400ms | Ease-in-out back |
| Screen Transition | 300ms | Linear |
| UI Fade | 250ms | Ease-in |
| Victory Sequence | 2000ms | Custom (multi-stage) |

### 5.2 Keyframe Animations

**Entity Idle Pulse**
```
Frame 0ms: Scale 1.0, Opacity 100%
Frame 500ms: Scale 1.05, Opacity 90%
Frame 1000ms: Scale 1.0, Opacity 100%
[Loop]
```

**Text Block Float**
```
Frame 0ms: Y offset 0px
Frame 1000ms: Y offset -3px
Frame 2000ms: Y offset 0px
[Loop]
```

**Rule Glitch Effect**
```
Frame 0ms: Normal position
Frame 50ms: X offset +5px, RGB split
Frame 100ms: X offset -3px
Frame 150ms: Normal position
Frame 200ms: Flash white (50% opacity)
[End]
```

---

## 6. Audio-Visual Synchronization

### 6.1 Sound Effect Triggers

| Visual Event | Sound Effect Type | Description |
|-------------|------------------|-------------|
| Entity Movement | Digital Beep | Low-pitched tone (120 Hz) |
| Push Multiple Entities | Synth Chord | Pitch increases per entity |
| Rule Activation | Digital Snap | Sharp, bright sound (2kHz) |
| Transformation | Materialization SFX | Whoosh + electrical buzz |
| Victory | Ascending Arpeggio | Triumphant synth melody |
| Defeat | Descending Glitch | Distorted error sound |
| Menu Navigation | Click | Soft mechanical keyboard sound |
| Undo | Reverse Whoosh | Time-rewinding effect |

### 6.2 Background Music

**Style**: Ambient Synthwave / Darksynth  
**Tempo**: 85-95 BPM  
**Instrumentation**:
- Analog synth pads (atmospheric)
- Arpeggiators (gentle, non-intrusive)
- Sub-bass (minimal, adds depth)
- Vinyl crackle texture (5% volume, nostalgia)

**Dynamic Music System**:
- **Exploring**: Minimal ambient layer
- **Solving (active)**: Add rhythmic elements
- **Near Victory**: Increase tempo, add melody
- **Stuck (unsolvable state)**: Tension sounds, dissonant notes

---

## 7. Accessibility Considerations

### 7.1 Colorblind Modes

**Deuteranopia (Red-Green) Mode**
- Subjects: Blue (`#0066FF`) instead of Cyan
- Verbs: Yellow (`#FFFF00`) instead of Magenta
- Properties: Orange (`#FF8800`) instead of Lime Green
- Add pattern overlays: Subjects (dots), Verbs (stripes), Properties (cross-hatch)

**Tritanopia (Blue-Yellow) Mode**
- Subjects: Pink (`#FF66B2`)
- Verbs: Teal (`#00CCAA`)
- Properties: Red (`#FF3333`)

### 7.2 Visual Accessibility

**High Contrast Mode**
- Increase brightness of all neon colors by 30%
- Thicker outlines (2px instead of 1px)
- Solid backgrounds for text (no transparency)

**Reduced Motion Mode**
- Disable screen shake, glitch effects
- Instant transitions instead of animations
- Static sprites (no idle animations)

**Text Scaling**
- Allow UI text size: 100%, 125%, 150%
- Grid scales proportionally

### 7.3 UI/UX Accessibility

**Screen Reader Support**
- All UI elements have text labels
- Grid position announcements (e.g., "Player at row 3, column 5")
- Rule changes announced (e.g., "New rule: FLAG IS WIN")

**Keyboard Navigation**
- Tab through all menu options
- Arrow keys for movement (always)
- Shortcut keys displayed next to menu items
- No mouse-only actions

---

## 8. Responsive Design (Multiple Resolutions)

### 8.1 Supported Resolutions

| Resolution | Grid Scale | UI Scale | Notes |
|-----------|-----------|----------|-------|
| 1920×1080 (1080p) | 3x | 100% | Default, optimal |
| 2560×1440 (1440p) | 4x | 125% | High detail |
| 3840×2160 (4K) | 6x | 150% | Ultra sharp |
| 1280×720 (720p) | 2x | 85% | Minimum spec |

### 8.2 Adaptive UI Elements

**Small Screens (≤1280×720)**
- Simplify HUD (remove decorative borders)
- Reduce particle effects density
- Smaller font sizes (minimum 12px readable)

**Large Screens (≥2560×1440)**
- Add ambient background elements (distant grid patterns)
- Increase particle count for richer effects
- Optional: Picture-in-picture level overview

---

## 9. Brand Identity

### 9.1 Logo Design

**Game Title**: "GLITCH IN THE SYSTEM"  
**Logo Style**:
- Monospaced font (VT323)
- "GLITCH" has chromatic aberration effect
- Underline cursor blinks after "SYSTEM"
- Background: Pixelated circuit board pattern
- Color: White text on black, with cyan glow

### 9.2 Icon Design (App Icon)

**Concept**: Stylized logic gate or corrupted text block  
**Design**:
- 512×512px base resolution
- Central element: The letters "IS" in magenta on black
- Surrounding: Cyan and lime green circuit traces
- Border: Neon frame with corner brackets `└ ┘`

---

## 10. Mood Board References

### 10.1 Visual Inspirations
- **Tron Legacy**: Light trails, neon grid aesthetics
- **Blade Runner 2049**: Color grading, neon noir atmosphere
- **Cyberpunk 2077**: UI design, glitch effects
- **Hotline Miami**: Bold neon colors, scanline filters
- **Hacknet**: Terminal-style UI, hacking aesthetic

### 10.2 Game Design References
- **Baba Is You**: Core mechanic inspiration
- **The Witness**: Environmental puzzle design, minimalism
- **Antichamber**: Abstract spaces, mind-bending logic
- **Stephen's Sausage Roll**: Tight puzzle design principles

---

## 11. Implementation Priorities

### Phase 1: Core Visuals (MVP)
- [ ] Basic entity sprites (8 entities minimum)
- [ ] Text block rendering with color coding
- [ ] Grid and background rendering
- [ ] Simple HUD with move counter
- [ ] Victory/defeat screens (basic)

### Phase 2: Polish & Effects
- [ ] Movement trails
- [ ] Rule activation glitch effects
- [ ] CRT scanline overlay
- [ ] Menu animations
- [ ] Sound effect integration

### Phase 3: Advanced Features
- [ ] All visual effects from effects library
- [ ] Dynamic music system
- [ ] Accessibility modes
- [ ] Level editor UI
- [ ] Particle systems

---

## 12. Design Deliverables Checklist

**For Development Team:**
- [ ] Sprite sheet (PNG, 32×32 tiles, all entities)
- [ ] Color palette reference (hex codes)
- [ ] Animation specifications (frame counts, timing)
- [ ] UI mockups (main menu, HUD, pause, victory)
- [ ] Sound effect list with descriptions
- [ ] Font files (VT323 or equivalent)

**For Marketing:**
- [ ] Logo variations (color, monochrome, icon only)
- [ ] Key art (promotional image)
- [ ] Screenshot templates
- [ ] Trailer storyboard (visual style guide)

---

**End of UI/UX Design Brief**
