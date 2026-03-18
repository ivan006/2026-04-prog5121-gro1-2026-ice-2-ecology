package fpsjframe;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class SimPanel extends JPanel {

    private final World world;
    private final Runnable onExit;

    private int hoverRow = -1;
    private int hoverCol = -1;

    private Timer repaintTimer;

    // The canvas where the simulation is drawn
    private final JPanel canvas;

    // Real Swing buttons overlaid on top
    private final JButton exitBtn;
    private final JButton pauseBtn;
    private final JButton graphsBtn;
    private final JLabel statusLabel;

    public SimPanel(World world, Runnable onExit) {
        this.world = world;
        this.onExit = onExit;

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(FPSJFrame.WIDTH, FPSJFrame.HEIGHT));
        setFocusable(true);

        // Top bar with real Swing components
        JPanel topBar = new JPanel(new BorderLayout(8, 0));
        topBar.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        statusLabel = new JLabel(world.getName());
        statusLabel.setFont(new Font("Monospaced", Font.BOLD, 13));
        topBar.add(statusLabel, BorderLayout.WEST);

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightBtns.setOpaque(false);

        graphsBtn = new JButton("Graphs");
        graphsBtn.putClientProperty("JButton.buttonType", "borderless");
        graphsBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        graphsBtn.addActionListener(e -> {
            world.hud.toggleGraph();
            repaint();
        });

        pauseBtn = new JButton();
        pauseBtn.putClientProperty("JButton.buttonType", "borderless");
        pauseBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        pauseBtn.addActionListener(e -> {
            if (world.getStatus() == World.Status.RUNNING)
                world.pause();
            else
                world.resume();
            updateTopBar();
        });

        exitBtn = new JButton("← Exit");
        exitBtn.putClientProperty("JButton.buttonType", "borderless");
        exitBtn.setForeground(new Color(200, 80, 80));
        exitBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        exitBtn.addActionListener(e -> {
            stopRepaint();
            onExit.run();
        });

        rightBtns.add(graphsBtn);
        rightBtns.add(pauseBtn);
        rightBtns.add(exitBtn);
        topBar.add(rightBtns, BorderLayout.EAST);

        updateTopBar();
        add(topBar, BorderLayout.NORTH);

        // Canvas — pure paintComponent for simulation
        canvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                drawGrid(g2);
                for (Grass grass : world.grassList) {
                    grass.draw(g2, hoverRow, hoverCol);
                }
                world.hud.draw(g2, world.getGrassPopulation(), getWidth(), getHeight());
            }
        };
        canvas.setBackground(Color.BLACK);
        canvas.setFocusable(false);
        canvas.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                hoverRow = e.getY() / FPSJFrame.TILE_SIZE;
                hoverCol = e.getX() / FPSJFrame.TILE_SIZE;
            }
        });
        canvas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                world.hud.onClick(e.getX(), e.getY());
            }
        });
        add(canvas, BorderLayout.CENTER);

        // Keyboard shortcuts
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_G) {
                    world.hud.toggleGraph();
                    repaint();
                }
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    stopRepaint();
                    onExit.run();
                }
            }
        });

        repaintTimer = new Timer(16, e -> {
            repaint();
            updateTopBar();
        });
        repaintTimer.start();
    }

    private void updateTopBar() {
        boolean paused = world.getStatus() == World.Status.PAUSED;
        statusLabel.setText(world.getName() + "   " + (paused ? "⏸ PAUSED" : "● RUNNING"));
        statusLabel.setForeground(paused ? new Color(200, 160, 40) : new Color(80, 200, 80));
        pauseBtn.setText(paused ? "▶ Resume" : "⏸ Pause");
        pauseBtn.setForeground(paused ? new Color(80, 200, 80) : new Color(200, 160, 40));
    }

    private void stopRepaint() {
        if (repaintTimer != null)
            repaintTimer.stop();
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
}