package fpsjframe;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class World implements Runnable {

    public enum Status {
        RUNNING, PAUSED
    }

    // Identity
    private final String id;
    private String name;
    private final String createdAt;

    // ── Grass config (set once at creation) ──────────────────────────────────
    public final int attackPower;
    public final int defensePower;
    public final int movementPower;
    public final int sightRange;

    // ── Prey config (set once at creation) ───────────────────────────────────
    public final int preyAttackPower;
    public final int preyDefensePower;
    public final int preyMovementPower;
    public final int preySightRange;

    // Status
    private volatile Status status = Status.PAUSED;

    // Simulation state
    private static final int GRID_COLS = FPSJFrame.GRID_COLS;
    private static final int GRID_ROWS = FPSJFrame.GRID_ROWS;
    private static final long TICK_NS = 1_000_000_000L / 60;

    final Tile[][]    grid      = new Tile[GRID_ROWS][GRID_COLS];
    final List<Grass> grassList = new CopyOnWriteArrayList<>();
    final List<Prey>  preyList  = new CopyOnWriteArrayList<>();
    final Hud hud = new Hud();

    private boolean gridFull = false;
    private int claimedCount = 0;
    private Thread simThread;

    // ── Constructor ──────────────────────────────────────────────────────────

    public World(String name,
                 int attackPower,  int defensePower,  int movementPower,  int sightRange,
                 int preyAttack,   int preyDefense,   int preyMovement,   int preySight) {
        this.id   = java.util.UUID.randomUUID().toString();
        this.name = name;
        this.attackPower   = attackPower;
        this.defensePower  = defensePower;
        this.movementPower = movementPower;
        this.sightRange    = sightRange;
        this.preyAttackPower   = preyAttack;
        this.preyDefensePower  = preyDefense;
        this.preyMovementPower = preyMovement;
        this.preySightRange    = preySight;
        this.createdAt = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm"));

        initGrid();
        applyConfig();
        spawnInitialGrass();
        spawnInitialPrey();
    }

    // ── Config ───────────────────────────────────────────────────────────────

    private void applyConfig() {
        Grass.ATTACK_POWER   = attackPower;
        Grass.DEFENSE_POWER  = defensePower;
        Grass.MOVEMENT_POWER = movementPower;
        Grass.SIGHT_RANGE    = sightRange;
        Prey.ATTACK_POWER    = preyAttackPower;
        Prey.DEFENSE_POWER   = preyDefensePower;
        Prey.MOVEMENT_POWER  = preyMovementPower;
        Prey.SIGHT_RANGE     = preySightRange;
    }

    // ── Grid init ─────────────────────────────────────────────────────────────

    private void initGrid() {
        for (int row = 0; row < GRID_ROWS; row++)
            for (int col = 0; col < GRID_COLS; col++)
                grid[row][col] = new Tile();
    }

    // ── Spawning ──────────────────────────────────────────────────────────────

    /**
     * Spawns 5 grass blades in a cross pattern at the centre of the grid.
     *
     * Starting with 5 blades (rather than 1) gives the grass population a
     * fighting chance to spread and stabilise before prey arrive.
     * The cross keeps them within a short distance so offspring can still
     * find unclaimed tiles nearby via SIGHT_RANGE.
     *
     *      FIX — previously only 1 blade was spawned. 3 prey arriving within
     *      1.2 seconds killed it before it could ever reproduce (needs 240 ticks
     *      to fill energy from 10 → 20, but died at tick 72).
     */
    private void spawnInitialGrass() {
        int cr = GRID_ROWS / 2;
        int cc = GRID_COLS / 2;

        // Centre + 4 cardinal neighbours — each 2 tiles apart
        int[][] seeds = {
            { cr,     cc     },  // centre
            { cr - 2, cc     },  // north
            { cr + 2, cc     },  // south
            { cr,     cc - 2 },  // west
            { cr,     cc + 2 }   // east
        };

        for (int[] pos : seeds) {
            int r = Math.max(0, Math.min(GRID_ROWS - 1, pos[0]));
            int c = Math.max(0, Math.min(GRID_COLS - 1, pos[1]));
            grassList.add(new Grass(
                    c * FPSJFrame.TILE_SIZE,
                    r * FPSJFrame.TILE_SIZE,
                    r, c));
        }
    }

    /**
     * Spawns 3 prey together in the top-left quadrant of the grid — far from
     * the starting grass cluster at the centre.
     *
     * FIX — previously prey spawned within 2-3 tiles of the single starting
     * grass blade. All 3 saw it immediately (SIGHT_RANGE = 5 tiles) and
     * killed it in 1.2 seconds. The grass never had a chance to reproduce.
     *
     * Spawning in the opposite corner gives the grass ~340 ticks (≈ 5.6 s)
     * before prey arrive — enough time for the cross-pattern grass to begin
     * reproducing. The 3 prey are still close enough to each other to satisfy
     * the social reproduction requirement (≥ 2 within SIGHT_RANGE).
     */
    private void spawnInitialPrey() {
        // Top-left quadrant, small cluster (within 5 tiles of each other)
        int[][] positions = {
            { 2, 2 },
            { 2, 5 },
            { 4, 3 }
        };

        for (int[] pos : positions) {
            preyList.add(new Prey(
                    pos[1] * FPSJFrame.TILE_SIZE,
                    pos[0] * FPSJFrame.TILE_SIZE));
        }
    }

    // ── Tile lifecycle callbacks ──────────────────────────────────────────────

    /** Called by Grass when it successfully claims a tile. */
    public void onTileClaimed() {
        claimedCount++;
        if (claimedCount >= GRID_ROWS * GRID_COLS)
            gridFull = true;
    }

    /** Called when a Grass tile is freed so the space is available again. */
    public void onTileReleased() {
        if (claimedCount > 0) claimedCount--;
        gridFull = false;
    }

    public boolean isGridFull() { return gridFull; }

    // ── Thread control ────────────────────────────────────────────────────────

    public void startThread() {
        lastResumeMs = System.currentTimeMillis();
        status = Status.RUNNING;
        simThread = new Thread(this, "world-" + id);
        simThread.setDaemon(true);
        simThread.start();
    }

    public void pause() {
        if (status == Status.RUNNING) {
            elapsedMs += System.currentTimeMillis() - lastResumeMs;
        }
        status = Status.PAUSED;
    }

    public void resume() {
        if (status == Status.PAUSED) {
            lastResumeMs = System.currentTimeMillis();
            status = Status.RUNNING;
            if (simThread == null || !simThread.isAlive()) {
                simThread = new Thread(this, "world-" + id);
                simThread.setDaemon(true);
                simThread.start();
            }
        }
    }

    @Override
    public void run() {
        long lastTime = System.nanoTime();
        while (true) {
            if (status == Status.PAUSED) {
                try { Thread.sleep(100); } catch (InterruptedException e) { return; }
                continue;
            }
            long now = System.nanoTime();
            if (now - lastTime >= TICK_NS) {
                lastTime = now;
                try {
                    tick();
                } catch (Exception e) {
                    // Catch any runtime exception so the thread doesn't die
                    // silently (which would make the sim appear frozen while
                    // the elapsed-time counter keeps running on the EDT).
                    System.err.println("[World " + name + "] tick() threw: " + e);
                    e.printStackTrace();
                }
            }
            try { Thread.sleep(1); } catch (InterruptedException e) { return; }
        }
    }

    // Elapsed time — only accumulates while RUNNING
    private long elapsedMs = 0;
    private long lastResumeMs = 0;

    // ── Simulation tick ───────────────────────────────────────────────────────

    private void tick() {
        applyConfig();

        // ── Tick Grass ──────────────────────────────────────────────────────
        for (Grass g : grassList)
            g.tick(grid, grassList, this);

        // Remove fully faded dead grass; release their tiles for regrowth
        grassList.removeIf(g -> {
            if (g.isDead()) {
                int r = g.getClaimedRow();
                int c = g.getClaimedCol();
                if (r >= 0 && c >= 0) {
                    grid[r][c].releaseGrass();
                    onTileReleased();
                }
                return true;
            }
            return false;
        });

        // ── Tick Prey ───────────────────────────────────────────────────────
        for (Prey p : preyList)
            p.tick(grassList, preyList);

        preyList.removeIf(Prey::isDead);

        // ── Population counts → graph ────────────────────────────────────────
        int grassPop = (int) grassList.stream().filter(gr -> !gr.isDying()).count();
        int preyPop  = (int) preyList.stream().filter(pr -> !pr.isDying()).count();
        hud.tick(grassPop, preyPop);
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public String getId()        { return id; }
    public String getName()      { return name; }
    public void   setName(String n) { name = n; }
    public String getCreatedAt() { return createdAt; }
    public Status getStatus()    { return status; }

    public String getElapsedTime() {
        long total = elapsedMs;
        if (status == Status.RUNNING)
            total += System.currentTimeMillis() - lastResumeMs;
        long s = (total / 1000) % 60;
        long m = (total / 60000) % 60;
        long h = total / 3600000;
        return String.format("%02d:%02d:%02d", h, m, s);
    }

    public int getGrassPopulation() {
        return (int) grassList.stream().filter(gr -> !gr.isDying()).count();
    }

    public int getPreyPopulation() {
        return (int) preyList.stream().filter(pr -> !pr.isDying()).count();
    }
}
