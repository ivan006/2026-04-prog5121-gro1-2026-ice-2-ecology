package fpsjframe;

import java.awt.*;

public class PreyRenderer {

    private static final Color BODY_COLOR = new Color(190, 130, 55);
    private static final Color EAR_COLOR = new Color(230, 175, 100);
    private static final Color BELLY_COLOR = new Color(240, 210, 160);
    private static final Color EYE_COLOR = new Color(20, 10, 5);

    public void draw(Graphics2D g, Prey prey, int hoverRow, int hoverCol) {
        int tileHalf = FPSJFrame.TILE_SIZE / 2;
        int drawX = (int) prey.getPx() + tileHalf;
        int drawY = (int) prey.getPy();
        int cx = drawX + tileHalf / 2;
        int cy = drawY + tileHalf / 2;

        Composite original = g.getComposite();
        if (prey.isDying()) {
            float alpha = prey.getFadeAlpha();
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        }

        drawCreature(g, cx, cy);

        if (prey.getCurrentRow() == hoverRow && prey.getCurrentCol() == hoverCol && !prey.isDying()) {
            drawBars(g, drawX, drawY, prey);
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
        g.fillPolygon(
                new int[] { cx - 4, cx - 2, cx - 1 },
                new int[] { bodyTop, bodyTop - 5, bodyTop }, 3);

        // Right ear
        g.fillPolygon(
                new int[] { cx + 1, cx + 3, cx + 5 },
                new int[] { bodyTop, bodyTop - 5, bodyTop }, 3);

        // Eye
        g.setColor(EYE_COLOR);
        g.fillOval(cx + 2, bodyTop + 1, 2, 2);
    }

    private void drawBars(Graphics2D g, int x, int y, Prey prey) {
        int barWidth = FPSJFrame.TILE_SIZE / 2 - 2;
        int barHeight = 3;
        int barX = x + 1;

        // Shield bar
        int shieldBarY = y - 10;
        g.setColor(Color.DARK_GRAY);
        g.fillRect(barX, shieldBarY, barWidth, barHeight);
        g.setColor(new Color(80, 160, 255));
        g.fillRect(barX, shieldBarY, (int) (prey.getShieldRatio() * barWidth), barHeight);

        // Energy bar
        int energyBarY = shieldBarY + barHeight + 1;
        g.setColor(Color.DARK_GRAY);
        g.fillRect(barX, energyBarY, barWidth, barHeight);
        float er = prey.getEnergyRatio();
        g.setColor(new Color((int) ((1 - er) * 200), (int) (er * 200), 0));
        g.fillRect(barX, energyBarY, (int) (er * barWidth), barHeight);
    }
}