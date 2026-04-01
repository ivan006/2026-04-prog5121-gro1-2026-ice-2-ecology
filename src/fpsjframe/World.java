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

    // ── Grass config ──────────────────────────────────────────────────────────
    public final int attackPower;
    public final int defensePower;
    public final int movementPower;
    public final int sightRange;

    // ── Prey config ───────────────────────────────────────────────────────────
    public final int preyAttackPower;
    public final int preyDefensePower;
    public final int preyMovementPower;
    public final int preySightRange;

    // ── Carnivore config ──────────────────────────────────────────────────────
    public final int carnAttackPower;
    public final int carnDefensePower;
    public final int carnMovementPower;
    public final int carnSightRange;

    // Status
    private volatile Status status = Status.PAUSED;

    // Simulation state
    private static final int GRID_COLS  = FPSJFrame.GRID_COLS;
    private static final int GRID_ROWS  = FPSJFrame.GRID_ROWS;
    private static final long TICK_NS   = 1_000_000_000L / 60;

    final Tile[][]        grid       = new Tile[GRID_ROWS][GRID_COLS];
    final List<Grass>     grassList  = new CopyOnWriteArrayList<>();
    final List<Prey>      preyList   = new CopyOnWriteArrayList<>();
    final List<Carnivore> carnList   = new CopyOnWriteArrayList<>();
    final Hud hud = new Hud();

    private boolean gridFull    = false;
    private int     claimedCount = 0;
    private Thread  simThread;

    // ── Constructor ──────────────────────────────────────────────────────────

    public World(String name,
                 int attackPower,   int defensePower,   int movementPower,   int sightRange,
                 int preyAttack,    int preyDefense,    int preyMovement,    int preySight,
                 int carnAttack,    int carnDefense,    int carnMovement,    int carnSight) {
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

        this.carnAttackPower   = carnAttack;
        this.carnDefensePower  = carnDefense;
        this.carnMovementPower = carnMovement;
        this.carnSightRange    = carnSight;

        this.createdAt = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm"));

        initGrid();
        applyConfig();
        spawnInitialGrass();
        spawnInitialPrey();
        spawnInitialCarnivores();
    }

    // ── Config ───────────────────────────────────────────────────────────────

    private void applyConfig() {
        Grass.ATTACK_POWER     = attackPower;
        Grass.DEFENSE_POWER    = defensePower;
        Grass.MOVEMENT_POWER   = movementPower;
        Grass.SIGHT_RANGE      = sightRange;

        Prey.ATTACK_POWER      = preyAttackPower;
        Prey.DEFENSE_POWER     = preyDefensePower;
        Prey.MOVEMENT_POWER    = preyMovementPower;
        Prey.SIGHT_RANGE       = preySightRange;

        Carnivore.ATTACK_POWER   = carnAttackPower;
        Carnivore.DEFENSE_POWER  = carnDefensePower;
        Carnivore.MOVEMENT_POWER = carnMovementPower;
        Carnivore.SIGHT_RANGE    = carnSightRange;
    }

    // ── Grid init ─────────────────────────────────────────────────────────────

    private void initGrid() {
        for (int row = 0; row < GRID_ROWS; row++)
            for (int col = 0; col < GRID_COLS; col++)
                grid[row][col] = new Tile();
    }

    // ── Spawning ──────────────────────────────────────────────────────────────

    /**
     * 5 grass blades in a cross pattern at grid centre.
     */
    private void spawnInitialGrass() {
        int cr = GRID_ROWS / 2;
        int cc = GRID_COLS / 2;

        int[][] seeds = {
            { cr,     cc     },
            { cr - 2, cc     },
            { cr + 2, cc     },
            { cr,     cc - 2 },
            { cr,     cc + 2 }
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
     * 3 prey in the top-left quadrant — far from the starting grass cluster.
     */
    private void spawnInitialPrey() {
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

    /**
     * 3 carnivores in the bottom-right corner — far from both the grass cluster
     * and the starting prey group. This gives prey ~400+ ticks to establish a
     * population before the first carnivore arrives.
     *
     * They are placed close enough to each other to satisfy the social
     * reproduction gate (>= 2 within SIGHT_RANGE).
     */
    private void spawnInitialCarnivores() {
        int[][] positions = {
            { GRID_ROWS - 3, GRID_COLS - 3 },
            { GRID_ROWS - 3, GRID_COLS - 6 },
            { GRID_ROWS - 5, GRID_COLS - 4 }
        };

        for (int[] pos : positions) {
            int r = Math.max(0, Math.min(GRID_ROWS - 1, pos[0]));
            int c = Math.max(0, Math.min(GRID_COLS - 1, pos[1]));
            carnList.add(new Carnivore(
                    c * FPSJFrame.TILE_SIZE,
                    r * FPSJFrame.TILE_SIZE));
        }
    }

    // ── Tile lifecycle callbacks ──────────────────────────────────────────────

    public void onTileClaimed() {
        claimedCount++;
        if (claimedCount >= GRID_ROWS * GRID_COLS)
            gridFull = true;
    }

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
                    System.err.println("[World " + name + "] tick() threw: " + e);
                    e.printStackTrace();
                }
            }
            try { Thread.sleep(1); } catch (InterruptedException e) { return; }
        }
    }

    // Elapsed time tracking
    private long elapsedMs    = 0;
    private long lastResumeMs = 0;

    // ── Simulation tick ───────────────────────────────────────────────────────

    private void tick() {
        applyConfig();

        // ── Tick Grass ──────────────────────────────────────────────────────
        for (Grass g : grassList)
            g.tick(grid, grassList, this);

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

        // ── Tick Carnivores ─────────────────────────────────────────────────
        for (Carnivore c : carnList)
            c.tick(preyList, carnList);

        carnList.removeIf(Carnivore::isDead);

        // ── Population counts → graph ────────────────────────────────────────
        int grassPop = (int) grassList.stream().filter(gr -> !gr.isDying()).count();
        int preyPop  = (int) preyList.stream().filter(pr -> !pr.isDying()).count();
        int carnPop  = (int) carnList.stream().filter(ca -> !ca.isDying()).count();
        hud.tick(grassPop, preyPop, carnPop);
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public String getId()           { return id; }
    public String getName()         { return name; }
    public void   setName(String n) { name = n; }
    public String getCreatedAt()    { return createdAt; }
    public Status getStatus()       { return status; }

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

    public int getCarnivorePopulation() {
        return (int) carnList.stream().filter(ca -> !ca.isDying()).count();
    }
}
