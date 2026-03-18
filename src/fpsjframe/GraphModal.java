package fpsjframe;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class GraphModal {

    private boolean visible = false;

    // One OrganismGraph per organism type — add more when new organisms arrive
    private final OrganismGraph grassGraph = new OrganismGraph("Grass", new Color(80, 240, 80), true);
    private final OrganismGraph herbGraph = new OrganismGraph("Herbivore", new Color(220, 200, 80), false);
    private final OrganismGraph carnGraph = new OrganismGraph("Carnivore", new Color(220, 80, 80), false);

    private static final int MAX_SAMPLES = 300;
    private static final int SAMPLE_TICKS = 60;
    private int ticksSinceLastSample = 0;
    private int totalSamples = 0;

    // --- Inner class: one graph panel for one organism ---
    public static class OrganismGraph {
        final String name;
        final Color color;
        boolean active;
        final List<Integer> samples = new ArrayList<>();

        OrganismGraph(String name, Color color, boolean active) {
            this.name = name;
            this.color = color;
            this.active = active;
        }

        void addSample(int val) {
            samples.add(val);
            if (samples.size() > MAX_SAMPLES)
                samples.remove(0);
        }

        void draw(Graphics2D g, int x, int y, int w, int h, int totalSamples) {
            // Panel background
            g.setColor(new Color(18, 18, 18));
            g.fillRoundRect(x, y, w, h, 10, 10);
            g.setColor(active ? color.darker() : new Color(50, 50, 50));
            g.drawRoundRect(x, y, w, h, 10, 10);

            // Title
            g.setFont(new Font("Monospaced", Font.BOLD, 14));
            g.setColor(active ? color : new Color(70, 70, 70));
            g.drawString(name, x + 14, y + 22);

            if (!active) {
                g.setFont(new Font("Monospaced", Font.ITALIC, 12));
                g.setColor(new Color(70, 70, 70));
                g.drawString("Coming soon", x + w / 2 - 40, y + h / 2);
                return;
            }

            if (samples.size() < 2) {
                g.setFont(new Font("Monospaced", Font.ITALIC, 12));
                g.setColor(new Color(100, 100, 100));
                g.drawString("Collecting data...", x + 14, y + h / 2);
                return;
            }

            int padL = 52, padR = 14, padT = 34, padB = 36;
            int gx = x + padL;
            int gy = y + padT;
            int gw = w - padL - padR;
            int gh = h - padT - padB;

            // Max value
            int maxVal = 1;
            for (int v : samples)
                if (v > maxVal)
                    maxVal = v;

            // Grid + Y labels
            g.setFont(new Font("Monospaced", Font.PLAIN, 11));
            for (int i = 0; i <= 4; i++) {
                int lineY = gy + gh - i * gh / 4;
                g.setColor(new Color(40, 40, 40));
                g.drawLine(gx, lineY, gx + gw, lineY);
                g.setColor(new Color(140, 140, 140));
                String label = String.valueOf(i * maxVal / 4);
                g.drawString(label, gx - 48, lineY + 4);
            }

            // X labels — time in M:SS
            int xDivisions = 5;
            for (int i = 0; i <= xDivisions; i++) {
                int lineX = gx + i * gw / xDivisions;
                g.setColor(new Color(40, 40, 40));
                g.drawLine(lineX, gy, lineX, gy + gh);
                int sec = (int) ((i / (double) xDivisions) * totalSamples);
                String timeLabel = String.format("%d:%02d", sec / 60, sec % 60);
                g.setColor(new Color(140, 140, 140));
                g.drawString(timeLabel, lineX - 14, gy + gh + 16);
            }

            // Axis lines
            g.setColor(new Color(80, 80, 80));
            g.drawLine(gx, gy, gx, gy + gh);
            g.drawLine(gx, gy + gh, gx + gw, gy + gh);

            // Data line
            g.setColor(color);
            g.setStroke(new BasicStroke(2));
            int n = samples.size();
            for (int i = 1; i < n; i++) {
                int x1 = gx + (i - 1) * gw / Math.max(1, MAX_SAMPLES - 1);
                int y1 = gy + gh - samples.get(i - 1) * gh / maxVal;
                int x2 = gx + i * gw / Math.max(1, MAX_SAMPLES - 1);
                int y2 = gy + gh - samples.get(i) * gh / maxVal;
                g.drawLine(x1, y1, x2, y2);
            }
            g.setStroke(new BasicStroke(1));
        }
    }

    public void tick(int grassPop) {
        ticksSinceLastSample++;
        if (ticksSinceLastSample >= SAMPLE_TICKS) {
            ticksSinceLastSample = 0;
            totalSamples++;
            grassGraph.addSample(grassPop);
        }
    }

    public void toggle() {
        visible = !visible;
    }

    public boolean isVisible() {
        return visible;
    }

    public void draw(Graphics2D g, int panelWidth, int panelHeight) {
        if (!visible)
            return;

        int margin = 40;
        int x = margin;
        int y = margin;
        int w = panelWidth - margin * 2;
        int h = panelHeight - margin * 2;

        // Modal background
        g.setColor(new Color(0, 0, 0, 220));
        g.fillRoundRect(x, y, w, h, 16, 16);
        g.setColor(new Color(80, 80, 80));
        g.drawRoundRect(x, y, w, h, 16, 16);

        // Title
        g.setFont(new Font("Monospaced", Font.BOLD, 20));
        g.setColor(Color.WHITE);
        g.drawString("Population Graphs", x + 24, y + 36);

        // Lay out graph panels in a grid
        OrganismGraph[] graphs = { grassGraph, herbGraph, carnGraph };
        int cols = 2;
        int rows = (int) Math.ceil(graphs.length / (double) cols);
        int padX = 20, padY = 20;
        int startY = y + 56;
        int cellW = (w - padX * (cols + 1)) / cols;
        int cellH = (h - 56 - padY * (rows + 1)) / rows;

        for (int i = 0; i < graphs.length; i++) {
            int col = i % cols;
            int row = i / cols;
            int cellX = x + padX + col * (cellW + padX);
            int cellY = startY + padY + row * (cellH + padY);
            graphs[i].draw(g, cellX, cellY, cellW, cellH, totalSamples);
        }
    }
}