package fpsjframe;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class WelcomePanel extends JPanel {

    public WelcomePanel(Consumer<World> onWorldCreated) {
        this(onWorldCreated, null);
    }

    public WelcomePanel(Consumer<World> onWorldCreated, Runnable onBack) {
        setBackground(new Color(15, 15, 15));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridwidth = 2;

        int row = 0;

        // Back button (top-left, if onBack provided)
        if (onBack != null) {
            JButton backBtn = new JButton("← Back");
            backBtn.setFont(new Font("Monospaced", Font.BOLD, 13));
            backBtn.setBackground(new Color(30, 30, 30));
            backBtn.setForeground(new Color(160, 160, 160));
            backBtn.setFocusPainted(false);
            backBtn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
            backBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            backBtn.addActionListener(e -> onBack.run());
            JPanel topLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            topLeft.setBackground(new Color(15, 15, 15));
            topLeft.add(backBtn);
            gbc.gridy = row++;
            gbc.insets = new Insets(14, 18, 0, 18);
            add(topLeft, gbc);
        }

        // Title
        JLabel title = new JLabel("New World");
        title.setFont(new Font("Monospaced", Font.BOLD, 36));
        title.setForeground(new Color(60, 220, 60));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = row++;
        gbc.insets = new Insets(40, 18, 8, 18);
        add(title, gbc);

        // Subtitle
        JLabel subtitle = new JLabel("Configure grass. Herbivores later.");
        subtitle.setFont(new Font("Monospaced", Font.PLAIN, 18));
        subtitle.setForeground(new Color(180, 180, 180));
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 18, 16, 18);
        add(subtitle, gbc);

        // World name field
        JTextField nameField = new JTextField("New World");
        nameField.setFont(new Font("Monospaced", Font.PLAIN, 16));
        nameField.setBackground(new Color(30, 30, 30));
        nameField.setForeground(Color.WHITE);
        nameField.setCaretColor(Color.WHITE);
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 60)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 18, 20, 18);
        add(nameField, gbc);

        // Grass header
        JLabel grassHeader = new JLabel("Grass Settings");
        grassHeader.setFont(new Font("Monospaced", Font.BOLD, 24));
        grassHeader.setForeground(new Color(80, 240, 80));
        grassHeader.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 18, 12, 18);
        add(grassHeader, gbc);

        // Sliders
        JSlider attackSlider = new JSlider(1, 10, 5);
        JSlider defenseSlider = new JSlider(1, 10, 5);
        JSlider movementSlider = new JSlider(1, 10, 5);
        JSlider sightSlider = new JSlider(1, 10, 5);

        gbc.gridy = row++;
        gbc.insets = new Insets(4, 18, 4, 18);
        add(makeSliderBlock("Attack", "Sunlight capture rate", attackSlider), gbc);
        gbc.gridy = row++;
        add(makeSliderBlock("Defense", "Resist herbivore damage", defenseSlider), gbc);
        gbc.gridy = row++;
        add(makeSliderBlock("Speed", "Growth expansion speed", movementSlider), gbc);
        gbc.gridy = row++;
        add(makeSliderBlock("Sight", "Reproduction scan range", sightSlider), gbc);

        // Herbivore placeholder
        JLabel herbHeader = new JLabel("Herbivores (Coming Soon)");
        herbHeader.setFont(new Font("Monospaced", Font.BOLD, 24));
        herbHeader.setForeground(new Color(220, 200, 80));
        herbHeader.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = row++;
        gbc.insets = new Insets(24, 18, 4, 18);
        add(herbHeader, gbc);

        JLabel herbDesc = new JLabel("Grazing, speed, survival");
        herbDesc.setFont(new Font("Monospaced", Font.PLAIN, 16));
        herbDesc.setForeground(new Color(170, 170, 170));
        herbDesc.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 18, 16, 18);
        add(herbDesc, gbc);

        // Start button
        JButton startButton = new JButton("Begin Simulation");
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

        gbc.gridy = row++;
        gbc.insets = new Insets(20, 90, 40, 90);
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
        desc.setFont(new Font("Monospaced", Font.PLAIN, 14));
        desc.setForeground(new Color(180, 180, 180));

        slider.setBackground(new Color(25, 25, 25));
        slider.setPaintTicks(false);

        block.add(topRow, BorderLayout.NORTH);
        block.add(desc, BorderLayout.CENTER);
        block.add(slider, BorderLayout.SOUTH);

        return block;
    }
}