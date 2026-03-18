package fpsjframe;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PopulationGraph {

    private static final int MAX_SAMPLES = 300; // how many data points to keep
    private static final int SAMPLE_TICKS = 60; // record a sample every N ticks

    private final List<Integer> grassSamples = new ArrayList<>();
    private int ticksSinceLastSample = 0;
    private boolean visible = false;

    // Call every tick from Hud
    public void tick(int grassPop) {
        ticksSinceLastSample++;
        if (ticksSinceLastSample >= SAMPLE_TICKS) {
            ticksSinceLastSample = 0;
            grassSamples.add(grassPop);
            if (grassSamples.size() > MAX_SAMPLES) {
                grassSamples.remove(0);
            }
        }
    }

    public void toggle() {
        visible = !visible;
    }

    public boolean isVisible() {
        return visible;
    }

    public void draw(Graphics2D g, int panelWidth, int panelHeight) {
        if (!visible || grassSamples.size() < 2)
            return;

        int w = 400, h = 160;
        int x = panelWidth - w - 14;
        int y = panelHeight - h - 14;

        // Background
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRoundRect(x, y, w, h, 12, 12);
        g.setColor(new Color(60, 60, 60));
        g.drawRoundRect(x, y, w, h, 12, 12);

        int padX = 14, padY = 10;
        int graphX = x + padX;
        int graphY = y + padY + 16;
        int graphW = w - padX * 2;
        int graphH = h - padY * 2 - 24;

        // Label
        g.setFont(new Font("Monospaced", Font.BOLD, 12));
        g.setColor(new Color(80, 240, 80));
        g.drawString("Population Graph", x + padX, y + padY + 12);

        // Find max for scaling
        int maxVal = 1;
        for (int v : grassSamples)
            if (v > maxVal)
                maxVal = v;

        // Grid lines
        g.setColor(new Color(50, 50, 50));
        for (int i = 0; i <= 4; i++) {
            int gy = graphY + graphH - (i * graphH / 4);
            g.drawLine(graphX, gy, graphX + graphW, gy);
        }

        // Grass line
        g.setColor(new Color(80, 240, 80));
        g.setStroke(new BasicStroke(2));
        int n = grassSamples.size();
        for (int i = 1; i < n; i++) {
            int x1 = graphX + (i - 1) * graphW / (MAX_SAMPLES - 1);
            int y1 = graphY + graphH - (grassSamples.get(i - 1) * graphH / maxVal);
            int x2 = graphX + i * graphW / (MAX_SAMPLES - 1);
            int y2 = graphY + graphH - (grassSamples.get(i) * graphH / maxVal);
            g.drawLine(x1, y1, x2, y2);
        }
        g.setStroke(new BasicStroke(1));

        // Max label
        g.setFont(new Font("Monospaced", Font.PLAIN, 11));
        g.setColor(new Color(150, 150, 150));
        g.drawString(String.valueOf(maxVal), graphX + graphW + 4, graphY + 10);
        g.drawString("0", graphX + graphW + 4, graphY + graphH);

        // Toggle hint
        g.setColor(new Color(100, 100, 100));
        g.drawString("[G] toggle", x + padX, y + h - 6);
    }
}