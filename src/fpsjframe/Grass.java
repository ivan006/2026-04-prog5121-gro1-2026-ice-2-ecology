package fpsjframe;

import java.awt.*;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Grass {

    // Stats (set by player before sim starts)
    public static int ATTACK_POWER  = 5;  // photosynthesis rate (1-10)
    public static int DEFENSE_POWER = 5;  // shield strength (1-10)
    public static int MOVEMENT_POWER = 5; // travel speed (1-10)

    // Energy
    private static final int MAX_ENERGY = 20;
    private int energy = MAX_ENERGY / 2; // start at 50%

    // Shield - each energy unit has a shield, this tracks current shield on the "top" unit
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

    // Photosynthesis accumulator: ticks until next energy gain
    private int photoTicksRemaining;

    // Quadrant offset: top-left quadrant of a tile
    private static final float QUADRANT_OFFSET_X = 0.0f; // left half
    private static final float QUADRANT_OFFSET_Y = 0.0f; // top half

    public Grass(float startPx, float startPy, int targetRow, int targetCol) {
        this.px = startPx;
        this.py = startPy;
        this.targetRow = targetRow;
        this.targetCol = targetCol;
        this.shield = DEFENSE_POWER;
        this.photoTicksRemaining = photoInterval();
    }

    // How many ticks between each energy gain (lower ATTACK_POWER = slower)
    private int photoInterval() {
        // ATTACK_POWER 1 = 120 ticks between gains, ATTACK_POWER 10 = 12 ticks
        return (int) (120.0 / ATTACK_POWER);
    }

    public void tick(Tile[][] grid, List<Grass> grassList) {
        if (!settled) {
            moveTowardTarget(grid);
        } else {
            photosynthesize(grid, grassList);
        }
    }

    private void moveTowardTarget(Tile[][] grid) {
        // Pixel position of the top-left quadrant anchor of the target tile
        float targetPx = targetCol * FPSJFrame.TILE_SIZE;
        float targetPy = targetRow * FPSJFrame.TILE_SIZE;

        float speed = MOVEMENT_POWER * 0.5f; // pixels per tick

        float dx = targetPx - px;
        float dy = targetPy - py;
        float dist = (float) Math.sqrt(dx * dx + dy * dy);

        if (dist <= speed) {
            // Arrived
            px = targetPx;
            py = targetPy;
            settled = true;
            claimedRow = targetRow;
            claimedCol = targetCol;
            grid[claimedRow][claimedCol].claimByGrass();
        } else {
            px += (dx / dist) * speed;
            py += (dy / dist) * speed;
        }
    }

    private void photosynthesize(Tile[][] grid, List<Grass> grassList) {
        photoTicksRemaining--;
        if (photoTicksRemaining <= 0) {
            photoTicksRemaining = photoInterval();
            energy++;
            if (energy >= MAX_ENERGY) {
                reproduce(grid, grassList);
            }
        }
    }

    private void reproduce(Tile[][] grid, List<Grass> grassList) {
        energy = MAX_ENERGY / 2; // parent resets to 50%

        // Find nearest unclaimed tile
        int[] nearest = findNearestUnclaimedTile(grid);
        if (nearest == null) return; // grid is full

        // Offspring spawns just beside the parent's pixel position
        float offPx = px + FPSJFrame.TILE_SIZE;
        float offPy = py;

        Grass offspring = new Grass(offPx, offPy, nearest[0], nearest[1]);
        offspring.energy = MAX_ENERGY / 2;
        grassList.add(offspring);
    }

    private int[] findNearestUnclaimedTile(Tile[][] grid) {
        int bestRow = -1, bestCol = -1;
        double bestDist = Double.MAX_VALUE;

        for (int row = 0; row < FPSJFrame.GRID_ROWS; row++) {
            for (int col = 0; col < FPSJFrame.GRID_COLS; col++) {
                if (!grid[row][col].isClaimedByGrass()) {
                    double dist = Math.sqrt(
                        Math.pow(row - (py / FPSJFrame.TILE_SIZE), 2) +
                        Math.pow(col - (px / FPSJFrame.TILE_SIZE), 2)
                    );
                    if (dist < bestDist) {
                        bestDist = dist;
                        bestRow = row;
                        bestCol = col;
                    }
                }
            }
        }

        return (bestRow == -1) ? null : new int[]{bestRow, bestCol};
    }

    public void draw(Graphics2D g) {
        int drawX = (int) px;
        int drawY = (int) py;

        int half = FPSJFrame.TILE_SIZE / 2;

        // Draw grass tuft in top-left quadrant
        drawTuft(g, drawX + half / 2, drawY + half);

        // Draw bars above the tuft
        drawBars(g, drawX, drawY);
    }

    private void drawTuft(Graphics2D g, int cx, int baseY) {
        g.setColor(new Color(60, 180, 60));
        g.setStroke(new BasicStroke(2));

        // Three blades: left, center, right
        int bladeLen = FPSJFrame.TILE_SIZE / 3;
        g.drawLine(cx, baseY, cx - 4, baseY - bladeLen);
        g.drawLine(cx, baseY, cx,     baseY - bladeLen - 2);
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
        float energyRatio = energy / (float) MAX_ENERGY;
        Color energyColor = new Color(
            (int) ((1 - energyRatio) * 200),
            (int) (energyRatio * 200),
            0
        );
        g.setColor(energyColor);
        g.fillRect(barX, energyBarY, (int) (energyRatio * barWidth), barHeight);
    }

    // Getters
    public boolean isSettled() { return settled; }
    public int getClaimedRow() { return claimedRow; }
    public int getClaimedCol() { return claimedCol; }
}