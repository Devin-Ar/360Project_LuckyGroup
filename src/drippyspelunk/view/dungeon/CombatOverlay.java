package drippyspelunk.view.dungeon;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * Combat overlay that appears over the dungeon screen during combat.
 * Shows health bars, combat buttons (except inventory), and combat messages.
 * Inventory is now handled by the PlayerInformationPanel.
 *
 * @author David Norman
 * @author Devin Arroyo
 * @version 1.5
 */
public class CombatOverlay extends JPanel {

    private final int myGuiScale;

    private JButton myBlockButton;
    private JButton myRunButton;

    private JButton myLightAttackButton;
    private JButton myHeavyAttackButton;
    private JButton myHailMaryButton;
    private JButton myClassAttackButton;

    private JLabel myCombatMessageLabel;

    private String myPlayerName = "Player";
    private int myCurrentPlayerHealth = 0;
    private int myMaxPlayerHealth = 1;
    private String myEnemyName = "Enemy";
    private int myCurrentEnemyHealth = 0;
    private int myMaxEnemyHealth = 1;

    // Health bar colors
    private static final Color HEALTH_BAR_BACKGROUND = Color.DARK_GRAY;
    private static final Color PLAYER_HEALTH_COLOR = Color.GREEN;
    private static final Color ENEMY_HEALTH_COLOR = Color.RED;

    // Health bar dimensions (scaled)
    private static final int HEALTH_BAR_WIDTH = 80;
    private static final int HEALTH_BAR_HEIGHT = 8;
    private static final int HEALTH_BAR_OFFSET_Y = -35; // Moved higher above characters

    // Combat positioning constants - these should match DungeonCrawlerLogic
    private static final int COMBAT_PLAYER_X = 170;  // centered under player health bar
    private static final int COMBAT_PLAYER_Y = 160;  // moved down to be under health bar
    private static final int COMBAT_ENEMY_X = 330;   // moved further right to be under Impostor health bar
    private static final int COMBAT_ENEMY_Y = 120;   // moved down to be visible under health bar
    private static final int CHARACTER_WIDTH = 50;   // Update to actual sprite width if different

    public CombatOverlay(final int theGuiScale) {
        myGuiScale = theGuiScale;
        setOpaque(false);
        setLayout(new BorderLayout());

        initializeButtons();
        setupLayout();
    }

    // Public getters for the controller to add listeners
    public JButton getBlockButton() {
        return myBlockButton;
    }

    public JButton getRunButton() {
        return myRunButton;
    }

    public JButton getLightAttackButton() {
        return myLightAttackButton;
    }

    public JButton getHeavyAttackButton() {
        return myHeavyAttackButton;
    }

    public JButton getHailMaryButton() {
        return myHailMaryButton;
    }

    public JButton getClassAttackButton() {
        return myClassAttackButton;
    }

    public void addActionListener(final ActionListener theListener) {
        myBlockButton.addActionListener(theListener);
        myRunButton.addActionListener(theListener);
        myLightAttackButton.addActionListener(theListener);
        myHeavyAttackButton.addActionListener(theListener);
        myHailMaryButton.addActionListener(theListener);
        myClassAttackButton.addActionListener(theListener);
    }

    public void displayMessage(final String theMessage) {
        SwingUtilities.invokeLater(() -> myCombatMessageLabel.setText(theMessage));
    }

    public void setPlayerHealth(final String theName, final int theCurrentHealth, final int theMaxHealth) {
        myPlayerName = theName;
        myCurrentPlayerHealth = theCurrentHealth;
        myMaxPlayerHealth = theMaxHealth;
    }

    public void setEnemyHealth(final String theName, final int theCurrentHealth, final int theMaxHealth) {
        myEnemyName = theName;
        myCurrentEnemyHealth = theCurrentHealth;
        myMaxEnemyHealth = theMaxHealth;
    }

    private void initializeButtons() {
        myBlockButton = new JButton("Block");
        myRunButton = new JButton("Run");

        // Button labels are now hardcoded
        myLightAttackButton = new JButton("Light Attack");
        myHeavyAttackButton = new JButton("Heavy Attack");
        myHailMaryButton = new JButton("Hail Mary");
        myClassAttackButton = new JButton("Class Attack");

        final Dimension buttonSize = new Dimension(90 * myGuiScale, 30 * myGuiScale);
        myBlockButton.setPreferredSize(buttonSize);
        myRunButton.setPreferredSize(buttonSize);
        myLightAttackButton.setPreferredSize(buttonSize);
        myHeavyAttackButton.setPreferredSize(buttonSize);
        myHailMaryButton.setPreferredSize(buttonSize);
        myClassAttackButton.setPreferredSize(buttonSize);

        // Styling the buttons
        styleButton(myBlockButton, new Color(100, 100, 255));
        styleButton(myRunButton, new Color(120, 80, 200));
        styleButton(myLightAttackButton, Color.RED);
        styleButton(myHeavyAttackButton, new Color(200, 50, 50));
        styleButton(myHailMaryButton, new Color(150, 30, 30));
        styleButton(myClassAttackButton, new Color(100, 10, 10));

        myCombatMessageLabel = new JLabel("", SwingConstants.CENTER);
        myCombatMessageLabel.setFont(new Font("Arial", Font.BOLD, 12 * myGuiScale));
        myCombatMessageLabel.setForeground(Color.WHITE);
        myCombatMessageLabel.setBackground(new Color(0, 0, 0, 150));
        myCombatMessageLabel.setOpaque(true);
        myCombatMessageLabel.setBorder(BorderFactory.createEmptyBorder(5 * myGuiScale, 10 * myGuiScale, 5 * myGuiScale, 10 * myGuiScale));
    }

    private void styleButton(final JButton theButton, final Color theColor) {
        theButton.setBackground(theColor);
        theButton.setForeground(Color.WHITE);
        theButton.setFont(new Font("Arial", Font.BOLD, Math.max(1, 10 * myGuiScale)));
        theButton.setBorder(BorderFactory.createRaisedBevelBorder());
        theButton.setFocusPainted(false);
        theButton.setOpaque(true);
    }

    private void setupLayout() {
        // Add combat message at the top
        add(myCombatMessageLabel, BorderLayout.NORTH);

        // Create main panel to hold both attack square and action buttons
        final JPanel mainButtonPanel = new JPanel(new BorderLayout(10 * myGuiScale, 5 * myGuiScale));
        mainButtonPanel.setOpaque(false);

        // Create 2x2 grid for the 4 attack buttons (square formation)
        final JPanel attackSquarePanel = new JPanel(new GridLayout(2, 2, 5 * myGuiScale, 5 * myGuiScale));
        attackSquarePanel.setOpaque(false);

        // Add attacks in square formation
        // Top row: Light Attack, Heavy Attack
        attackSquarePanel.add(myLightAttackButton);
        attackSquarePanel.add(myHeavyAttackButton);

        // Bottom row: Hail Mary, Class Attack
        attackSquarePanel.add(myHailMaryButton);
        attackSquarePanel.add(myClassAttackButton);

        // Create panel for Block and Run buttons (grouped together)
        final JPanel actionPanel = new JPanel(new GridLayout(2, 1, 5 * myGuiScale, 8 * myGuiScale));
        actionPanel.setOpaque(false);

        actionPanel.add(myBlockButton);
        actionPanel.add(myRunButton);

        // Add both panels to main panel
        mainButtonPanel.add(attackSquarePanel, BorderLayout.CENTER);
        mainButtonPanel.add(actionPanel, BorderLayout.EAST);

        add(mainButtonPanel, BorderLayout.SOUTH);
    }

    @Override
    protected void paintComponent(final Graphics theGraphics) {
        super.paintComponent(theGraphics);
        Graphics2D g2d = (Graphics2D) theGraphics.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(new Color(0, 0, 0, 30));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        drawHealthBars(g2d);
        g2d.dispose();
    }

    private void drawHealthBars(final Graphics2D theGraphics) {

        // Draw player health bar using local data
        int playerRenderX = (COMBAT_PLAYER_X - CHARACTER_WIDTH / 2) * myGuiScale;
        int playerRenderY = COMBAT_PLAYER_Y * myGuiScale;
        drawHealthBar(theGraphics, playerRenderX, playerRenderY + HEALTH_BAR_OFFSET_Y * myGuiScale,
                myCurrentPlayerHealth, myMaxPlayerHealth, PLAYER_HEALTH_COLOR, myPlayerName);

        // Draw enemy health bar using local data
        int enemyRenderX = (COMBAT_ENEMY_X - CHARACTER_WIDTH / 2) * myGuiScale + (CHARACTER_WIDTH * myGuiScale) / 2;
        int enemyRenderY = COMBAT_ENEMY_Y * myGuiScale;
        drawHealthBar(theGraphics, enemyRenderX, enemyRenderY + HEALTH_BAR_OFFSET_Y * myGuiScale,
                myCurrentEnemyHealth, myMaxEnemyHealth, ENEMY_HEALTH_COLOR, myEnemyName);
    }

    private void drawHealthBar(final Graphics2D theGraphics, final int theX, final int theY, final int theCurrentHealth, final int theMaxHealth,
                               final Color theHealthColor, final String theName) {
        int barWidth = HEALTH_BAR_WIDTH * myGuiScale;
        int barHeight = HEALTH_BAR_HEIGHT * myGuiScale;

        // Center the health bar above the character
        int barX = theX - barWidth / 2;
        int barY = theY;

        // Draw background
        theGraphics.setColor(HEALTH_BAR_BACKGROUND);
        theGraphics.fillRect(barX, barY, barWidth, barHeight);

        // Draw health
        if (theMaxHealth > 0) {
            int healthWidth = (int) ((double) theCurrentHealth / theMaxHealth * barWidth);
            theGraphics.setColor(theHealthColor);
            theGraphics.fillRect(barX, barY, healthWidth, barHeight);
        }

        // Draw border
        theGraphics.setColor(Color.WHITE);
        theGraphics.drawRect(barX, barY, barWidth, barHeight);

        // Draw name
        int fontSize = Math.max(8, 10 * myGuiScale);
        theGraphics.setFont(new Font("Arial", Font.BOLD, fontSize));
        FontMetrics fm = theGraphics.getFontMetrics();
        int nameWidth = fm.stringWidth(theName);
        int nameX = barX + (barWidth - nameWidth) / 2;
        int nameY = barY - Math.max(2, 3 * myGuiScale);

        // Draw name with outline for visibility
        theGraphics.setColor(Color.BLACK);
        theGraphics.drawString(theName, nameX + 1, nameY + 1);
        theGraphics.setColor(Color.WHITE);
        theGraphics.drawString(theName, nameX, nameY);

        // Draw health text
        String healthText = theCurrentHealth + "/" + theMaxHealth;
        int healthTextWidth = fm.stringWidth(healthText);
        int healthTextX = barX + (barWidth - healthTextWidth) / 2;
        int healthTextY = barY + barHeight + Math.max(10, 12 * myGuiScale);

        theGraphics.setColor(Color.BLACK);
        theGraphics.drawString(healthText, healthTextX + 1, healthTextY + 1);
        theGraphics.setColor(Color.WHITE);
        theGraphics.drawString(healthText, healthTextX, healthTextY);
    }
}