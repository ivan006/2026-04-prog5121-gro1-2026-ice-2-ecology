package fpsjframe;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class SimPanel extends JPanel {

    private final World world;
    private final Runnable onExit;

    private int hoverRow = -1;
    private int hoverCol = -1;

    // Repaint timer so world keeps rendering even though it ticks itself
    private Timer repaintTimer;

    // Exit / pause button bounds
    private static final int EXIT_BTN_W = 70, EXIT_BTN_H = 26;
    private int exitBtnX, exitBtnY, pauseBtnX, pauseBtnY, pauseBtnW, pauseBtnH;

    public SimPanel(World world, Runnable onExit) {
        this.world = world;
        this.onExit = onExit;

        setPreferredSize(new Dimension(FPSJFrame.WIDTH, FPSJFrame.HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                hoverRow = e.getY() / FPSJFrame.TILE_SIZE;
                hoverCol = e.getX() / FPSJFrame.TILE_SIZE;
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int mx = e.getX(), my = e.getY();
                // Exit button
                if (mx >= exitBtnX && mx <= exitBtnX + EXIT_BTN_W &&
                        my >= exitBtnY && my <= exitBtnY + EXIT_BTN_H) {
                    stopRepaint();
                    onExit.run();
                    return;
                }
                // Pause / Resume button
                if (mx >= pauseBtnX && mx <= pauseBtnX + pauseBtnW &&
                        my >= pauseBtnY && my <= pauseBtnY + pauseBtnH) {
                    if (world.getStatus() == World.Status.RUNNING)
                        world.pause();
                    else
                        world.resume();
                    return;
                }
                world.hud.onClick(mx, my);
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_G)
                    world.hud.toggleGraph();
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    stopRepaint();
                    onExit.run();
                }
            }
        });

        // Repaint at 60fps — world ticks itself
        repaintTimer = new Timer(16, e -> repaint());
        repaintTimer.start();
    }

    private void stopRepaint() {
        if (repaintTimer != null)
            repaintTimer.stop();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        drawGrid(g2);

        for (Grass grass : world.grassList) {
            grass.draw(g2, hoverRow, hoverCol);
        }

        int pop = world.getGrassPopulation();
        world.hud.draw(g2, pop, FPSJFrame.WIDTH, FPSJFrame.HEIGHT);

        drawTopBar(g2);
    }

    private void drawGrid(Graphics2D g) {
        for (int row = 0; row < FPSJFrame.GRID_ROWS; row++) {
            for (int col = 0; col < FPSJFrame.GRID_COLS; col++) {
                int x = col * FPSJFrame.TILE_SIZE;
                int y = row * FPSJFrame.TILE_SIZE;
                g.setColor(new Color(20, 20, 20));
                g.fillRect(x, y, FPSJFrame.TILE_SIZE, FPSJFrame.TILE_SIZE);
                g.setColor(new Color(35, 35, 35));
                g.drawRect(x, y, FPSJFrame.TILE_SIZE, FPSJFrame.TILE_SIZE);
            }
        }
    }

    private void drawTopBar(Graphics2D g) {
        boolean paused = world.getStatus() == World.Status.PAUSED;

        // World name + status — top left
        g.setFont(new Font("Monospaced", Font.BOLD, 13));
        g.setColor(new Color(160, 160, 160));
        String label = world.getName() + "  " + (paused ? "⏸ PAUSED" : "● RUNNING");
        g.drawString(label, 14, 20);

        // Pause / Resume button — top right
        pauseBtnW = 90;
        pauseBtnH = 26;
        pauseBtnX = FPSJFrame.WIDTH - pauseBtnW - 14;
        pauseBtnY = 8;
        g.setColor(paused ? new Color(40, 80, 20) : new Color(60, 50, 10));
        g.fillRoundRect(pauseBtnX, pauseBtnY, pauseBtnW, pauseBtnH, 6, 6);
        g.setColor(paused ? new Color(80, 200, 80) : new Color(220, 180, 60));
        g.drawRoundRect(pauseBtnX, pauseBtnY, pauseBtnW, pauseBtnH, 6, 6);
        g.setFont(new Font("Monospaced", Font.BOLD, 12));
        g.setColor(Color.WHITE);
        g.drawString(paused ? "▶ Resume" : "⏸ Pause", pauseBtnX + 8, pauseBtnY + 17);

        // Exit button — to the left of pause button
        exitBtnX = pauseBtnX - EXIT_BTN_W - 8;
        exitBtnY = 8;
        g.setColor(new Color(80, 20, 20));
        g.fillRoundRect(exitBtnX, exitBtnY, EXIT_BTN_W, EXIT_BTN_H, 6, 6);
        g.setColor(new Color(200, 80, 80));
        g.drawRoundRect(exitBtnX, exitBtnY, EXIT_BTN_W, EXIT_BTN_H, 6, 6);
        g.setFont(new Font("Monospaced", Font.BOLD, 12));
        g.setColor(Color.WHITE);
        g.drawString("← Exit", exitBtnX + 8, exitBtnY + 17);
    }
}