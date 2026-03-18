package fpsjframe;

import java.awt.*;

public class Hud {

    private final long startTimeMs;
    private final GraphModal graphModal = new GraphModal();

    public Hud() {
        this.startTimeMs = System.currentTimeMillis();
    }

    public void tick(int grassPop) {
        graphModal.tick(grassPop);
    }

    public GraphModal graphModal() {
        return graphModal;
    }

    public void toggleGraph() {
        graphModal.toggle();
    }

    public boolean isGraphVisible() {
        return graphModal.isVisible();
    }

    public String getElapsedTime() {
        long elapsed = System.currentTimeMillis() - startTimeMs;
        long seconds = (elapsed / 1000) % 60;
        long minutes = (elapsed / 60000) % 60;
        long hours = elapsed / 3600000;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    public boolean onClick(int mouseX, int mouseY) {
        if (graphModal.isVisible()) {
            graphModal.onClick(mouseX, mouseY);
            return true;
        }
        return false;
    }

    // Only draws the graph modal overlay — everything else is in SimPanel's top bar
    public void draw(Graphics2D g, int panelWidth, int panelHeight) {
        graphModal.draw(g, panelWidth, panelHeight);
    }
}