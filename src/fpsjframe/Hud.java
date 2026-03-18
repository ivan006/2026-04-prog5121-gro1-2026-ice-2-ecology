package fpsjframe;

import java.awt.*;

public class Hud {

    private final long startTimeMs;
    private final GraphModal graphModal = new GraphModal();

    private int btnX, btnY, btnW, btnH;

    public Hud() {
        this.startTimeMs = System.currentTimeMillis();
    }

    public void tick(int grassPop) {
        graphModal.tick(grassPop);
    }

    public void toggleGraph() {
        graphModal.toggle();
    }

    public boolean onClick(int mouseX, int mouseY) {
        if (graphModal.isVisible()) {
            graphModal.onClick(mouseX, mouseY);
            return true;
        }
        if (mouseX >= btnX && mouseX <= btnX + btnW &&
                mouseY >= btnY && mouseY <= btnY + btnH) {
            toggleGraph();
            return true;
        }
        return false;
    }

    public void draw(Graphics2D g, int population, int panelWidth, int panelHeight) {

        long elapsed = System.currentTimeMillis() - startTimeMs;
        long seconds = (elapsed / 1000) % 60;
        long minutes = (elapsed / 60000) % 60;
        long hours = elapsed / 3600000;

        String time = String.format("%02d:%02d:%02d", hours, minutes, seconds);
        String pop = "Grass: " + population;

        int padX = 16, padY = 14;
        int boxW = 240, boxH = 90;
        int x = panelWidth - boxW - 14;
        int y = 14;

        // Background
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRoundRect(x, y, boxW, boxH, 12, 12);
        g.setColor(new Color(60, 220, 60, 90));
        g.drawRoundRect(x, y, boxW, boxH, 12, 12);

        // Population text
        g.setFont(new Font("Monospaced", Font.BOLD, 18));
        g.setColor(new Color(80, 240, 80));
        g.drawString(pop, x + padX, y + padY + 18);

        // Time text
        g.setFont(new Font("Monospaced", Font.PLAIN, 17));
        g.setColor(new Color(200, 200, 200));
        g.drawString("Time  " + time, x + padX, y + padY + 44);

        // Graphs button
        btnW = 80;
        btnH = 22;
        btnX = x + padX;
        btnY = y + boxH - btnH - 8;
        boolean graphOn = graphModal.isVisible();
        g.setColor(graphOn ? new Color(40, 120, 40) : new Color(30, 30, 30));
        g.fillRoundRect(btnX, btnY, btnW, btnH, 6, 6);
        g.setColor(graphOn ? new Color(80, 220, 80) : new Color(120, 120, 120));
        g.drawRoundRect(btnX, btnY, btnW, btnH, 6, 6);
        g.setFont(new Font("Monospaced", Font.BOLD, 12));
        g.setColor(graphOn ? new Color(80, 240, 80) : new Color(160, 160, 160));
        g.drawString("Graphs", btnX + 10, btnY + 15);

        // Modal overlay (drawn last so it's on top)
        graphModal.draw(g, panelWidth, panelHeight);
    }
}