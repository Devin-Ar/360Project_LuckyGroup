package drippyspelunk.view.combat;

import javax.swing.*;
import java.awt.*;

/**
 * Dialog for selecting attack types during combat.
 *
 * @author David Norman
 * @version 1.0
 */

public class CombatAttackDialog extends JDialog {

    public enum AttackType {
        LIGHT("Light Attack", 15, 30, 90, 100),
        HEAVY("Heavy Attack", 40, 65, 40, 60),
        HAIL_MARY("Hail Mary", 80, 100, 20, 30);

        private final String name;
        private final int minDamage;
        private final int maxDamage;
        private final int minHitChance;
        private final int maxHitChance;

        AttackType(String theName, int theMinDmg, int theMaxDmg, int theMinHit, int theMaxHit) {
            this.name = theName;
            this.minDamage = theMinDmg;
            this.maxDamage = theMaxDmg;
            this.minHitChance = theMinHit;
            this.maxHitChance = theMaxHit;
        }

        public String getName() { return name; }
        public int getMinDamage() { return minDamage; }
        public int getMaxDamage() { return maxDamage; }
        public int getMinHitChance() { return minHitChance; }
        public int getMaxHitChance() { return maxHitChance; }
    }

    private AttackType selectedAttack = null;
    private final int guiScale;

    public CombatAttackDialog(JFrame parent, int guiScale) {
        super(parent, "Choose Attack", true);
        this.guiScale = guiScale;
        initializeDialog();
    }

    private void initializeDialog() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5 * guiScale, 5 * guiScale, 5 * guiScale, 5 * guiScale);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridwidth = 1;

        // Title
        JLabel titleLabel = new JLabel("Select Attack Type", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14 * guiScale));
        gbc.gridy = 0;
        add(titleLabel, gbc);

        // Attack buttons
        gbc.gridy = 1;
        addAttackOption(AttackType.LIGHT, gbc);

        gbc.gridy = 2;
        addAttackOption(AttackType.HEAVY, gbc);

        gbc.gridy = 3;
        addAttackOption(AttackType.HAIL_MARY, gbc);

        // Cancel button
        gbc.gridy = 4;
        JButton cancelButton = new JButton("Cancel");
        styleButton(cancelButton, Color.GRAY);
        cancelButton.addActionListener(e -> {
            selectedAttack = null;
            dispose();
        });
        add(cancelButton, gbc);

        pack();
        setLocationRelativeTo(getParent());
        setResizable(false);
    }

    private void addAttackOption(AttackType attackType, GridBagConstraints gbc) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(200 * guiScale, 60 * guiScale));

        JButton button = new JButton(attackType.getName());
        button.setPreferredSize(new Dimension(200 * guiScale, 30 * guiScale));

        Color color = switch (attackType) {
            case LIGHT -> new Color(100, 200, 100);
            case HEAVY -> new Color(200, 150, 50);
            case HAIL_MARY -> new Color(200, 50, 50);
        };
        styleButton(button, color);

        button.addActionListener(e -> {
            selectedAttack = attackType;
            dispose();
        });

        JLabel infoLabel = new JLabel("Damage: " +
                attackType.getMinDamage() + "-" + attackType.getMaxDamage() +
                " | Hit: " + attackType.getMinHitChance() + "-" + attackType.getMaxHitChance() + "%", SwingConstants.CENTER);
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 10 * guiScale));

        panel.add(button, BorderLayout.NORTH);
        panel.add(infoLabel, BorderLayout.SOUTH);

        add(panel, gbc);
    }

    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 11 * guiScale));
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        button.setFocusPainted(false);
        button.setOpaque(true);
    }

    public AttackType showAndGetAttack() {
        setVisible(true);
        return selectedAttack;
    }
}