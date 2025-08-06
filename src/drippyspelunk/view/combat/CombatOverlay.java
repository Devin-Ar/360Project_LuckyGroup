package drippyspelunk.view.combat;

import drippyspelunk.model.dungeon.DungeonCrawlerLogic;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeListener;

/**
 * Combat overlay that appears over the dungeon screen during combat.
 * Shows health bars, combat buttons, and combat messages.
 *
 * @author David Norman
 * @version 1.1
 */
public class CombatOverlay extends JPanel {

    private final DungeonCrawlerLogic myLogic;
    private final int myGuiScale;

    private JButton myAttackButton;
    private JButton myBlockButton;
    private JButton myInventoryButton;
    private JButton myRunButton;
    private JPanel myButtonPanel;
    private JLabel myCombatMessageLabel;

    // Health bar colors
    private static final Color HEALTH_BAR_BACKGROUND = Color.DARK_GRAY;
    private static final Color PLAYER_HEALTH_COLOR = Color.GREEN;
    private static final Color ENEMY_HEALTH_COLOR = Color.RED;

    // Health bar dimensions (scaled)
    private static final int HEALTH_BAR_WIDTH = 80;
    private static final int HEALTH_BAR_HEIGHT = 8;
    private static final int HEALTH_BAR_OFFSET_Y = -35; // Moved higher above characters

    // Combat positioning constants - these should match DungeonCrawlerLogic
    private static final int COMBAT_PLAYER_X = 130;  // centered under player health bar
    private static final int COMBAT_PLAYER_Y = 200;  // moved down to be under health bar
    private static final int COMBAT_ENEMY_X = 310;   // moved further right to be under Impostor health bar
    private static final int COMBAT_ENEMY_Y = 160;   // moved down to be visible under health bar
    private static final int CHARACTER_WIDTH = 50;   // Update to actual sprite width if different

    private PropertyChangeListener combatMessageListener;

    public CombatOverlay(DungeonCrawlerLogic theLogic, int theGuiScale) {
        myLogic = theLogic;
        myGuiScale = theGuiScale;

        setOpaque(false); // Make overlay transparent
        setLayout(new BorderLayout());

        initializeButtons();
        setupLayout();
        setupListeners();
    }

    private void initializeButtons() {
        myAttackButton = new JButton("Attack (A/1)");
        myBlockButton = new JButton("Block (B/2)");
        myInventoryButton = new JButton("Inventory (I/3)");
        myRunButton = new JButton("Run (R/4)");

        // Scale button size
        Dimension buttonSize = new Dimension(80 * myGuiScale, 25 * myGuiScale);
        myAttackButton.setPreferredSize(buttonSize);
        myBlockButton.setPreferredSize(buttonSize);
        myInventoryButton.setPreferredSize(buttonSize);
        myRunButton.setPreferredSize(buttonSize);

        // Style buttons for better visibility
        styleButton(myAttackButton, Color.RED);
        styleButton(myBlockButton, new Color(100, 100, 255)); // Light blue
        styleButton(myInventoryButton, Color.BLUE);
        styleButton(myRunButton, Color.ORANGE);

        // Add action listeners
        myAttackButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                myLogic.performAttack();
            }
        });

        myBlockButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                myLogic.performBlock();
            }
        });

        myInventoryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                myLogic.openInventory();
            }
        });

        myRunButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                myLogic.runFromCombat();
            }
        });

        // Initialize combat message label
        myCombatMessageLabel = new JLabel("Combat Started!", SwingConstants.CENTER);
        myCombatMessageLabel.setFont(new Font("Arial", Font.BOLD, 12 * myGuiScale));
        myCombatMessageLabel.setForeground(Color.WHITE);
        myCombatMessageLabel.setBackground(new Color(0, 0, 0, 150));
        myCombatMessageLabel.setOpaque(true);
        myCombatMessageLabel.setBorder(BorderFactory.createEmptyBorder(5 * myGuiScale, 10 * myGuiScale, 5 * myGuiScale, 10 * myGuiScale));
    }

    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, Math.max(1, 10 * myGuiScale)));
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        button.setFocusPainted(false);
        button.setOpaque(true);
    }

    private void setupLayout() {
        // Add combat message at the top
        add(myCombatMessageLabel, BorderLayout.NORTH);

        myButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5 * myGuiScale, 5 * myGuiScale));
        myButtonPanel.setOpaque(false);

        myButtonPanel.add(myAttackButton);
        myButtonPanel.add(myBlockButton);
        myButtonPanel.add(myInventoryButton);
        myButtonPanel.add(myRunButton);

        // Position buttons at the bottom
        add(myButtonPanel, BorderLayout.SOUTH);
    }

    private void setupListeners() {
        // Listen for combat messages
        combatMessageListener = evt -> {
            String message = (String) evt.getNewValue();
            if (message != null) {
                SwingUtilities.invokeLater(() -> {
                    myCombatMessageLabel.setText(message);
                });
            }
        };
        myLogic.addPropertyChangeListener("combatMessage", combatMessageListener);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (!myLogic.isInCombat()) {
            return;
        }

        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw lighter semi-transparent background to slightly darken the dungeon
        g2d.setColor(new Color(0, 0, 0, 30)); // Reduced opacity from 100 to 30
        g2d.fillRect(0, 0, getWidth(), getHeight());

        drawHealthBars(g2d);

        g2d.dispose();
    }

    private void drawHealthBars(Graphics2D g2d) {
        Player player = myLogic.getPlayer();
        Enemy enemy = myLogic.getCurrentCombatEnemy();

        if (player == null || enemy == null) {
            return;
        }

        // Calculate positions based on combat positions
        // Note: We need to account for the wall offset used in DungeonContentPanel
        final int WALL_OFFSCREEN_AMOUNT = 28;
        int globalYOffset = WALL_OFFSCREEN_AMOUNT * myGuiScale;

        // Get the player's character name, fallback to "Player" if not available
        String playerName = getPlayerDisplayName(player);

        // Draw player health bar
        int playerRenderX = (COMBAT_PLAYER_X - CHARACTER_WIDTH / 2) * myGuiScale;
        int playerRenderY = COMBAT_PLAYER_Y * myGuiScale - globalYOffset;
        drawHealthBar(g2d, playerRenderX, playerRenderY + HEALTH_BAR_OFFSET_Y * myGuiScale,
                player.getHealth(), player.getMaxHealth(), PLAYER_HEALTH_COLOR, playerName);

        // Draw enemy health bar
        int enemyRenderX = (COMBAT_ENEMY_X - CHARACTER_WIDTH / 2) * myGuiScale + (CHARACTER_WIDTH * myGuiScale) / 2;
        int enemyRenderY = COMBAT_ENEMY_Y * myGuiScale - globalYOffset;

        drawHealthBar(g2d, enemyRenderX, enemyRenderY + HEALTH_BAR_OFFSET_Y * myGuiScale,
                enemy.getHealth(), enemy.getMaxHealth(), ENEMY_HEALTH_COLOR, enemy.getName());
    }

    /**
     * Gets the display name for the player character.
     * Uses the character's actual name from the database if available.
     */
    private String getPlayerDisplayName(Player player) {
        if (player == null) {
            return "Player";
        }

        // Try to get the character name from the player's character data
        // Since Player has myCharacterData field, we need to access it through a getter method
        // or use the character class name which is available
        String characterClass = player.getCharacterClass();

        // If we have character class info, and it's not the default, use it
        if (characterClass != null && !characterClass.trim().isEmpty() && !characterClass.equals("Adventurer")) {
            // For database characters, the character class might be something like "Thief", "Hero", etc.
            // But we want the full name like "Shadow Thief", "Noble Hero"
            // Let's use the DungeonCrawlerLogic to get the selected character name
            String selectedCharacterName = myLogic.getSelectedCharacterName();
            if (selectedCharacterName != null && !selectedCharacterName.trim().isEmpty()) {
                return selectedCharacterName;
            }

            // Fallback to character class
            return characterClass;
        }

        // Final fallback
        return "Player";
    }

    private void drawHealthBar(Graphics2D g2d, int x, int y, int currentHealth, int maxHealth,
                               Color healthColor, String name) {
        int barWidth = HEALTH_BAR_WIDTH * myGuiScale;
        int barHeight = HEALTH_BAR_HEIGHT * myGuiScale;

        // Center the health bar above the character
        int barX = x - barWidth / 2;
        int barY = y;

        // Draw background
        g2d.setColor(HEALTH_BAR_BACKGROUND);
        g2d.fillRect(barX, barY, barWidth, barHeight);

        // Draw health
        if (maxHealth > 0) {
            int healthWidth = (int) ((double) currentHealth / maxHealth * barWidth);
            g2d.setColor(healthColor);
            g2d.fillRect(barX, barY, healthWidth, barHeight);
        }

        // Draw border
        g2d.setColor(Color.WHITE);
        g2d.drawRect(barX, barY, barWidth, barHeight);

        // Draw name
        int fontSize = Math.max(8, 10 * myGuiScale);
        g2d.setFont(new Font("Arial", Font.BOLD, fontSize));
        FontMetrics fm = g2d.getFontMetrics();
        int nameWidth = fm.stringWidth(name);
        int nameX = barX + (barWidth - nameWidth) / 2;
        int nameY = barY - Math.max(2, 3 * myGuiScale);

        // Draw name with outline for visibility
        g2d.setColor(Color.BLACK);
        g2d.drawString(name, nameX + 1, nameY + 1);
        g2d.setColor(Color.WHITE);
        g2d.drawString(name, nameX, nameY);

        // Draw health text
        String healthText = currentHealth + "/" + maxHealth;
        int healthTextWidth = fm.stringWidth(healthText);
        int healthTextX = barX + (barWidth - healthTextWidth) / 2;
        int healthTextY = barY + barHeight + Math.max(10, 12 * myGuiScale);

        g2d.setColor(Color.BLACK);
        g2d.drawString(healthText, healthTextX + 1, healthTextY + 1);
        g2d.setColor(Color.WHITE);
        g2d.drawString(healthText, healthTextX, healthTextY);
    }

    @Override
    public void setVisible(boolean visible) {
        super.setVisible(visible);
        if (myButtonPanel != null) {
            myButtonPanel.setVisible(visible);
        }
        if (visible) {
            myCombatMessageLabel.setText("Combat Started!");
        }
    }

    @Override
    public void removeNotify() {
        super.removeNotify();
        // Clean up listener when overlay is removed
        if (combatMessageListener != null) {
            myLogic.removePropertyChangeListener("combatMessage", combatMessageListener);
        }
    }
}