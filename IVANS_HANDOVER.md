# IVANS_HANDOVER.md

## Ecological Simulation — Codebase Overview

---

### What is this?

A Java Swing ecological simulation game. Organisms (currently only Grass) live on a 50×30 tile grid, consume energy, reproduce, and die. The architecture is designed so Herbivores and Carnivores can be added later with minimal changes. Multiple independent simulations ("Worlds") can run simultaneously in the background, each on its own thread.

---

### File-by-file

---

#### `FPSJFrame.java`

The entry point. Contains global grid constants (`GRID_COLS`, `GRID_ROWS`, `TILE_SIZE`, `WIDTH`, `HEIGHT`) used across the whole codebase. The `main` method initialises FlatLaf (the UI theme library), creates the main `JFrame`, and wires together the three navigation methods: `showSelect`, `showCreate`, and `showSim`. Nothing about the simulation itself lives here — it's purely a constants file and a navigation router.

---

#### `World.java`

The core simulation unit. Each World owns its own tile grid, grass list, HUD, and background daemon thread. It runs at 60 ticks per second and pauses/resumes on command. It also tracks elapsed simulation time — critically, the timer only advances while the world is running, not while paused. When you exit a world, it keeps ticking in the background. Multiple worlds can exist simultaneously. Config (attack, defense, speed, sight) is set once at creation and applied to organisms on each tick.

---

#### `WorldManager.java`

A static registry of all active worlds for the session. Provides `createWorld()` (factory method — names the world, constructs it, starts its thread) and `removeWorld()` (pauses and removes it). Worlds are in-memory only — they don't survive app close. No max world count.

---

#### `Grass.java`

The Grass organism. Each blade of grass is an independent agent. Behaviour: spawns at grid centre, seeks the nearest unclaimed tile within its sight range, moves toward it, settles, gains energy via photosynthesis (the "attack" interval), and reproduces when full. If no free tile exists within sight range, it dies and fades out. Uses `CopyOnWriteArrayList` for thread safety between the sim thread and the paint thread. Static config fields (`ATTACK_POWER`, `DEFENSE_POWER`, `MOVEMENT_POWER`, `SIGHT_RANGE`) are set per-world tick.

---

#### `GrassRenderer.java`

All drawing logic for a single Grass blade — tuft shape, energy bar, shield bar, fade alpha. Separated from `Grass.java` so the organism logic stays clean. Called from `Grass.draw()`.

---

#### `Tile.java`

Represents a single cell in the grid. Currently just tracks whether it is claimed by a grass organism (`claimedByGrass` flag). Designed to be extended when Herbivores and Carnivores are added.

---

#### `Hud.java`

Owns the `GraphModal` instance for a given world. Provides `tick()` (feeds population samples to the graph), `toggleGraph()`, `isGraphVisible()`, and a no-op `draw()` (the modal is now a real Swing component, not drawn on canvas). Thin wrapper — exists to keep `World` decoupled from UI concerns.

---

#### `GraphModal.java`

A real `JPanel` that renders population graphs for all three organism types. Lives on a `JLayeredPane` inside `SimPanel`, positioned with a fixed margin. Contains three `OrganismGraph` inner panels (also `JPanel`s with custom `paintComponent`) stacked vertically, each taking one third of the height. Shared pagination controls a single timeline — all graphs always show the same time window. Grass is active; Herbivore and Carnivore show "Coming soon" placeholders. Grid lines: Y-axis thick every 500 / fine every 100; X-axis thick every 10s / fine every 2s. Pages are 2 minutes wide.

---

#### `SimPanel.java`

The in-simulation viewer. Does not own or run the simulation — it just renders whichever `World` it is given. Structure: a FlatLaf top bar (world name, grass count, elapsed time, Graphs/Pause/Exit buttons) above a `JLayeredPane` containing the canvas (pure `paintComponent` grid + grass drawing) and the `GraphModal` floating on top. The repaint timer runs at 60fps independently of the world's tick thread. ESC closes the modal if open, exits the sim if not.

---

#### `WorldSelectScreen.java`

The home screen. Lists all active worlds in cards. Each card shows: world name, creation date, a table of organism config (Attack, Defense, Speed, Sight) and current population per organism type, and Enter/Pause/Delete buttons. Auto-refreshes every 2 seconds so population counts stay live. Pause can be toggled from here without entering the world.

---

#### `CreateWorldPanel.java`

The world creation form. Shows a table with one row per organism type and slider columns for Attack, Defense, Speed, and Sight. Grass row is active with real sliders; Herbivore and Carnivore rows show dashes. World name field at the top defaults to "New World". On submit, calls `WorldManager.createWorld()` and navigates straight into the new simulation.

---

### Key design principles

- **Worlds are self-contained.** Each world runs its own thread, owns its own data, and has no shared mutable state with other worlds. Thread safety on the grass list is handled by `CopyOnWriteArrayList`.
- **The viewer is stateless.** `SimPanel` only reads from the world — it never writes to it except via button actions. Swapping which world you're viewing is trivial.
- **UI is layered.** Management screens (WorldSelect, CreateWorld) use FlatLaf Swing components. The simulation canvas uses raw `Graphics2D`. The graph modal bridges both — it is a real Swing `JPanel` but its graphs are drawn with `Graphics2D` inside `paintComponent`.
- **Adding a new organism** means: adding config fields to `World`, a new organism class following the `Grass` pattern, a new `OrganismGraph` activation in `GraphModal`, and a new row in `CreateWorldPanel` and `WorldSelectScreen` tables.

---

### External dependency

**FlatLaf 3.4.1** (`lib/flatlaf-3.4.1.jar`) — dark theme for Swing. Loaded via reflection so the project compiles without it. Run via `run.bat` from the project root.
