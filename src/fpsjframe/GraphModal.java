package fpsjframe;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class GraphModal {

    private boolean visible = false;
    private int closeBtnX, closeBtnY, closeBtnSize = 28;

    private final OrganismGraph grassGraph = new OrganismGraph("Grass", new Color(80, 240, 80), true);
    private final OrganismGraph herbGraph = new OrganismGraph("Herbivore", new Color(220, 200, 80), false);
    private final OrganismGraph carnGraph = new OrganismGraph("Carnivore", new Color(220, 80, 80), false);

    private static final int SAMPLE_TICKS = 60; // 1 sample per second
    private static final int PAGE_SAMPLES = 120; // 2 minutes per page

    private int ticksSinceLastSample = 0;
    private int totalSamples = 0;

    // ---------------------------------------------------------------
    // Inner class: one graph panel for one organism type
    // ---------------------------------------------------------------
    public static class OrganismGraph {
        final String name;
        final Color color;
        boolean active;

        private final List<Integer> allSamples = new ArrayList<>();
        private int currentPage = 0; // 0 = latest page

        // Cached button bounds for click detection
        int prevBtnX, prevBtnY, nextBtnX, nextBtnY, btnW = 28, btnH = 20;

        OrganismGraph(String name, Color color, boolean active) {
            this.name = name;
            this.color = color;
            this.active = active;
        }

        void addSample(int val) {
            allSamples.add(val);
            // Auto-advance to latest page unless user has manually navigated back
            if (!userNavigated)
                currentPage = totalPages() - 1;
        }

        boolean userNavigated = false;

        int totalPages() {
            return Math.max(1, (int) Math.ceil(allSamples.size() / (double) PAGE_SAMPLES));
        }

        // page 0 = oldest, last page = most recent
        List<Integer> pageSlice() {
            int start = currentPage * PAGE_SAMPLES;
            int end = Math.min(start + PAGE_SAMPLES, allSamples.size());
            if (start >= allSamples.size())
                return new ArrayList<>();
            return new ArrayList<>(allSamples.subList(start, end));
        }

        int pageStartSecond() {
            return currentPage * PAGE_SAMPLES;
        }

        boolean onPrevClick(int mx, int my) {
            return mx >= prevBtnX && mx <= prevBtnX + btnW &&
                    my >= prevBtnY && my <= prevBtnY + btnH;
        }

        boolean onNextClick(int mx, int my) {
            return mx >= nextBtnX && mx <= nextBtnX + btnW &&
                    my >= nextBtnY && my <= nextBtnY + btnH;
        }

        void draw(Graphics2D g, int x, int y, int w, int h) {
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

            List<Integer> slice = pageSlice();
            if (slice.size() < 2) {
                g.setFont(new Font("Monospaced", Font.ITALIC, 12));
                g.setColor(new Color(100, 100, 100));
                g.drawString("Collecting data...", x + 14, y + h / 2);
                return;
            }

            int padL = 58, padR = 16, padT = 36, padB = 44;
            int gx = x + padL;
            int gy = y + padT;
            int gw = w - padL - padR;
            int gh = h - padT - padB;

            // Y axis max defaults to total tile count (max possible population)
            int maxVal = (int) (FPSJFrame.GRID_COLS * FPSJFrame.GRID_ROWS * 1.3);
            for (int v : slice)
                if (v > maxVal)
                    maxVal = v;

            // Page time bounds
            int startSec = pageStartSecond();

            // Y grid — thick every 500, fine every 50
            g.setFont(new Font("Monospaced", Font.PLAIN, 11));
            for (int val = 0; val <= maxVal; val += 50) {
                int lineY = gy + gh - val * gh / maxVal;
                if (lineY < gy || lineY > gy + gh)
                    continue;
                boolean major = (val % 250 == 0);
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

            // X grid — thick every 30s, fine every 5s
            for (int sec = 0; sec <= PAGE_SAMPLES; sec += 5) {
                int lineX = gx + sec * gw / PAGE_SAMPLES;
                if (lineX < gx || lineX > gx + gw)
                    continue;
                boolean major = (sec % 15 == 0);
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

            // Pagination
            int pages = totalPages();
            int paginY = y + h - btnH - 6;
            int midX = x + w / 2;

            // Page label
            g.setFont(new Font("Monospaced", Font.PLAIN, 11));
            g.setColor(new Color(160, 160, 160));
            String pageLabel = "Page " + (currentPage + 1) + " / " + pages + "  (2 min)";
            FontMetrics fm = g.getFontMetrics();
            g.drawString(pageLabel, midX - fm.stringWidth(pageLabel) / 2, paginY + 14);

            // < = older (lower page index)
            prevBtnX = midX - 90;
            prevBtnY = paginY;
            boolean canPrev = currentPage > 0;
            drawPageBtn(g, prevBtnX, prevBtnY, btnW, btnH, "< older", canPrev);

            // > = newer (higher page index)
            nextBtnX = midX + 30;
            nextBtnY = paginY;
            boolean canNext = currentPage < pages - 1;
            drawPageBtn(g, nextBtnX, nextBtnY, btnW + 14, btnH, "newer >", canNext);
        }

        private void drawPageBtn(Graphics2D g, int bx, int by, int bw, int bh,
                String label, boolean enabled) {
            g.setColor(enabled ? new Color(50, 50, 50) : new Color(25, 25, 25));
            g.fillRoundRect(bx, by, bw, bh, 5, 5);
            g.setColor(enabled ? new Color(140, 140, 140) : new Color(55, 55, 55));
            g.drawRoundRect(bx, by, bw, bh, 5, 5);
            g.setFont(new Font("Monospaced", Font.BOLD, 12));
            g.setColor(enabled ? Color.WHITE : new Color(60, 60, 60));
            g.drawString(label, bx + bw / 2 - 4, by + bh - 5);
        }
    }

    // ---------------------------------------------------------------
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

    public void onClick(int mx, int my) {
        if (!visible)
            return;
        // Close button
        if (mx >= closeBtnX && mx <= closeBtnX + closeBtnSize &&
                my >= closeBtnY && my <= closeBtnY + closeBtnSize) {
            visible = false;
            return;
        }
        for (OrganismGraph g : new OrganismGraph[] { grassGraph, herbGraph, carnGraph }) {
            if (!g.active)
                continue;
            if (g.onPrevClick(mx, my) && g.currentPage > 0) {
                g.currentPage--;
                g.userNavigated = true;
            } else if (g.onNextClick(mx, my) && g.currentPage < g.totalPages() - 1) {
                g.currentPage++;
                g.userNavigated = (g.currentPage < g.totalPages() - 1);
            }
        }
    }

    public void draw(Graphics2D g, int panelWidth, int panelHeight) {
        if (!visible)
            return;

        int margin = 40;
        int x = margin, y = margin;
        int w = panelWidth - margin * 2;
        int h = panelHeight - margin * 2;

        // Modal background — fully opaque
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

        // Grid layout
        OrganismGraph[] graphs = { grassGraph, herbGraph, carnGraph };
        int cols = 2;
        int rows = (int) Math.ceil(graphs.length / (double) cols);
        int padX = 20, padY = 20;
        int startY = y + 52;
        int cellW = (w - padX * (cols + 1)) / cols;
        int cellH = (h - 52 - padY * (rows + 1)) / rows;

        for (int i = 0; i < graphs.length; i++) {
            int col = i % cols;
            int row = i / cols;
            int cellX = x + padX + col * (cellW + padX);
            int cellY = startY + padY + row * (cellH + padY);
            graphs[i].draw(g, cellX, cellY, cellW, cellH);
        }
    }
}