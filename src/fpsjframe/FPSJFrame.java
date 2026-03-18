package fpsjframe;

import javax.swing.*;

public class FPSJFrame {

    // Grid config — used across all classes
    public static final int GRID_COLS = 50;
    public static final int GRID_ROWS = 30;
    public static final int TILE_SIZE = 32;
    public static final int WIDTH = GRID_COLS * TILE_SIZE;
    public static final int HEIGHT = GRID_ROWS * TILE_SIZE;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Ecological Simulation");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.setSize(WIDTH, HEIGHT);
            frame.setLocationRelativeTo(null);

            WorldSelectScreen selectScreen = new WorldSelectScreen(frame, () -> {
                WelcomePanel welcome = new WelcomePanel(world -> {
                    showSim(frame, world);
                });
                frame.getContentPane().removeAll();
                frame.getContentPane().add(welcome);
                frame.revalidate();
                frame.repaint();
            });

            frame.add(selectScreen);
            frame.setVisible(true);
        });
    }

    static void showSim(JFrame frame, World world) {
        frame.getContentPane().removeAll();
        SimPanel sim = new SimPanel(world, () -> {
            frame.getContentPane().removeAll();
            WorldSelectScreen sel = new WorldSelectScreen(frame, () -> {
                WelcomePanel welcome = new WelcomePanel(w -> showSim(frame, w));
                frame.getContentPane().removeAll();
                frame.getContentPane().add(welcome);
                frame.revalidate();
                frame.repaint();
            });
            frame.getContentPane().add(sel);
            frame.revalidate();
            frame.repaint();
        });
        frame.getContentPane().add(sim);
        frame.revalidate();
        frame.repaint();
        sim.requestFocusInWindow();
    }
}