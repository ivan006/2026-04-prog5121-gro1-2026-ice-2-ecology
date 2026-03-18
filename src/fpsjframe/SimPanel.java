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

    private final JLabel statusLabel;
    private final JLabel grassLabel;
    private final JLabel timeLabel;
    private final JButton pauseBtn;
    private final JButton graphsBtn;
    private final JButton exitBtn;
    private final JButton closeModalBtn;
    private final JButton prevPageBtn;
    private final JButton nextPageBtn;

    public SimPanel(World world, Runnable onExit) {
        this.world = world;
        this.onExit = onExit;

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(FPSJFrame.WIDTH, FPSJFrame.HEIGHT));
        setFocusable(true);

        // ---- Top bar ----
        JPanel topBar = new JPanel(new BorderLayout(8, 0));
        topBar.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        statusLabel = new JLabel();
        statusLabel.setFont(new Font("Monospaced", Font.BOLD, 13));
        topBar.add(statusLabel, BorderLayout.WEST);

        JPanel centerInfo = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        centerInfo.setOpaque(false);
        grassLabel = new JLabel();
        grassLabel.setFont(new Font("Monospaced", Font.BOLD, 13));
        grassLabel.setForeground(new Color(80, 200, 80));
        timeLabel = new JLabel();
        timeLabel.setFont(new Font("Monospaced", Font.PLAIN, 13));
        centerInfo.add(grassLabel);
        centerInfo.add(timeLabel);
        topBar.add(centerInfo, BorderLayout.CENTER);

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightBtns.setOpaque(false);

        graphsBtn = new JButton("Graphs");
        graphsBtn.putClientProperty("JButton.buttonType", "borderless");
        graphsBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        graphsBtn.addActionListener(e -> {
            world.hud.toggleGraph();
            updateModalOverlay();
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

        add(topBar, BorderLayout.NORTH);

        // ---- Canvas + modal close button in layered pane ----
        JLayeredPane layered = new JLayeredPane();
        layered.setPreferredSize(new Dimension(FPSJFrame.WIDTH, FPSJFrame.HEIGHT));

        // Canvas
        JPanel canvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                drawGrid(g2);
                for (Grass grass : world.grassList)
                    grass.draw(g2, hoverRow, hoverCol);
                world.hud.draw(g2, getWidth(), getHeight());
            }
        };
        canvas.setBackground(Color.BLACK);
        canvas.setBounds(0, 0, FPSJFrame.WIDTH, FPSJFrame.HEIGHT);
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

        // Real close button for modal
        closeModalBtn = new JButton("✕  Close");
        closeModalBtn.putClientProperty("JButton.buttonType", "borderless");
        closeModalBtn.setForeground(new Color(200, 80, 80));
        closeModalBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeModalBtn.setVisible(false);
        closeModalBtn.addActionListener(e -> {
            world.hud.toggleGraph();
            updateModalOverlay();
        });

        // Real pagination buttons
        prevPageBtn = new JButton("< Older");
        prevPageBtn.putClientProperty("JButton.buttonType", "borderless");
        prevPageBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        prevPageBtn.setVisible(false);
        prevPageBtn.addActionListener(e -> {
            world.hud.graphModal().prevPage();
            updateModalOverlay();
        });

        nextPageBtn = new JButton("Newer >");
        nextPageBtn.putClientProperty("JButton.buttonType", "borderless");
        nextPageBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        nextPageBtn.setVisible(false);
        nextPageBtn.addActionListener(e -> {
            world.hud.graphModal().nextPage();
            updateModalOverlay();
        });

        layered.add(canvas, JLayeredPane.DEFAULT_LAYER);
        layered.add(prevPageBtn, JLayeredPane.PALETTE_LAYER);
        layered.add(nextPageBtn, JLayeredPane.PALETTE_LAYER);
        layered.add(closeModalBtn, JLayeredPane.PALETTE_LAYER);

        add(layered, BorderLayout.CENTER);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_G) {
                    world.hud.toggleGraph();
                    updateModalOverlay();
                }
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    if (world.hud.isGraphVisible()) {
                        world.hud.toggleGraph();
                        updateModalOverlay();
                    } else {
                        stopRepaint();
                        onExit.run();
                    }
                }
            }
        });

        updateTopBar();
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
        grassLabel.setText("Grass: " + world.getGrassPopulation());
        timeLabel.setText("⏱  " + world.hud.getElapsedTime());
        graphsBtn.setForeground(world.hud.isGraphVisible() ? new Color(80, 200, 80) : null);
    }

    private void updateModalOverlay() {
        GraphModal modal = world.hud.graphModal();
        boolean visible = world.hud.isGraphVisible();
        closeModalBtn.setVisible(visible);
        prevPageBtn.setVisible(visible);
        nextPageBtn.setVisible(visible);
        if (visible) {
            int mx = GraphModal.MARGIN_X;
            int my = GraphModal.MARGIN_TOP;
            int mw = FPSJFrame.WIDTH - mx * 2;
            int barY = my + GraphModal.BAR_Y_OFFSET;
            int midX = mx + mw / 2;
            int btnW = 80, btnH = 26;

            // Close — top right of modal
            closeModalBtn.setBounds(mx + mw - btnW - 8, my + 8, btnW, btnH);

            // Prev / Next — centered in pagination bar
            prevPageBtn.setBounds(midX - btnW - 90, barY, btnW, btnH);
            nextPageBtn.setBounds(midX + 90, barY, btnW, btnH);

            prevPageBtn.setEnabled(modal.canGoPrev());
            nextPageBtn.setEnabled(modal.canGoNext());
        }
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