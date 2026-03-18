package fpsjframe;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class GraphModal {

    private boolean visible = false;
    private int closeBtnX, closeBtnY, closeBtnSize = 28;

    // Shared timeline pagination
    private int currentPage = 0;
    private boolean userNavigated = false;

    // Pagination button bounds
    private int prevBtnX, prevBtnY, nextBtnX, nextBtnY;
    private static final int BTN_W = 70, BTN_H = 22;

    private final OrganismGraph grassGraph = new OrganismGraph("Grass", new Color(80, 240, 80), true);
    private final OrganismGraph herbGraph = new OrganismGraph("Herbivore", new Color(220, 200, 80), false);
    private final OrganismGraph carnGraph = new OrganismGraph("Carnivore", new Color(220, 80, 80), false);

    private static final int SAMPLE_TICKS = 60; // 1 sample per second
    private static final int PAGE_SAMPLES = 120; // 2 minutes per page

    private int ticksSinceLastSample = 0;
    private int totalSamples = 0;

    // ---------------------------------------------------------------
    // Inner class: one graph panel — no pagination knowledge
    // ---------------------------------------------------------------
    public static class OrganismGraph {
        final String name;
        final Color color;
        boolean active;
        private final List<Integer> allSamples = new ArrayList<>();

        OrganismGraph(String name, Color color, boolean active) {
            this.name = name;
            this.color = color;
            this.active = active;
        }

        void addSample(int val) {
            allSamples.add(val);
        }

        int totalPages() {
            return Math.max(1, (int) Math.ceil(allSamples.size() / (double) PAGE_SAMPLES));
        }

        List<Integer> pageSlice(int page) {
            int start = page * PAGE_SAMPLES;
            int end = Math.min(start + PAGE_SAMPLES, allSamples.size());
            if (start >= allSamples.size())
                return new ArrayList<>();
            return new ArrayList<>(allSamples.subList(start, end));
        }

        void draw(Graphics2D g, int x, int y, int w, int h, int page, int startSec) {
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

            List<Integer> slice = pageSlice(page);
            if (slice.size() < 2) {
                g.setFont(new Font("Monospaced", Font.ITALIC, 12));
                g.setColor(new Color(100, 100, 100));
                g.drawString("Collecting data...", x + 14, y + h / 2);
                return;
            }

            int padL = 58, padR = 16, padT = 36, padB = 28;
            int gx = x + padL;
            int gy = y + padT;
            int gw = w - padL - padR;
            int gh = h - padT - padB;

            int maxVal = (int) (FPSJFrame.GRID_COLS * FPSJFrame.GRID_ROWS * 1.3);
            for (int v : slice)
                if (v > maxVal)
                    maxVal = v;

            // Y grid — thick every 500, fine every 100
            g.setFont(new Font("Monospaced", Font.PLAIN, 11));
            for (int val = 0; val <= maxVal; val += 100) {
                int lineY = gy + gh - val * gh / maxVal;
                if (lineY < gy || lineY > gy + gh)
                    continue;
                boolean major = (val % 500 == 0);
                g.setColor(major ? new Color(70, 70, 70) : new Color(30, 30, 30));
                g.setStroke(major ? new BasicStroke(1f) : new BasicStroke(0.5f));
                g.drawLine(gx, lineY, gx + gw, lineY);
                if (major) {
                    g.setStroke(new BasicStroke(1));
                    g.setColor(new Color(140, 140, 140));
                    g.drawString(String.valueOf(val), gx - 54, lineY + 4);
                }
            }
            g.setStroke(new BasicStroke(1));

            // X grid — thick every 10s, fine every 2s
            for (int sec = 0; sec <= PAGE_SAMPLES; sec += 2) {
                int lineX = gx + sec * gw / PAGE_SAMPLES;
                if (lineX < gx || lineX > gx + gw)
                    continue;
                boolean major = (sec % 10 == 0);
                g.setColor(major ? new Color(70, 70, 70) : new Color(30, 30, 30));
                g.setStroke(major ? new BasicStroke(1f) : new BasicStroke(0.5f));
                g.drawLine(lineX, gy, lineX, gy + gh);
                if (major) {
                    int absSec = startSec + sec;
                    String tl = String.format("%d:%02d", absSec / 60, absSec % 60);
                    g.setStroke(new BasicStroke(1));
                    g.setColor(new Color(140, 140, 140));
                    g.drawString(tl, lineX - 14, gy + gh + 14);
                }
            }
            g.setStroke(new BasicStroke(1));

            // Axis lines
            g.setColor(new Color(80, 80, 80));
            g.drawLine(gx, gy, gx, gy + gh);
            g.drawLine(gx, gy + gh, gx + gw, gy + gh);

            // Data line
            g.setColor(color);
            g.setStroke(new BasicStroke(2));
            int n = slice.size();
            for (int i = 1; i < n; i++) {
                int x1 = gx + (i - 1) * gw / PAGE_SAMPLES;
                int y1 = gy + gh - slice.get(i - 1) * gh / maxVal;
                int x2 = gx + i * gw / PAGE_SAMPLES;
                int y2 = gy + gh - slice.get(i) * gh / maxVal;
                g.drawLine(x1, y1, x2, y2);
            }
            g.setStroke(new BasicStroke(1));
        }
    }

    // ---------------------------------------------------------------
    public void tick(int grassPop) {
        ticksSinceLastSample++;
        if (ticksSinceLastSample >= SAMPLE_TICKS) {
            ticksSinceLastSample = 0;
            totalSamples++;
            grassGraph.addSample(grassPop);
            if (!herbGraph.active)
                herbGraph.addSample(0);
            if (!carnGraph.active)
                carnGraph.addSample(0);
            // Auto-advance to latest page unless user navigated back
            if (!userNavigated)
                currentPage = totalPages() - 1;
        }
    }

    int totalPages() {
        return Math.max(1, (int) Math.ceil(totalSamples / (double) PAGE_SAMPLES));
    }

    public void toggle() {
        visible = !visible;
    }

    public boolean isVisible() {
        return visible;
    }

    public void onClick(int mx, int my) {
        if (!visible)
            return;

        // Close button
        if (mx >= closeBtnX && mx <= closeBtnX + closeBtnSize &&
                my >= closeBtnY && my <= closeBtnY + closeBtnSize) {
            visible = false;
            return;
        }

        // Shared pagination
        if (mx >= prevBtnX && mx <= prevBtnX + BTN_W &&
                my >= prevBtnY && my <= prevBtnY + BTN_H && currentPage > 0) {
            currentPage--;
            userNavigated = true;
        } else if (mx >= nextBtnX && mx <= nextBtnX + BTN_W &&
                my >= nextBtnY && my <= nextBtnY + BTN_H &&
                currentPage < totalPages() - 1) {
            currentPage++;
            userNavigated = (currentPage < totalPages() - 1);
        }
    }

    public void draw(Graphics2D g, int panelWidth, int panelHeight) {
        if (!visible)
            return;

        int margin = 60;
        int x = margin, y = margin;
        int w = panelWidth - margin * 2;
        int h = panelHeight - margin * 2;

        // Modal background
        g.setColor(new Color(12, 12, 12));
        g.fillRoundRect(x, y, w, h, 16, 16);
        g.setColor(new Color(80, 80, 80));
        g.drawRoundRect(x, y, w, h, 16, 16);

        // Title
        g.setFont(new Font("Monospaced", Font.BOLD, 20));
        g.setColor(Color.WHITE);
        g.drawString("Population Graphs", x + 24, y + 36);

        // Close button
        closeBtnX = x + w - closeBtnSize - 12;
        closeBtnY = y + 10;
        g.setColor(new Color(120, 40, 40));
        g.fillRoundRect(closeBtnX, closeBtnY, closeBtnSize, closeBtnSize, 6, 6);
        g.setColor(new Color(200, 80, 80));
        g.drawRoundRect(closeBtnX, closeBtnY, closeBtnSize, closeBtnSize, 6, 6);
        g.setFont(new Font("Monospaced", Font.BOLD, 16));
        g.setColor(Color.WHITE);
        g.drawString("X", closeBtnX + 8, closeBtnY + 20);

        // Shared pagination bar
        int pages = totalPages();
        int barY = y + 48;
        int midX = x + w / 2;

        prevBtnX = midX - BTN_W - 80;
        prevBtnY = barY;
        drawBtn(g, prevBtnX, prevBtnY, BTN_W, BTN_H, "< older", currentPage > 0);

        String pageLabel = "Page " + (currentPage + 1) + " / " + pages + "  (2 min)";
        g.setFont(new Font("Monospaced", Font.PLAIN, 12));
        g.setColor(new Color(180, 180, 180));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(pageLabel, midX - fm.stringWidth(pageLabel) / 2, barY + 15);

        nextBtnX = midX + 80;
        nextBtnY = barY;
        drawBtn(g, nextBtnX, nextBtnY, BTN_W, BTN_H, "newer >", currentPage < pages - 1);

        // Three stacked graph panels — equal height, shared time axis
        int innerPad = 20;
        int startY = barY + BTN_H + innerPad;
        int endY = y + h - innerPad * 2;
        int startSec = currentPage * PAGE_SAMPLES;
        OrganismGraph[] graphs = { grassGraph, herbGraph, carnGraph };
        int gap = 10;
        int availH = endY - startY - gap * (graphs.length - 1);
        int cellH = availH / graphs.length;
        int cellW = w - innerPad * 2;

        for (int i = 0; i < graphs.length; i++) {
            int cellX = x + innerPad;
            int cellY = startY + i * (cellH + gap);
            graphs[i].draw(g, cellX, cellY, cellW, cellH, currentPage, startSec);
        }
    }

    private void drawSharedGraph(Graphics2D g, int gx, int gy, int gw, int gh, int startSec) {
        int padL = 58, padR = 120, padT = 20, padB = 30;
        int ax = gx + padL, ay = gy + padT;
        int aw = gw - padL - padR, ah = gh - padT - padB;

        // Panel background
        g.setColor(new Color(18, 18, 18));
        g.fillRoundRect(gx, gy, gw, gh, 10, 10);
        g.setColor(new Color(50, 50, 50));
        g.drawRoundRect(gx, gy, gw, gh, 10, 10);

        // Y max
        int maxVal = (int) (FPSJFrame.GRID_COLS * FPSJFrame.GRID_ROWS * 1.3);
        for (OrganismGraph og : new OrganismGraph[] { grassGraph, herbGraph, carnGraph }) {
            if (!og.active)
                continue;
            for (int v : og.pageSlice(currentPage))
                if (v > maxVal)
                    maxVal = v;
        }

        // Y grid — thick every 500, fine every 100
        g.setFont(new Font("Monospaced", Font.PLAIN, 11));
        for (int val = 0; val <= maxVal; val += 100) {
            int lineY = ay + ah - val * ah / maxVal;
            if (lineY < ay || lineY > ay + ah)
                continue;
            boolean major = (val % 500 == 0);
            g.setColor(major ? new Color(70, 70, 70) : new Color(30, 30, 30));
            g.setStroke(major ? new BasicStroke(1f) : new BasicStroke(0.5f));
            g.drawLine(ax, lineY, ax + aw, lineY);
            if (major) {
                g.setStroke(new BasicStroke(1));
                g.setColor(new Color(140, 140, 140));
                g.drawString(String.valueOf(val), ax - 54, lineY + 4);
            }
        }
        g.setStroke(new BasicStroke(1));

        // X grid — thick every 10s, fine every 2s
        for (int sec = 0; sec <= PAGE_SAMPLES; sec += 2) {
            int lineX = ax + sec * aw / PAGE_SAMPLES;
            if (lineX < ax || lineX > ax + aw)
                continue;
            boolean major = (sec % 10 == 0);
            g.setColor(major ? new Color(70, 70, 70) : new Color(30, 30, 30));
            g.setStroke(major ? new BasicStroke(1f) : new BasicStroke(0.5f));
            g.drawLine(lineX, ay, lineX, ay + ah);
            if (major) {
                int absSec = startSec + sec;
                g.setStroke(new BasicStroke(1));
                g.setColor(new Color(140, 140, 140));
                g.drawString(String.format("%d:%02d", absSec / 60, absSec % 60),
                        lineX - 14, ay + ah + 14);
            }
        }
        g.setStroke(new BasicStroke(1));

        // Axis lines
        g.setColor(new Color(80, 80, 80));
        g.drawLine(ax, ay, ax, ay + ah);
        g.drawLine(ax, ay + ah, ax + aw, ay + ah);

        // Draw each active series on top of each other
        OrganismGraph[] all = { grassGraph, herbGraph, carnGraph };
        for (OrganismGraph og : all) {
            if (!og.active)
                continue;
            List<Integer> slice = og.pageSlice(currentPage);
            if (slice.size() < 2)
                continue;
            g.setColor(og.color);
            g.setStroke(new BasicStroke(2));
            int n = slice.size();
            for (int i = 1; i < n; i++) {
                int x1 = ax + (i - 1) * aw / PAGE_SAMPLES;
                int y1 = ay + ah - slice.get(i - 1) * ah / maxVal;
                int x2 = ax + i * aw / PAGE_SAMPLES;
                int y2 = ay + ah - slice.get(i) * ah / maxVal;
                g.drawLine(x1, y1, x2, y2);
            }
            g.setStroke(new BasicStroke(1));
        }

        // Legend — right side
        int lx = ax + aw + 14;
        int ly = ay + 10;
        g.setFont(new Font("Monospaced", Font.PLAIN, 12));
        for (OrganismGraph og : all) {
            Color c = og.active ? og.color : new Color(60, 60, 60);
            g.setColor(c);
            g.fillRect(lx, ly, 12, 12);
            g.setColor(og.active ? Color.WHITE : new Color(70, 70, 70));
            String lbl = og.active ? og.name : og.name + " (soon)";
            g.drawString(lbl, lx + 18, ly + 11);
            ly += 22;
        }
    }

    private void drawBtn(Graphics2D g, int bx, int by, int bw, int bh,
            String label, boolean enabled) {
        g.setColor(enabled ? new Color(50, 50, 50) : new Color(25, 25, 25));
        g.fillRoundRect(bx, by, bw, bh, 5, 5);
        g.setColor(enabled ? new Color(140, 140, 140) : new Color(55, 55, 55));
        g.drawRoundRect(bx, by, bw, bh, 5, 5);
        g.setFont(new Font("Monospaced", Font.BOLD, 11));
        g.setColor(enabled ? Color.WHITE : new Color(60, 60, 60));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(label, bx + (bw - fm.stringWidth(label)) / 2, by + bh - 5);
    }
}