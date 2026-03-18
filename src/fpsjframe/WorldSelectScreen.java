package fpsjframe;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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

        JButton newBtn = new JButton("+ New World");
        newBtn.setFont(new Font("Monospaced", Font.BOLD, 14));
        newBtn.setBackground(new Color(30, 100, 30));
        newBtn.setForeground(Color.WHITE);
        newBtn.setFocusPainted(false);
        newBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        newBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        newBtn.addActionListener(e -> onCreateNew.run());
        titleBar.add(newBtn, BorderLayout.EAST);

        add(titleBar, BorderLayout.NORTH);

        // World list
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
                list.add(Box.createVerticalStrut(12));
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
        JPanel card = new JPanel(new BorderLayout(16, 0));
        card.setBackground(new Color(22, 22, 22));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(45, 45, 45)),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        // Left: name + date + status
        JPanel left = new JPanel();
        left.setBackground(new Color(22, 22, 22));
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel name = new JLabel(world.getName());
        name.setFont(new Font("Monospaced", Font.BOLD, 17));
        name.setForeground(Color.WHITE);

        JLabel date = new JLabel(world.getCreatedAt());
        date.setFont(new Font("Monospaced", Font.PLAIN, 12));
        date.setForeground(new Color(100, 100, 100));

        boolean running = world.getStatus() == World.Status.RUNNING;
        JLabel status = new JLabel(running ? "● RUNNING" : "⏸ PAUSED");
        status.setFont(new Font("Monospaced", Font.BOLD, 12));
        status.setForeground(running ? new Color(80, 240, 80) : new Color(220, 180, 60));

        left.add(name);
        left.add(Box.createVerticalStrut(4));
        left.add(date);
        left.add(Box.createVerticalStrut(4));
        left.add(status);

        // Center: organism summary
        JPanel summary = new JPanel();
        summary.setBackground(new Color(22, 22, 22));
        summary.setLayout(new BoxLayout(summary, BoxLayout.Y_AXIS));

        summary.add(makeStat("Grass", world.getGrassPopulation(),
                "ATK " + world.attackPower + "  DEF " + world.defensePower +
                        "  SPD " + world.movementPower + "  SIGHT " + world.sightRange,
                new Color(80, 240, 80)));

        // Right: Enter / Pause / Resume buttons
        JPanel buttons = new JPanel();
        buttons.setBackground(new Color(22, 22, 22));
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.Y_AXIS));

        JButton enterBtn = makeCardBtn("Enter", new Color(30, 80, 30), Color.WHITE);
        enterBtn.addActionListener(e -> enterWorld(world));

        JButton toggleBtn;
        if (running) {
            toggleBtn = makeCardBtn("Pause", new Color(60, 50, 10), new Color(220, 180, 60));
            toggleBtn.addActionListener(e -> {
                world.pause();
                refresh();
            });
        } else {
            toggleBtn = makeCardBtn("Resume", new Color(20, 60, 20), new Color(80, 240, 80));
            toggleBtn.addActionListener(e -> {
                world.resume();
                refresh();
            });
        }

        buttons.add(enterBtn);
        buttons.add(Box.createVerticalStrut(6));
        buttons.add(toggleBtn);

        card.add(left, BorderLayout.WEST);
        card.add(summary, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.EAST);

        return card;
    }

    private JLabel makeStat(String organism, int pop, String stats, Color color) {
        JLabel label = new JLabel("<html><b style='color:rgb(" +
                color.getRed() + "," + color.getGreen() + "," + color.getBlue() + ")'>" +
                organism + "</b>  Pop: " + pop + "  &nbsp;&nbsp;" + stats + "</html>");
        label.setFont(new Font("Monospaced", Font.PLAIN, 12));
        label.setForeground(new Color(160, 160, 160));
        return label;
    }

    private JButton makeCardBtn(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Monospaced", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }

    private void enterWorld(World world) {
        SimPanel sim = new SimPanel(world, () -> {
            // On exit: return to world select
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