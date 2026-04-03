package fpsjframe;

import java.awt.*;

/**
 * CarnivoreRenderer — pure drawing, no behaviour logic.
 *
 * Draws a small fox-like silhouette (pointed ears, narrow snout) in the
 * bottom-right quadrant of its current tile, distinct from the rabbit shape
 * used by PreyRenderer. Follows the same pattern as GrassRenderer and
 * PreyRenderer.
 */
public class CarnivoreRenderer {

    private static final Color BODY_COLOR  = new Color(200, 80,  60);   // reddish-orange
    private static final Color BELLY_COLOR = new Color(230, 170, 140);  // pale underbelly
    private static final Color EAR_COLOR   = new Color(220, 60,  50);   // darker ear tips
    private static final Color EYE_COLOR   = new Color(255, 220,  40);  // amber eyes

    public void draw(Graphics2D g, Carnivore carn, int hoverRow, int hoverCol) {
        // Render in the bottom-right quadrant of the tile so carnivores don't
        // visually overlap grass (top-left) or prey (top-right).
        int tileHalf = FPSJFrame.TILE_SIZE / 2;
        int drawX = (int) carn.getPx() + tileHalf;  // right half
        int drawY = (int) carn.getPy() + tileHalf;  // bottom half
        int cx    = drawX + tileHalf / 2;
        int cy    = drawY + tileHalf / 2;

        Composite original = g.getComposite();
        if (carn.isDying()) {
            float alpha = carn.getFadeAlpha();
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        }

        drawCreature(g, cx, cy);

        if (carn.getCurrentRow() == hoverRow
                && carn.getCurrentCol() == hoverCol
                && !carn.isDying()) {
            drawBars(g, drawX, drawY, carn);
        }

        g.setComposite(original);
    }

    private void drawCreature(Graphics2D g, int cx, int cy) {
        int bw = 12, bh = 7;
        int bodyTop = cy - bh / 2 + 1;

        // Body
        g.setColor(BODY_COLOR);
        g.fillOval(cx - bw / 2, bodyTop, bw, bh);

        // Belly highlight
        g.setColor(BELLY_COLOR);
        g.fillOval(cx - bw / 2 + 2, bodyTop + bh / 2, bw - 4, bh / 2);

        // Left pointed ear (fox-like triangle)
        g.setColor(EAR_COLOR);
        g.fillPolygon(
                new int[]{ cx - 5, cx - 3, cx - 1 },
                new int[]{ bodyTop, bodyTop - 6, bodyTop }, 3);

        // Right pointed ear
        g.fillPolygon(
                new int[]{ cx,     cx + 2, cx + 4 },
                new int[]{ bodyTop, bodyTop - 6, bodyTop }, 3);

        // Snout — small forward-pointing rectangle
        g.setColor(BELLY_COLOR);
        g.fillRect(cx + bw / 2 - 2, bodyTop + bh / 2 - 1, 4, 3);

        // Amber eye
        g.setColor(EYE_COLOR);
        g.fillOval(cx + 2, bodyTop + 1, 2, 2);
    }

    private void drawBars(Graphics2D g, int x, int y, Carnivore carn) {
        int barWidth  = FPSJFrame.TILE_SIZE / 2 - 2;
        int barHeight = 3;
        int barX      = x + 1;

        // Shield bar (blue)
        int shieldBarY = y - 10;
        g.setColor(Color.DARK_GRAY);
        g.fillRect(barX, shieldBarY, barWidth, barHeight);
        g.setColor(new Color(80, 160, 255));
        g.fillRect(barX, shieldBarY, (int) (carn.getShieldRatio() * barWidth), barHeight);

        // Energy bar (red-green gradient)
        int energyBarY = shieldBarY + barHeight + 1;
        g.setColor(Color.DARK_GRAY);
        g.fillRect(barX, energyBarY, barWidth, barHeight);
        float er = carn.getEnergyRatio();
        g.setColor(new Color((int) ((1 - er) * 200), (int) (er * 200), 0));
        g.fillRect(barX, energyBarY, (int) (er * barWidth), barHeight);
    }
}
