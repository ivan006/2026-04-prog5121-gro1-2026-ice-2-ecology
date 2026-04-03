package fpsjframe;

import java.awt.*;
import java.util.List;
import java.util.Random;

/**
 * Carnivore — the apex predator trophic layer.
 *
 * Mirrors the structure of Prey exactly:
 *   - Hunts Prey instead of Grass
 *   - Uses the same energy / shield / decay / reproduction pattern
 *   - Drawing delegated to CarnivoreRenderer
 *
 * Reproduction requires MAX_ENERGY and >= 2 other living Carnivores nearby
 * (same social gate used by Prey).
 */
public class Carnivore {

    private static final Random rng = new Random();
    private static final CarnivoreRenderer renderer = new CarnivoreRenderer();

    // ── Stats (set by player before sim starts, applied each tick by World) ──
    public static int ATTACK_POWER   = 5;
    public static int DEFENSE_POWER  = 5;
    public static int MOVEMENT_POWER = 5;
    public static int SIGHT_RANGE    = 5;

    // ── Energy ──
    private static final int MAX_ENERGY = 20;
    private int energy;

    /**
     * Shield works identically to Grass and Prey: each energy unit is protected
     * by a shield worth DEFENSE_POWER. A predator must break the shield before
     * removing an energy unit.
     */
    private int shield;

    // ── Position (pixels, smooth movement) ──
    private float px;
    private float py;

    // ── Current tile (derived from px/py every tick) ──
    private int currentRow;
    private int currentCol;

    // ── Wander target (used when no Prey is in sight range) ──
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

    // 600 ticks = 10 s between energy drains — carnivores burn energy slower
    // than prey, giving them time to locate prey across the larger grid.
    private static final int BASE_DECAY_INTERVAL = 600;

    // ── Reproduction cooldown ──
    private int reproductionCooldown = 0;
    private static final int REPRODUCTION_COOLDOWN = 480; // 8 s at 60 fps

    // ─────────────────────────────────────────────────────────────────────────

    public Carnivore(float startPx, float startPy) {
        this.px     = startPx;
        this.py     = startPy;
        this.energy = MAX_ENERGY / 2;
        this.shield = DEFENSE_POWER;

        // Stagger initial attack cooldowns
        int interval = attackInterval();
        this.attackTicksRemaining = rng.nextInt(interval) + 1;

        this.decayTicksRemaining = decayInterval();
        updateCurrentTile();
        pickWanderTarget();
    }

    // ── Interval helpers ─────────────────────────────────────────────────────

    /**
     * 180 / AP → default 36 ticks per bite.
     * Slightly slower than Prey vs Grass (150/AP=30) so carnivores can't
     * instantly delete every prey they touch.
     */
    private int attackInterval() {
        return Math.max(1, (int) (180.0 / ATTACK_POWER));
    }

    private int decayInterval() {
        return Math.max(60, BASE_DECAY_INTERVAL - MOVEMENT_POWER * 8);
    }

    // ── Main tick ─────────────────────────────────────────────────────────────

    public void tick(List<Prey> preyList, List<Carnivore> carnList) {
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
        Prey target = findNearestPrey(preyList);

        if (target != null) {
            // Move toward the centre of the prey's tile
            float targetPx = target.getPx() + FPSJFrame.TILE_SIZE * 0.5f;
            float targetPy = target.getPy() + FPSJFrame.TILE_SIZE * 0.5f;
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
                    // Gain more energy for a kill than a partial hit
                    energy = Math.min(MAX_ENERGY, energy + (killed ? 6 : 1));
                }
            }
        } else {
            // Wander until prey is spotted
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
            if (countNearbyCarnivores(carnList) >= 2) {
                reproduce(carnList);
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

    private Prey findNearestPrey(List<Prey> preyList) {
        Prey best = null;
        double bestDistSq = Double.MAX_VALUE;
        double maxDist   = SIGHT_RANGE * (double) FPSJFrame.TILE_SIZE;
        double maxDistSq = maxDist * maxDist;

        for (Prey p : preyList) {
            if (p.isDying()) continue;
            double dx = p.getPx() - px;
            double dy = p.getPy() - py;
            double dSq = dx * dx + dy * dy;
            if (dSq <= maxDistSq && dSq < bestDistSq) {
                bestDistSq = dSq;
                best = p;
            }
        }
        return best;
    }

    // ── Social helpers ────────────────────────────────────────────────────────

    private int countNearbyCarnivores(List<Carnivore> carnList) {
        int count = 0;
        double maxDist   = SIGHT_RANGE * (double) FPSJFrame.TILE_SIZE;
        double maxDistSq = maxDist * maxDist;
        for (Carnivore c : carnList) {
            if (c == this || c.isDying()) continue;
            double dx = c.px - px;
            double dy = c.py - py;
            if (dx * dx + dy * dy <= maxDistSq) count++;
        }
        return count;
    }

    // ── Reproduction ──────────────────────────────────────────────────────────

    private void reproduce(List<Carnivore> carnList) {
        energy = MAX_ENERGY / 2;
        reproductionCooldown = REPRODUCTION_COOLDOWN;

        float offPx = px + (rng.nextFloat() * 2f - 1f) * FPSJFrame.TILE_SIZE * 2;
        float offPy = py + (rng.nextFloat() * 2f - 1f) * FPSJFrame.TILE_SIZE * 2;
        offPx = Math.max(0, Math.min((FPSJFrame.GRID_COLS - 1) * FPSJFrame.TILE_SIZE, offPx));
        offPy = Math.max(0, Math.min((FPSJFrame.GRID_ROWS - 1) * FPSJFrame.TILE_SIZE, offPy));

        Carnivore offspring = new Carnivore(offPx, offPy);
        offspring.energy = MAX_ENERGY / 2;
        carnList.add(offspring);
    }

    // ── Damage (reserved for a future apex predator layer) ───────────────────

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

    // ── Rendering ─────────────────────────────────────────────────────────────

    public void draw(Graphics2D g, int hoverRow, int hoverCol) {
        renderer.draw(g, this, hoverRow, hoverCol);
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public float getPx()         { return px; }
    public float getPy()         { return py; }
    public int getCurrentRow()   { return currentRow; }
    public int getCurrentCol()   { return currentCol; }

    public float getFadeAlpha() {
        return fadeTicksRemaining / (float) FADE_DURATION;
    }

    public float getEnergyRatio() {
        return Math.min(1f, Math.max(0f, energy / (float) MAX_ENERGY));
    }

    public float getShieldRatio() {
        return Math.min(1f, Math.max(0f, shield / (float) DEFENSE_POWER));
    }

    public boolean isDead()   { return dead && fadeTicksRemaining <= 0; }
    public boolean isDying()  { return dead; }
}
