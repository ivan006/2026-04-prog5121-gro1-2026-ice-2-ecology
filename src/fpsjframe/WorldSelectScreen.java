package fpsjframe;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

public class WorldSelectScreen extends JPanel {

    private final JFrame frame;
    private final Runnable onCreateNew;

    public WorldSelectScreen(JFrame frame, Runnable onCreateNew) {
        this.frame = frame;
        this.onCreateNew = onCreateNew;
        setLayout(new BorderLayout());
        build();
        new javax.swing.Timer(2000, e -> build()).start();
    }

    private void build() {
        removeAll();

        // Title bar
        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setBorder(BorderFactory.createEmptyBorder(24, 28, 12, 28));

        JLabel title = new JLabel("Worlds");
        title.setFont(new Font("Monospaced", Font.BOLD, 28));
        titleBar.add(title, BorderLayout.WEST);

        if (onCreateNew != null) {
            JButton newBtn = new JButton("+ New World");
            newBtn.putClientProperty("JButton.buttonType", "default");
            newBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            newBtn.addActionListener(e -> onCreateNew.run());
            titleBar.add(newBtn, BorderLayout.EAST);
        }

        add(titleBar, BorderLayout.NORTH);

        List<World> worlds = WorldManager.getWorlds();

        if (worlds.isEmpty()) {
            JLabel empty = new JLabel("No worlds yet. Create one to begin.", SwingConstants.CENTER);
            empty.setForeground(UIManager.getColor("Label.disabledForeground"));
            add(empty, BorderLayout.CENTER);
        } else {
            JPanel list = new JPanel();
            list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
            list.setBorder(BorderFactory.createEmptyBorder(0, 28, 28, 28));

            for (World w : worlds) {
                list.add(makeWorldCard(w));
                list.add(Box.createVerticalStrut(10));
            }

            JScrollPane scroll = new JScrollPane(list);
            scroll.setBorder(null);
            add(scroll, BorderLayout.CENTER);
        }

        revalidate();
        repaint();
    }

    private JPanel makeWorldCard(World world) {
        boolean running = world.getStatus() == World.Status.RUNNING;

        JPanel card = new JPanel(new BorderLayout(20, 0));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor"), 1, true),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        // LEFT: name + date
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setPreferredSize(new Dimension(200, 0));

        JLabel nameLabel = new JLabel(world.getName());
        nameLabel.setFont(new Font("Monospaced", Font.BOLD, 15));

        JLabel dateLabel = new JLabel(world.getCreatedAt());
        dateLabel.setFont(new Font("Monospaced", Font.PLAIN, 11));
        dateLabel.setForeground(UIManager.getColor("Label.disabledForeground"));

        left.add(nameLabel);
        left.add(Box.createVerticalStrut(3));
        left.add(dateLabel);

        // CENTER: inputs + population table
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        // Section/column headers spanning 7 columns
        JPanel headerSplit = new JPanel(new GridLayout(1, 7, 16, 0));
        headerSplit.setOpaque(false);
        headerSplit.add(sectionLabel("INPUTS"));
        headerSplit.add(new JLabel());
        headerSplit.add(new JLabel());
        headerSplit.add(new JLabel());
        headerSplit.add(new JLabel());
        headerSplit.add(new JLabel());
        headerSplit.add(sectionLabel("POPULATION"));
        center.add(headerSplit);
        center.add(Box.createVerticalStrut(3));

        // Sub-headers
        JPanel subHeader = new JPanel(new GridLayout(1, 7, 16, 0));
        subHeader.setOpaque(false);
        for (String h : new String[]{ "Organism", "Attack", "Defense", "Speed", "Sight", "", "Count" })
            subHeader.add(sectionLabel(h));
        center.add(subHeader);
        center.add(Box.createVerticalStrut(3));

        // Data rows
        String[][] inputRows = {
            {
                "Grass",
                String.valueOf(world.attackPower),
                String.valueOf(world.defensePower),
                String.valueOf(world.movementPower),
                String.valueOf(world.sightRange),
                "",
                String.valueOf(world.getGrassPopulation())
            },
            {
                "Herbivore",
                String.valueOf(world.preyAttackPower),
                String.valueOf(world.preyDefensePower),
                String.valueOf(world.preyMovementPower),
                String.valueOf(world.preySightRange),
                "",
                String.valueOf(world.getPreyPopulation())
            },
            {
                "Carnivore",
                String.valueOf(world.carnAttackPower),
                String.valueOf(world.carnDefensePower),
                String.valueOf(world.carnMovementPower),
                String.valueOf(world.carnSightRange),
                "",
                String.valueOf(world.getCarnivorePopulation())
            }
        };
        Color[] colors = {
            new Color(80, 200, 80),    // grass green
            new Color(200, 145, 55),   // herbivore brown
            new Color(220, 80, 60)     // carnivore red
        };

        for (int r = 0; r < inputRows.length; r++) {
            JPanel row = new JPanel(new GridLayout(1, 7, 16, 0));
            row.setOpaque(false);
            Color c = colors[r];
            for (String val : inputRows[r]) {
                JLabel lbl = new JLabel(val);
                lbl.setFont(new Font("Monospaced", Font.PLAIN, 12));
                lbl.setForeground(c);
                row.add(lbl);
            }
            center.add(row);
        }

        // RIGHT: buttons
        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.Y_AXIS));

        JButton enterBtn = new JButton("Enter →");
        enterBtn.putClientProperty("JButton.buttonType", "default");
        enterBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        enterBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        enterBtn.addActionListener(e -> enterWorld(world));

        JButton pauseBtn = new JButton(running ? "Pause" : "Resume");
        pauseBtn.putClientProperty("JButton.buttonType", "borderless");
        pauseBtn.setForeground(running ? new Color(80, 200, 80) : new Color(200, 160, 40));
        pauseBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        pauseBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        pauseBtn.addActionListener(e -> {
            if (world.getStatus() == World.Status.RUNNING)
                world.pause();
            else
                world.resume();
            refresh();
        });

        JButton deleteBtn = new JButton("Delete");
        deleteBtn.putClientProperty("JButton.buttonType", "borderless");
        deleteBtn.setForeground(new Color(200, 80, 80));
        deleteBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        deleteBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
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
        buttons.add(Box.createVerticalStrut(4));
        buttons.add(pauseBtn);
        buttons.add(Box.createVerticalStrut(4));
        buttons.add(deleteBtn);

        card.add(left, BorderLayout.WEST);
        card.add(center, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.EAST);

        return card;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Monospaced", Font.BOLD, 10));
        l.setForeground(UIManager.getColor("Label.disabledForeground"));
        return l;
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
