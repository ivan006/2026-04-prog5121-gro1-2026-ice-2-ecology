package fpsjframe;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class WorldSelectScreen extends JPanel {

    private final JFrame frame;
    private final Runnable onCreateNew;

    public WorldSelectScreen(JFrame frame, Runnable onCreateNew) {
        this.frame = frame;
        this.onCreateNew = onCreateNew;
        setBackground(new Color(12, 12, 12));
        setLayout(new BorderLayout());
        build();

        // Auto-refresh population counts every 2 seconds
        javax.swing.Timer refreshTimer = new javax.swing.Timer(2000, e -> build());
        refreshTimer.start();
    }

    private void build() {
        removeAll();

        // Title bar
        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setBackground(new Color(12, 12, 12));
        titleBar.setBorder(BorderFactory.createEmptyBorder(28, 28, 12, 28));

        JLabel title = new JLabel("Worlds");
        title.setFont(new Font("Monospaced", Font.BOLD, 32));
        title.setForeground(new Color(80, 240, 80));
        titleBar.add(title, BorderLayout.WEST);

        if (onCreateNew != null) {
            JButton newBtn = new JButton("+ New World");
            newBtn.setFont(new Font("Monospaced", Font.BOLD, 14));
            newBtn.setBackground(new Color(30, 100, 30));
            newBtn.setForeground(Color.WHITE);
            newBtn.setFocusPainted(false);
            newBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            newBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            newBtn.addActionListener(e -> onCreateNew.run());
            titleBar.add(newBtn, BorderLayout.EAST);
        }

        add(titleBar, BorderLayout.NORTH);

        List<World> worlds = WorldManager.getWorlds();

        if (worlds.isEmpty()) {
            JLabel empty = new JLabel("No worlds yet. Create one to begin.", SwingConstants.CENTER);
            empty.setFont(new Font("Monospaced", Font.ITALIC, 16));
            empty.setForeground(new Color(80, 80, 80));
            add(empty, BorderLayout.CENTER);
        } else {
            JPanel list = new JPanel();
            list.setBackground(new Color(12, 12, 12));
            list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
            list.setBorder(BorderFactory.createEmptyBorder(0, 28, 28, 28));

            for (World w : worlds) {
                list.add(makeWorldCard(w));
                list.add(Box.createVerticalStrut(14));
            }

            JScrollPane scroll = new JScrollPane(list);
            scroll.setBorder(null);
            scroll.getViewport().setBackground(new Color(12, 12, 12));
            add(scroll, BorderLayout.CENTER);
        }

        revalidate();
        repaint();
    }

    private JPanel makeWorldCard(World world) {
        boolean running = world.getStatus() == World.Status.RUNNING;

        JPanel card = new JPanel(new BorderLayout(20, 0));
        card.setBackground(new Color(22, 22, 22));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(45, 45, 45)),
                BorderFactory.createEmptyBorder(16, 20, 16, 20)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

        // --- LEFT: name + date + status ---
        JPanel left = new JPanel();
        left.setBackground(new Color(22, 22, 22));
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setPreferredSize(new Dimension(180, 0));

        JLabel nameLabel = new JLabel(world.getName());
        nameLabel.setFont(new Font("Monospaced", Font.BOLD, 16));
        nameLabel.setForeground(Color.WHITE);

        JLabel dateLabel = new JLabel(world.getCreatedAt());
        dateLabel.setFont(new Font("Monospaced", Font.PLAIN, 11));
        dateLabel.setForeground(new Color(90, 90, 90));

        JLabel statusLabel = new JLabel(running ? "● RUNNING" : "⏸ PAUSED");
        statusLabel.setFont(new Font("Monospaced", Font.BOLD, 12));
        statusLabel.setForeground(running ? new Color(80, 240, 80) : new Color(220, 180, 60));

        left.add(nameLabel);
        left.add(Box.createVerticalStrut(4));
        left.add(dateLabel);
        left.add(Box.createVerticalStrut(6));
        left.add(statusLabel);

        // --- CENTER: input + output summary ---
        JPanel center = new JPanel();
        center.setBackground(new Color(22, 22, 22));
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        // Input section
        center.add(sectionLabel("INPUTS"));
        center.add(Box.createVerticalStrut(3));
        center.add(statRow("Grass",
                "ATK " + world.attackPower +
                        "  DEF " + world.defensePower +
                        "  SPD " + world.movementPower +
                        "  SIGHT " + world.sightRange,
                new Color(80, 240, 80)));
        center.add(Box.createVerticalStrut(8));

        // Output section
        center.add(sectionLabel("POPULATION"));
        center.add(Box.createVerticalStrut(3));
        center.add(statRow("Grass", String.valueOf(world.getGrassPopulation()),
                new Color(80, 240, 80)));
        center.add(statRow("Herbivore", "—", new Color(100, 100, 100)));
        center.add(statRow("Carnivore", "—", new Color(100, 100, 100)));

        // --- RIGHT: action buttons ---
        JPanel buttons = new JPanel();
        buttons.setBackground(new Color(22, 22, 22));
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.Y_AXIS));

        JButton enterBtn = cardBtn("Enter →", new Color(30, 80, 30), Color.WHITE);
        enterBtn.addActionListener(e -> enterWorld(world));

        JButton deleteBtn = cardBtn("Delete", new Color(60, 15, 15), new Color(200, 80, 80));
        deleteBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(frame,
                    "Delete \"" + world.getName() + "\"?", "Confirm",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                WorldManager.removeWorld(world);
                refresh();
            }
        });

        buttons.add(enterBtn);
        buttons.add(Box.createVerticalStrut(6));
        buttons.add(deleteBtn);

        card.add(left, BorderLayout.WEST);
        card.add(center, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.EAST);

        return card;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Monospaced", Font.BOLD, 10));
        l.setForeground(new Color(80, 80, 80));
        return l;
    }

    private JLabel statRow(String organism, String value, Color color) {
        JLabel l = new JLabel(organism + ":  " + value);
        l.setFont(new Font("Monospaced", Font.PLAIN, 12));
        l.setForeground(color);
        return l;
    }

    private JButton cardBtn(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Monospaced", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }

    private void enterWorld(World world) {
        SimPanel sim = new SimPanel(world, () -> {
            frame.getContentPane().removeAll();
            frame.getContentPane().add(this);
            frame.revalidate();
            frame.repaint();
            refresh();
        });
        frame.getContentPane().removeAll();
        frame.getContentPane().add(sim);
        frame.revalidate();
        frame.repaint();
        sim.requestFocusInWindow();
    }

    public void refresh() {
        build();
    }
}