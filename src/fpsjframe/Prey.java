package fpsjframe;

import java.awt.*;
import java.util.List;
import java.util.Random;

/**
 * Prey — the herbivore trophic layer.
 *
 * Drawing is handled directly inside this class (no separate PreyRenderer)
 * to avoid the circular-reference compilation problem where PreyRenderer.java
 * gets compiled before Prey.java is resolved, causing javac to type the
 * parameter as Object in the bytecode and producing a NoSuchMethodError at
 * runtime. This mirrors the pattern used by GrassRenderer except the renderer
 * is inlined so there is no external class referencing Prey by name.
 *
 * Reproduction only triggers when:
 * 1. Energy has reached MAX_ENERGY (full tank), AND
 * 2. At least two other living Prey are within SIGHT_RANGE tiles.
 */
/*
 * FOR NEXT TIME
 * -dont allow prey to stack on same time
 * 
 * -ensure sheild is working
 * 
 * -make bunnies die if no food within
 * certain period of time
 * 
 * -ensure graphs & counter is working
 */
public class Prey {

    private static final Random rng = new Random();

    // ── Renderer colours (previously in PreyRenderer) ────────────────────────
    private static final Color BODY_COLOR = new Color(190, 130, 55);
    private static final Color EAR_COLOR = new Color(230, 175, 100);
    private static final Color BELLY_COLOR = new Color(240, 210, 160);
    private static final Color EYE_COLOR = new Color(20, 10, 5);

    // ── Stats (set by player before sim starts, applied each tick by World) ──
    public static int ATTACK_POWER = 5;
    public static int DEFENSE_POWER = 5;
    public static int MOVEMENT_POWER = 5;
    public static int SIGHT_RANGE = 5;

    // ── Energy ──
    private static final int MAX_ENERGY = 20;
    private int energy;

    /**
     * Shield works exactly as in Grass: each energy unit has a shield worth
     * DEFENSE_POWER. A predator must break the shield before removing an energy
     * unit. Ready for Carnivores to call takeDamage() on this class later.
     */
    private int shield;

    // ── Position (pixels, smooth movement) ──
    private float px;
    private float py;

    // ── Current tile (derived from px/py every tick) ──
    private int currentRow;
    private int currentCol;

    // ── Wander target (used when no Grass is in sight range) ──
    private int wanderRow;
    private int wanderCol;

    // ── Death / fade ──
    private boolean dead = false;
    private int fadeTicksRemaining = 0;
    private static final int FADE_DURATION = 60;

    // ── Attack cooldown ──
    private int attackTicksRemaining;

    // ── Metabolic drain (passive energy decay) ──
    private int decayTicksRemaining;

    // 480 ticks = 8 s between energy drains at default speed.
    private static final int BASE_DECAY_INTERVAL = 480;

    // ── Reproduction cooldown (prevents instant re-breeding after birth) ──
    private int reproductionCooldown = 0;
    private static final int REPRODUCTION_COOLDOWN = 360; // 6 s at 60 fps

    // ─────────────────────────────────────────────────────────────────────────

    public Prey(float startPx, float startPy) {
        this.px = startPx;
        this.py = startPy;
        this.energy = MAX_ENERGY / 2;
        this.shield = DEFENSE_POWER;

        // Stagger initial attack cooldowns so all three starting prey do not
        // fire their first bite on the exact same tick.
        int interval = attackInterval();
        this.attackTicksRemaining = rng.nextInt(interval) + 1;

        this.decayTicksRemaining = decayInterval();
        updateCurrentTile();
        pickWanderTarget();
    }

    // ── Interval helpers ─────────────────────────────────────────────────────

    /**
     * 150 / AP gives a default of 30 ticks per bite — slower than the original
     * 90/AP=18 that let three synchronised prey kill one grass in 1.2 seconds.
     */
    private int attackInterval() {
        return Math.max(1, (int) (150.0 / ATTACK_POWER));
    }

    private int decayInterval() {
        return Math.max(60, BASE_DECAY_INTERVAL - MOVEMENT_POWER * 8);
    }

    // ── Main tick ─────────────────────────────────────────────────────────────

    public void tick(List<Grass> grassList, List<Prey> preyList) {
        if (dead) {
            if (fadeTicksRemaining > 0)
                fadeTicksRemaining--;
            return;
        }

        // ── Metabolic drain ──────────────────────────────────────────────────
        decayTicksRemaining--;
        if (decayTicksRemaining <= 0) {
            decayTicksRemaining = decayInterval();
            energy--;
            if (energy <= 0) {
                triggerDeath();
                return;
            }
        }

        if (reproductionCooldown > 0)
            reproductionCooldown--;

        updateCurrentTile();

        // ── Hunt or wander ───────────────────────────────────────────────────
        Grass target = findNearestGrass(grassList);

        if (target != null) {
            float targetPx = target.getPx() + FPSJFrame.TILE_SIZE * 0.5f;
            float targetPy = target.getPy();
            moveToward(targetPx, targetPy);

            float dx = target.getPx() - px;
            float dy = target.getPy() - py;
            float distSq = dx * dx + dy * dy;
            float strikeRangeSq = (FPSJFrame.TILE_SIZE * 1.5f) * (FPSJFrame.TILE_SIZE * 1.5f);
            if (distSq <= strikeRangeSq) {
                attackTicksRemaining--;
                if (attackTicksRemaining <= 0) {
                    attackTicksRemaining = attackInterval();
                    boolean killed = target.takeDamage(ATTACK_POWER);
                    energy = Math.min(MAX_ENERGY, energy + (killed ? 5 : 1));
                }
            }
        } else {
            float wanderPx = wanderCol * FPSJFrame.TILE_SIZE;
            float wanderPy = wanderRow * FPSJFrame.TILE_SIZE;
            float dx = wanderPx - px;
            float dy = wanderPy - py;
            float distSq = dx * dx + dy * dy;
            if (distSq < (FPSJFrame.TILE_SIZE * FPSJFrame.TILE_SIZE)) {
                pickWanderTarget();
            } else {
                moveToward(wanderPx, wanderPy);
            }
        }

        // ── Social reproduction check ────────────────────────────────────────
        if (energy >= MAX_ENERGY && reproductionCooldown <= 0) {
            if (countNearbyPrey(preyList) >= 2) {
                reproduce(preyList);
            }
        }
    }

    // ── Movement ─────────────────────────────────────────────────────────────

    private void moveToward(float tx, float ty) {
        float speed = MOVEMENT_POWER * 0.5f;
        float dx = tx - px;
        float dy = ty - py;
        float dist = (float) Math.sqrt(dx * dx + dy * dy);
        if (dist > 0.5f) {
            float step = Math.min(speed, dist);
            px += (dx / dist) * step;
            py += (dy / dist) * step;
        }
        px = Math.max(0, Math.min((FPSJFrame.GRID_COLS - 1) * FPSJFrame.TILE_SIZE, px));
        py = Math.max(0, Math.min((FPSJFrame.GRID_ROWS - 1) * FPSJFrame.TILE_SIZE, py));
    }

    private void pickWanderTarget() {
        wanderRow = rng.nextInt(FPSJFrame.GRID_ROWS);
        wanderCol = rng.nextInt(FPSJFrame.GRID_COLS);
    }

    // ── Hunting helpers ───────────────────────────────────────────────────────

    private Grass findNearestGrass(List<Grass> grassList) {
        Grass best = null;
        double bestDistSq = Double.MAX_VALUE;
        double maxDist = SIGHT_RANGE * (double) FPSJFrame.TILE_SIZE;
        double maxDistSq = maxDist * maxDist;

        for (Grass g : grassList) {
            if (!g.isSettled() || g.isDying())
                continue;
            double dx = g.getPx() - px;
            double dy = g.getPy() - py;
            double dSq = dx * dx + dy * dy;
            if (dSq <= maxDistSq && dSq < bestDistSq) {
                bestDistSq = dSq;
                best = g;
            }
        }
        return best;
    }

    // ── Social helpers ────────────────────────────────────────────────────────

    private int countNearbyPrey(List<Prey> preyList) {
        int count = 0;
        double maxDist = SIGHT_RANGE * (double) FPSJFrame.TILE_SIZE;
        double maxDistSq = maxDist * maxDist;
        for (Prey p : preyList) {
            if (p == this || p.isDying())
                continue;
            double dx = p.px - px;
            double dy = p.py - py;
            if (dx * dx + dy * dy <= maxDistSq)
                count++;
        }
        return count;
    }

    // ── Reproduction ──────────────────────────────────────────────────────────

    private void reproduce(List<Prey> preyList) {
        energy = MAX_ENERGY / 2;
        reproductionCooldown = REPRODUCTION_COOLDOWN;

        float offPx = px + (rng.nextFloat() * 2f - 1f) * FPSJFrame.TILE_SIZE * 2;
        float offPy = py + (rng.nextFloat() * 2f - 1f) * FPSJFrame.TILE_SIZE * 2;
        offPx = Math.max(0, Math.min((FPSJFrame.GRID_COLS - 1) * FPSJFrame.TILE_SIZE, offPx));
        offPy = Math.max(0, Math.min((FPSJFrame.GRID_ROWS - 1) * FPSJFrame.TILE_SIZE, offPy));

        Prey offspring = new Prey(offPx, offPy);
        offspring.energy = MAX_ENERGY / 2;
        preyList.add(offspring);
    }

    // ── Damage (called by Carnivores in a future trophic layer) ───────────────

    public boolean takeDamage(int attackPower) {
        shield -= attackPower;
        if (shield <= 0) {
            energy--;
            shield = DEFENSE_POWER;
            if (energy <= 0) {
                triggerDeath();
                return true;
            }
        }
        return false;
    }

    // ── Internal helpers ──────────────────────────────────────────────────────

    private void updateCurrentTile() {
        currentRow = Math.max(0, Math.min(FPSJFrame.GRID_ROWS - 1,
                (int) (py / FPSJFrame.TILE_SIZE)));
        currentCol = Math.max(0, Math.min(FPSJFrame.GRID_COLS - 1,
                (int) (px / FPSJFrame.TILE_SIZE)));
    }

    private void triggerDeath() {
        dead = true;
        fadeTicksRemaining = FADE_DURATION;
    }

    // ── Rendering (inlined — no separate PreyRenderer class) ─────────────────

    public void draw(Graphics2D g, int hoverRow, int hoverCol) {
        // Prey renders in the top-right quadrant of its current tile,
        // so it doesn't overlap GrassRenderer which uses the top-left.
        int tileHalf = FPSJFrame.TILE_SIZE / 2;
        int drawX = (int) px + tileHalf;
        int drawY = (int) py;
        int cx = drawX + tileHalf / 2;
        int cy = drawY + tileHalf / 2;

        Composite original = g.getComposite();
        if (dead && fadeTicksRemaining > 0) {
            float alpha = fadeTicksRemaining / (float) FADE_DURATION;
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        }

        drawCreature(g, cx, cy);

        if (currentRow == hoverRow && currentCol == hoverCol && !dead) {
            drawBars(g, drawX, drawY);
        }

        g.setComposite(original);
    }

    private void drawCreature(Graphics2D g, int cx, int cy) {
        int bw = 11, bh = 7;
        int bodyTop = cy - bh / 2 + 2;

        // Body
        g.setColor(BODY_COLOR);
        g.fillOval(cx - bw / 2, bodyTop, bw, bh);

        // Belly highlight
        g.setColor(BELLY_COLOR);
        g.fillOval(cx - bw / 2 + 1, bodyTop + bh / 2, bw - 2, bh / 2);

        // Left ear
        g.setColor(EAR_COLOR);
        g.fillPolygon(new int[] { cx - 4, cx - 2, cx - 1 },
                new int[] { bodyTop, bodyTop - 5, bodyTop }, 3);

        // Right ear
        g.fillPolygon(new int[] { cx + 1, cx + 3, cx + 5 },
                new int[] { bodyTop, bodyTop - 5, bodyTop }, 3);

        // Eye
        g.setColor(EYE_COLOR);
        g.fillOval(cx + 2, bodyTop + 1, 2, 2);
    }

    private void drawBars(Graphics2D g, int x, int y) {
        int barWidth = FPSJFrame.TILE_SIZE / 2 - 2;
        int barHeight = 3;
        int barX = x + 1;

        // Shield bar
        int shieldBarY = y - 10;
        g.setColor(Color.DARK_GRAY);
        g.fillRect(barX, shieldBarY, barWidth, barHeight);
        g.setColor(new Color(80, 160, 255));
        g.fillRect(barX, shieldBarY, (int) (getShieldRatio() * barWidth), barHeight);

        // Energy bar
        int energyBarY = shieldBarY + barHeight + 1;
        g.setColor(Color.DARK_GRAY);
        g.fillRect(barX, energyBarY, barWidth, barHeight);
        float er = getEnergyRatio();
        g.setColor(new Color((int) ((1 - er) * 200), (int) (er * 200), 0));
        g.fillRect(barX, energyBarY, (int) (er * barWidth), barHeight);
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public float getPx() {
        return px;
    }

    public float getPy() {
        return py;
    }

    public int getCurrentRow() {
        return currentRow;
    }

    public int getCurrentCol() {
        return currentCol;
    }

    public float getFadeAlpha() {
        return fadeTicksRemaining / (float) FADE_DURATION;
    }

    public float getEnergyRatio() {
        return Math.min(1f, Math.max(0f, energy / (float) MAX_ENERGY));
    }

    public float getShieldRatio() {
        return Math.min(1f, Math.max(0f, shield / (float) DEFENSE_POWER));
    }

    public boolean isDead() {
        return dead && fadeTicksRemaining <= 0;
    }

    public boolean isDying() {
        return dead;
    }
}
