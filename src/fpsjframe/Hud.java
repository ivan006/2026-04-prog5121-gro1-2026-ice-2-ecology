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
        String pop  = "Grass:  " + population;

        int padX = 12, padY = 10;
        int boxW = 180, boxH = 52;
        int x = panelWidth - boxW - 10;
        int y = 10;

        // Background
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRoundRect(x, y, boxW, boxH, 10, 10);
        g.setColor(new Color(60, 200, 60, 80));
        g.drawRoundRect(x, y, boxW, boxH, 10, 10);

        // Text
        g.setFont(new Font("Monospaced", Font.BOLD, 13));
        g.setColor(new Color(60, 200, 60));
        g.drawString(pop, x + padX, y + padY + 14);
        g.setColor(new Color(160, 160, 160));
        g.drawString("Time  " + time, x + padX, y + padY + 32);
    }
}