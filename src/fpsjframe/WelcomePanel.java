package fpsjframe;

import javax.swing.*;
import java.awt.*;

public class WelcomePanel extends JPanel {

    private final JSlider attackSlider;
    private final JSlider defenseSlider;
    private final JSlider movementSlider;
    private final JButton startButton;

    public WelcomePanel(Runnable onStart) {
        setBackground(new Color(15, 15, 15));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 16, 8, 16);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridwidth = 2;

        // Title
        JLabel title = new JLabel("Ecological Simulation");
        title.setFont(new Font("Monospaced", Font.BOLD, 28));
        title.setForeground(new Color(60, 200, 60));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 0;
        gbc.insets = new Insets(32, 16, 4, 16);
        add(title, gbc);

        // Subtitle
        JLabel subtitle = new JLabel("Configure your simulation before it begins.");
        subtitle.setFont(new Font("Monospaced", Font.PLAIN, 13));
        subtitle.setForeground(new Color(130, 130, 130));
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 16, 24, 16);
        add(subtitle, gbc);

        // --- ATTACK POWER ---
        attackSlider = new JSlider(1, 10, 5);
        gbc.gridy = 2;
        gbc.insets = new Insets(8, 16, 0, 16);
        add(makeSliderBlock(
            "Photosynthesis Rate",
            "How quickly each grass absorbs sunlight to gain energy. " +
            "Higher values mean faster energy gain and faster reproduction.",
            attackSlider
        ), gbc);

        // --- DEFENSE POWER ---
        defenseSlider = new JSlider(1, 10, 5);
        gbc.gridy = 3;
        add(makeSliderBlock(
            "Defense Power",
            "The shield strength protecting each energy unit. " +
            "Higher values mean more resilience against herbivore attacks (used in a future update).",
            defenseSlider
        ), gbc);

        // --- MOVEMENT POWER ---
        movementSlider = new JSlider(1, 10, 5);
        gbc.gridy = 4;
        add(makeSliderBlock(
            "Growth Speed",
            "How quickly grass spreads to unclaimed tiles after reproducing. " +
            "Think of it as the rate at which shoots grow toward available sunlight.",
            movementSlider
        ), gbc);

        // Start button
        startButton = new JButton("Begin Simulation");
        startButton.setFont(new Font("Monospaced", Font.BOLD, 15));
        startButton.setBackground(new Color(30, 100, 30));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));
        startButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        startButton.addActionListener(e -> {
            Grass.ATTACK_POWER   = attackSlider.getValue();
            Grass.DEFENSE_POWER  = defenseSlider.getValue();
            Grass.MOVEMENT_POWER = movementSlider.getValue();
            onStart.run();
        });

        gbc.gridy = 5;
        gbc.insets = new Insets(24, 80, 32, 80);
        add(startButton, gbc);
    }

    private JPanel makeSliderBlock(String name, String description, JSlider slider) {
        JPanel block = new JPanel();
        block.setBackground(new Color(25, 25, 25));
        block.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(50, 50, 50)),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        block.setLayout(new BorderLayout(0, 6));

        // Name + value label row
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setBackground(new Color(25, 25, 25));

        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(new Font("Monospaced", Font.BOLD, 14));
        nameLabel.setForeground(new Color(60, 200, 60));

        JLabel valueLabel = new JLabel(String.valueOf(slider.getValue()));
        valueLabel.setFont(new Font("Monospaced", Font.BOLD, 14));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        slider.addChangeListener(e -> valueLabel.setText(String.valueOf(slider.getValue())));

        topRow.add(nameLabel, BorderLayout.WEST);
        topRow.add(valueLabel, BorderLayout.EAST);

        // Description
        JLabel desc = new JLabel("<html><body style='width:340px'>" + description + "</body></html>");
        desc.setFont(new Font("Monospaced", Font.PLAIN, 11));
        desc.setForeground(new Color(130, 130, 130));

        // Style slider
        slider.setBackground(new Color(25, 25, 25));
        slider.setForeground(Color.WHITE);
        slider.setPaintTicks(true);
        slider.setMajorTickSpacing(1);
        slider.setPaintLabels(false);

        block.add(topRow, BorderLayout.NORTH);
        block.add(desc,   BorderLayout.CENTER);
        block.add(slider, BorderLayout.SOUTH);

        return block;
    }
}