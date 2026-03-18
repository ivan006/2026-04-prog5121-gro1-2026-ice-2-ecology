package fpsjframe;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class WelcomePanel extends JPanel {

    public WelcomePanel(Consumer<World> onWorldCreated) {
        this(onWorldCreated, null);
    }

    public WelcomePanel(Consumer<World> onWorldCreated, Runnable onBack) {
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        int row = 0;

        // Back button
        if (onBack != null) {
            JButton backBtn = new JButton("← Back");
            backBtn.putClientProperty("JButton.buttonType", "borderless");
            backBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            backBtn.addActionListener(e -> onBack.run());
            JPanel backPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            backPanel.setOpaque(false);
            backPanel.add(backBtn);
            gbc.gridy = row++;
            gbc.insets = new Insets(12, 18, 0, 18);
            add(backPanel, gbc);
        }

        // Title
        JLabel title = new JLabel("New World");
        title.setFont(new Font("Monospaced", Font.BOLD, 32));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = row++;
        gbc.insets = new Insets(24, 18, 4, 18);
        add(title, gbc);

        // Subtitle
        JLabel subtitle = new JLabel("Configure grass. Herbivores later.");
        subtitle.setForeground(UIManager.getColor("Label.disabledForeground"));
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 18, 16, 18);
        add(subtitle, gbc);

        // World name
        JTextField nameField = new JTextField("New World");
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 18, 16, 18);
        add(nameField, gbc);

        // Grass header
        JLabel grassHeader = new JLabel("Grass Settings");
        grassHeader.setFont(new Font("Monospaced", Font.BOLD, 18));
        grassHeader.setForeground(new Color(80, 200, 80));
        grassHeader.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 18, 8, 18);
        add(grassHeader, gbc);

        // Sliders
        JSlider attackSlider = new JSlider(1, 10, 5);
        JSlider defenseSlider = new JSlider(1, 10, 5);
        JSlider movementSlider = new JSlider(1, 10, 5);
        JSlider sightSlider = new JSlider(1, 10, 5);

        gbc.insets = new Insets(4, 18, 4, 18);
        gbc.gridy = row++;
        add(makeSliderBlock("Attack", "Sunlight capture rate", attackSlider), gbc);
        gbc.gridy = row++;
        add(makeSliderBlock("Defense", "Resist herbivore damage", defenseSlider), gbc);
        gbc.gridy = row++;
        add(makeSliderBlock("Speed", "Growth expansion speed", movementSlider), gbc);
        gbc.gridy = row++;
        add(makeSliderBlock("Sight", "Reproduction scan range", sightSlider), gbc);

        // Herbivore placeholder
        JSeparator sep = new JSeparator();
        gbc.gridy = row++;
        gbc.insets = new Insets(16, 18, 16, 18);
        add(sep, gbc);

        JLabel herbHeader = new JLabel("Herbivores — Coming Soon");
        herbHeader.setFont(new Font("Monospaced", Font.ITALIC, 14));
        herbHeader.setForeground(UIManager.getColor("Label.disabledForeground"));
        herbHeader.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 18, 16, 18);
        add(herbHeader, gbc);

        // Start button
        JButton startButton = new JButton("Begin Simulation");
        startButton.putClientProperty("JButton.buttonType", "default");
        startButton.setFont(new Font("Monospaced", Font.BOLD, 16));
        startButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        startButton.addActionListener(e -> {
            String worldName = nameField.getText().isBlank() ? null : nameField.getText().trim();
            World w = WorldManager.createWorld(
                    worldName,
                    attackSlider.getValue(),
                    defenseSlider.getValue(),
                    movementSlider.getValue(),
                    sightSlider.getValue());
            onWorldCreated.accept(w);
        });

        gbc.gridy = row++;
        gbc.insets = new Insets(8, 80, 40, 80);
        add(startButton, gbc);
    }

    private JPanel makeSliderBlock(String name, String description, JSlider slider) {
        JPanel block = new JPanel(new BorderLayout(0, 4));
        block.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor"), 1, true),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(new Font("Monospaced", Font.BOLD, 14));
        nameLabel.setForeground(new Color(80, 200, 80));

        JLabel valueLabel = new JLabel(String.valueOf(slider.getValue()));
        valueLabel.setFont(new Font("Monospaced", Font.BOLD, 14));
        slider.addChangeListener(e -> valueLabel.setText(String.valueOf(slider.getValue())));

        topRow.add(nameLabel, BorderLayout.WEST);
        topRow.add(valueLabel, BorderLayout.EAST);

        JLabel desc = new JLabel(description);
        desc.setFont(new Font("Monospaced", Font.PLAIN, 12));
        desc.setForeground(UIManager.getColor("Label.disabledForeground"));

        block.add(topRow, BorderLayout.NORTH);
        block.add(desc, BorderLayout.CENTER);
        block.add(slider, BorderLayout.SOUTH);

        return block;
    }
}