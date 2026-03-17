package fpsjframe;

import java.awt.*;

public class Hud {

    private final long startTimeMs;

    public Hud() {
        this.startTimeMs = System.currentTimeMillis();
    }

    public void draw(Graphics2D g, int population, int panelWidth) {

        long elapsed = System.currentTimeMillis() - startTimeMs;
        long seconds = (elapsed / 1000) % 60;
        long minutes = (elapsed / 60000) % 60;
        long hours   = elapsed / 3600000;

        String time = String.format("%02d:%02d:%02d", hours, minutes, seconds);
        String pop  = "Grass: " + population;

        int padX = 16, padY = 14;
        int boxW = 240, boxH = 80;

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
    }
}