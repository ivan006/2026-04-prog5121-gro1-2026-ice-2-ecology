package fpsjframe;

import javax.swing.*;
import java.awt.*;

public class WelcomePanel extends JPanel {

    private final JSlider attackSlider;
    private final JSlider defenseSlider;
    private final JSlider movementSlider;
    private final JSlider sightSlider;
    private final JButton startButton;
    private final JTextField nameField;

    public WelcomePanel(java.util.function.Consumer<World> onWorldCreated) {
        setBackground(new Color(15, 15, 15));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 18, 10, 18);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridwidth = 2;

        // Title
        JLabel title = new JLabel("Ecological Simulation");
        title.setFont(new Font("Monospaced", Font.BOLD, 36));
        title.setForeground(new Color(60, 220, 60));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 0;
        gbc.insets = new Insets(40, 18, 8, 18);
        add(title, gbc);

        // Subtitle
        JLabel subtitle = new JLabel("Configure grass. Herbivores later.");
        subtitle.setFont(new Font("Monospaced", Font.PLAIN, 18));
        subtitle.setForeground(new Color(180, 180, 180));
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 18, 28, 18);
        add(subtitle, gbc);

        // World name field
        nameField = new JTextField("New World");
        nameField.setFont(new Font("Monospaced", Font.PLAIN, 16));
        nameField.setBackground(new Color(30, 30, 30));
        nameField.setForeground(Color.WHITE);
        nameField.setCaretColor(Color.WHITE);
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 60)),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 18, 20, 18);
        add(nameField, gbc);

        // Grass header
        JLabel grassHeader = new JLabel("Grass Settings");
        grassHeader.setFont(new Font("Monospaced", Font.BOLD, 24));
        grassHeader.setForeground(new Color(80, 240, 80));
        grassHeader.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 2;
        gbc.insets = new Insets(10, 18, 16, 18);
        add(grassHeader, gbc);

        attackSlider = new JSlider(1, 10, 5);
        gbc.gridy = 10;
        gbc.insets = new Insets(10, 18, 10, 18);
        add(makeSliderBlock("Attack", "Sunlight capture rate", attackSlider), gbc);

        defenseSlider = new JSlider(1, 10, 5);
        gbc.gridy = 10;
        add(makeSliderBlock("Defense", "Resist herbivore damage", defenseSlider), gbc);

        movementSlider = new JSlider(1, 10, 5);
        gbc.gridy = 10;
        add(makeSliderBlock("Speed", "Growth expansion speed", movementSlider), gbc);

        sightSlider = new JSlider(1, 10, 5);
        gbc.gridy = 10;
        add(makeSliderBlock("Sight", "Reproduction scan range", sightSlider), gbc);

        // Herbivore placeholder
        JLabel herbHeader = new JLabel("Herbivores (Coming Soon)");
        herbHeader.setFont(new Font("Monospaced", Font.BOLD, 24));
        herbHeader.setForeground(new Color(220, 200, 80));
        herbHeader.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 10;
        gbc.insets = new Insets(30, 18, 8, 18);
        add(herbHeader, gbc);

        JLabel herbDesc = new JLabel("Grazing, speed, survival");
        herbDesc.setFont(new Font("Monospaced", Font.PLAIN, 18));
        herbDesc.setForeground(new Color(170, 170, 170));
        herbDesc.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 10;
        gbc.insets = new Insets(0, 18, 10, 18);
        add(herbDesc, gbc);

        // Start button
        startButton = new JButton("Begin Simulation");
        startButton.setFont(new Font("Monospaced", Font.BOLD, 20));
        startButton.setBackground(new Color(30, 120, 30));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.setBorder(BorderFactory.createEmptyBorder(14, 30, 14, 30));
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

        gbc.gridy = 10;
        gbc.insets = new Insets(28, 90, 40, 90);
        add(startButton, gbc);
    }

    private JPanel makeSliderBlock(String name, String description, JSlider slider) {
        JPanel block = new JPanel();
        block.setBackground(new Color(25, 25, 25));
        block.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 60)),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        block.setLayout(new BorderLayout(0, 6));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setBackground(new Color(25, 25, 25));

        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(new Font("Monospaced", Font.BOLD, 18));
        nameLabel.setForeground(new Color(80, 240, 80));

        JLabel valueLabel = new JLabel(String.valueOf(slider.getValue()));
        valueLabel.setFont(new Font("Monospaced", Font.BOLD, 18));
        valueLabel.setForeground(Color.WHITE);

        slider.addChangeListener(e -> valueLabel.setText(String.valueOf(slider.getValue())));

        topRow.add(nameLabel, BorderLayout.WEST);
        topRow.add(valueLabel, BorderLayout.EAST);

        JLabel desc = new JLabel(description);
        desc.setFont(new Font("Monospaced", Font.PLAIN, 16));
        desc.setForeground(new Color(180, 180, 180));

        slider.setBackground(new Color(25, 25, 25));
        slider.setPaintTicks(false);

        block.add(topRow, BorderLayout.NORTH);
        block.add(desc, BorderLayout.CENTER);
        block.add(slider, BorderLayout.SOUTH);

        return block;
    }
}