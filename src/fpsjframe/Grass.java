package fpsjframe;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Grass {

    // Stats (set by player before sim starts)
    public static int ATTACK_POWER = 5;
    public static int DEFENSE_POWER = 5;
    public static int MOVEMENT_POWER = 5;
    public static int SIGHT_RANGE = 5;

    // Energy
    private static final int MAX_ENERGY = 20;
    private int energy = MAX_ENERGY / 2; // start at 50%

    // Shield - each energy unit has a shield, this tracks current shield on the
    // "top" unit
    private int shield;

    // Position in pixels (smooth movement)
    private float px;
    private float py;

    // Target tile (grid coords)
    private int targetRow;
    private int targetCol;

    // Claimed tile (grid coords), -1 if not yet claimed
    private int claimedRow = -1;
    private int claimedCol = -1;

    private boolean settled = false;
    private boolean dead = false;
    private int fadeTicksRemaining = 0;
    private static final int FADE_DURATION = 60;

    // Attack accumulator: ticks until next energy gain
    private int attackTicksRemaining;

    // Quadrant offset: top-left quadrant of a tile
    private static final float QUADRANT_OFFSET_X = 0.0f; // left half
    private static final float QUADRANT_OFFSET_Y = 0.0f; // top half

    public Grass(float startPx, float startPy, int targetRow, int targetCol) {
        this.px = startPx;
        this.py = startPy;
        this.targetRow = targetRow;
        this.targetCol = targetCol;
        this.shield = DEFENSE_POWER;
        this.attackTicksRemaining = attackInterval();
    }

    private int attackInterval() {
        return (int) (120.0 / ATTACK_POWER);
    }

    public void tick(Tile[][] grid, List<Grass> grassList) {
        if (dead) {
            if (fadeTicksRemaining > 0)
                fadeTicksRemaining--;
            return;
        }
        if (!settled) {
            moveTowardTarget(grid);
        } else {
            if (claimedRow == -1) {
                triggerDeath();
                return;
            }
            attack(grid, grassList);
        }
    }

    private void triggerDeath() {
        dead = true;
        fadeTicksRemaining = FADE_DURATION;
    }

    private void moveTowardTarget(Tile[][] grid) {
        // Check every tick if there's still somewhere to go within 5 tiles
        if (findNearestUnclaimedTile(grid, SIGHT_RANGE) == null) {
            triggerDeath();
            return;
        }

        // Check every tick if target is still unclaimed
        if (grid[targetRow][targetCol].isClaimedByGrass()) {
            int[] nearest = findNearestUnclaimedTile(grid, Double.MAX_VALUE);
            if (nearest == null) {
                energy = 0;
                triggerDeath();
                return;
            }
            targetRow = nearest[0];
            targetCol = nearest[1];
        }

        float targetPx = targetCol * FPSJFrame.TILE_SIZE;
        float targetPy = targetRow * FPSJFrame.TILE_SIZE;
        float speed = MOVEMENT_POWER * 0.5f;
        float dx = targetPx - px;
        float dy = targetPy - py;
        float dist = (float) Math.sqrt(dx * dx + dy * dy);

        if (dist <= speed) {
            px = targetPx;
            py = targetPy;
            settled = true;
            claimedRow = targetRow;
            claimedCol = targetCol;
            grid[claimedRow][claimedCol].claimByGrass();
            FPSJFrame.onTileClaimed();
        } else {
            px += (dx / dist) * speed;
            py += (dy / dist) * speed;
        }
    }

    private void attack(Tile[][] grid, List<Grass> grassList) {
        attackTicksRemaining--;
        if (attackTicksRemaining <= 0) {
            attackTicksRemaining = attackInterval();
            energy++;
            if (energy >= MAX_ENERGY) {
                reproduce(grid, grassList);
            }
        }
    }

    private void reproduce(Tile[][] grid, List<Grass> grassList) {
        int[] nearest = findNearestUnclaimedTile(grid, SIGHT_RANGE);
        if (nearest == null)
            return;

        energy = MAX_ENERGY / 2;

        float offPx = px + FPSJFrame.TILE_SIZE;
        float offPy = py;

        // Only spawn offspring if there's a free tile within 5 of their spawn point
        Grass offspring = new Grass(offPx, offPy, nearest[0], nearest[1]);
        offspring.energy = MAX_ENERGY / 2;

        // Check from offspring's perspective
        if (offspring.findNearestUnclaimedTile(grid, SIGHT_RANGE) == null) {
            offspring.triggerDeath();
        }

        grassList.add(offspring);
    }

    private int[] findNearestUnclaimedTile(Tile[][] grid, double maxDist) {
        int bestRow = -1, bestCol = -1;
        double bestDistSq = Double.MAX_VALUE;
        double maxDistSq = maxDist * maxDist;

        // Always tile-based: use claimed tile if settled, target tile if in transit
        int myRow = settled ? claimedRow : targetRow;
        int myCol = settled ? claimedCol : targetCol;

        for (int row = 0; row < FPSJFrame.GRID_ROWS; row++) {
            for (int col = 0; col < FPSJFrame.GRID_COLS; col++) {
                if (!grid[row][col].isClaimedByGrass()) {
                    double dRow = row - myRow;
                    double dCol = col - myCol;
                    double distSq = dRow * dRow + dCol * dCol;
                    if (distSq <= maxDistSq && distSq < bestDistSq) {
                        bestDistSq = distSq;
                        bestRow = row;
                        bestCol = col;
                    }
                }
            }
        }

        return (bestRow == -1) ? null : new int[] { bestRow, bestCol };
    }

    public void draw(Graphics2D g, int hoverRow, int hoverCol) {
        int drawX = (int) px;
        int drawY = (int) py;
        int half = FPSJFrame.TILE_SIZE / 2;

        Composite original = g.getComposite();
        if (dead && fadeTicksRemaining > 0) {
            float alpha = fadeTicksRemaining / (float) FADE_DURATION;
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        }

        drawTuft(g, drawX + half / 2, drawY + half);

        boolean hovered = settled && claimedRow == hoverRow && claimedCol == hoverCol;
        if (hovered && !dead)
            drawBars(g, drawX, drawY);

        g.setComposite(original);
    }

    private void drawTuft(Graphics2D g, int cx, int baseY) {
        g.setColor(new Color(60, 180, 60));
        g.setStroke(new BasicStroke(2));

        // Three blades: left, center, right
        int bladeLen = FPSJFrame.TILE_SIZE / 3;
        g.drawLine(cx, baseY, cx - 4, baseY - bladeLen);
        g.drawLine(cx, baseY, cx, baseY - bladeLen - 2);
        g.drawLine(cx, baseY, cx + 4, baseY - bladeLen);

        g.setStroke(new BasicStroke(1));
    }

    private void drawBars(Graphics2D g, int x, int y) {
        int barWidth = FPSJFrame.TILE_SIZE / 2 - 2;
        int barHeight = 3;
        int barX = x + 1;

        // Shield bar (top)
        int shieldBarY = y - 10;
        g.setColor(Color.DARK_GRAY);
        g.fillRect(barX, shieldBarY, barWidth, barHeight);
        g.setColor(new Color(80, 160, 255));
        int shieldFill = (int) ((shield / (float) DEFENSE_POWER) * barWidth);
        g.fillRect(barX, shieldBarY, shieldFill, barHeight);

        // Energy bar (below shield bar)
        int energyBarY = shieldBarY + barHeight + 1;
        g.setColor(Color.DARK_GRAY);
        g.fillRect(barX, energyBarY, barWidth, barHeight);
        float energyRatio = Math.min(1f, Math.max(0f, energy / (float) MAX_ENERGY));
        Color energyColor = new Color(
                (int) ((1 - energyRatio) * 200),
                (int) (energyRatio * 200),
                0);
        g.setColor(energyColor);
        g.fillRect(barX, energyBarY, (int) (energyRatio * barWidth), barHeight);
    }

    // Getters
    public boolean isDead() {
        return dead && fadeTicksRemaining <= 0;
    }

    public boolean isDying() {
        return dead;
    }

    public boolean isSettled() {
        return settled;
    }

    public int getClaimedRow() {
        return claimedRow;
    }

    public int getClaimedCol() {
        return claimedCol;
    }
}