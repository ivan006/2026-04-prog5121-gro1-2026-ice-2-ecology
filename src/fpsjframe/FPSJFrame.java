package fpsjframe;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class FPSJFrame extends JPanel implements Runnable {

    // Grid config
    public static final int GRID_COLS = 50;
    public static final int GRID_ROWS = 30;
    public static final int TILE_SIZE = 32;

    // Panel pixel size
    public static final int WIDTH = GRID_COLS * TILE_SIZE;
    public static final int HEIGHT = GRID_ROWS * TILE_SIZE;

    // 60 ticks per second
    private static final long TICK_NS = 1_000_000_000L / 60;

    private Thread gameThread;
    private boolean running = false;

    // The world
    private final Tile[][] grid = new Tile[GRID_ROWS][GRID_COLS];
    private final List<Grass> grassList = new CopyOnWriteArrayList<>();
    public static boolean gridFull = false;
    private static int claimedCount = 0;

    public static void onTileClaimed() {
        claimedCount++;
        if (claimedCount >= GRID_ROWS * GRID_COLS)
            gridFull = true;
    }

    private int hoverRow = -1;
    private int hoverCol = -1;

    public FPSJFrame() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        initGrid();
        spawnInitialGrass();
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                hoverRow = e.getY() / TILE_SIZE;
                hoverCol = e.getX() / TILE_SIZE;
            }
        });
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_G && hud != null)
                    hud.toggleGraph();
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (hud != null)
                    hud.onClick(e.getX(), e.getY());
            }
        });
    }

    private void spawnInitialGrass() {
        int centerRow = GRID_ROWS / 2;
        int centerCol = GRID_COLS / 2;
        float startPx = centerCol * TILE_SIZE;
        float startPy = centerRow * TILE_SIZE;
        Grass g = new Grass(startPx, startPy, centerRow, centerCol);
        grassList.add(g);
    }

    private void initGrid() {
        for (int row = 0; row < GRID_ROWS; row++) {
            for (int col = 0; col < GRID_COLS; col++) {
                grid[row][col] = new Tile();
            }
        }
    }

    private Hud hud;

    public void start() {
        running = true;
        hud = new Hud();
        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void run() {
        long lastTime = System.nanoTime();

        while (running) {
            long now = System.nanoTime();

            if (now - lastTime >= TICK_NS) {
                lastTime = now;
                tick();
                repaint();
            }

            try {
                Thread.sleep(1);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void tick() {
        for (Grass g : grassList) {
            g.tick(grid, grassList);
        }
        grassList.removeIf(Grass::isDead);
        int pop = (int) grassList.stream().filter(gr -> !gr.isDying()).count();
        if (hud != null)
            hud.tick(pop);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        drawGrid((Graphics2D) g);
        for (Grass grass : grassList) {
            grass.draw((Graphics2D) g, hoverRow, hoverCol);
        }
        if (hud != null)
            hud.draw((Graphics2D) g, (int) grassList.stream().filter(gr -> !gr.isDying()).count(), WIDTH, HEIGHT);
    }

    private void drawGrid(Graphics2D g) {
        for (int row = 0; row < GRID_ROWS; row++) {
            for (int col = 0; col < GRID_COLS; col++) {
                int x = col * TILE_SIZE;
                int y = row * TILE_SIZE;

                g.setColor(new Color(20, 20, 20));
                g.fillRect(x, y, TILE_SIZE, TILE_SIZE);

                g.setColor(new Color(35, 35, 35));
                g.drawRect(x, y, TILE_SIZE, TILE_SIZE);
            }
        }
    }

    public Tile getTile(int row, int col) {
        if (row < 0 || row >= GRID_ROWS || col < 0 || col >= GRID_COLS)
            return null;
        return grid[row][col];
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Ecological Simulation");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);

            FPSJFrame sim = new FPSJFrame();

            WelcomePanel welcome = new WelcomePanel(() -> {
                frame.getContentPane().removeAll();
                frame.getContentPane().add(sim);
                frame.pack();
                frame.setLocationRelativeTo(null);
                frame.revalidate();
                sim.start();
            });

            frame.add(welcome);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}