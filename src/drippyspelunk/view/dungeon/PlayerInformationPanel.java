package drippyspelunk.view.dungeon;

import drippyspelunk.model.dungeon.DungeonCrawlerLogic;
import drippyspelunk.model.dungeon.entity.Inventory;
import drippyspelunk.model.dungeon.entity.asset.Consumable;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;

/**
 * Player information panel that shows player stats, combat status, and inventory grid.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 2.3
 */
public class PlayerInformationPanel extends JPanel implements PropertyChangeListener {

    private final DungeonCrawlerLogic myLogic;
    private JPanel myInventoryGrid;
    private static final int INVENTORY_COLS = 3;
    private static final int INVENTORY_ROWS = 3;
    private static final int SLOT_SIZE = 32;
    private static final Color SLOT_BACKGROUND = Color.DARK_GRAY;
    private static final Color SLOT_BORDER = Color.GRAY;
    private static final Color SLOT_SELECTED = Color.YELLOW;

    public PlayerInformationPanel(int theWidth, int theHeight, DungeonCrawlerLogic theLogic) {
        myLogic = theLogic;
        setPreferredSize(new Dimension(theWidth, theHeight));
        setBackground(Color.ORANGE.darker());
        setLayout(new BorderLayout());

        if (myLogic != null) {
            myLogic.addPropertyChangeListener("inventoryChanged", this);
            setupInventoryGrid();
        }
    }

    private void setupInventoryGrid() {
        myInventoryGrid = new JPanel();
        myInventoryGrid.setLayout(new GridLayout(INVENTORY_ROWS, INVENTORY_COLS, 2, 2));
        myInventoryGrid.setBackground(Color.ORANGE.darker());
        myInventoryGrid.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.WHITE, 1),
                "Inventory",
                0,
                0,
                new Font("Arial", Font.BOLD, 10),
                Color.WHITE
        ));

        // Create inventory slots
        for (int i = 0; i < INVENTORY_ROWS * INVENTORY_COLS; i++) {
            JPanel slot = createInventorySlot(i);
            myInventoryGrid.add(slot);
        }

        add(myInventoryGrid, BorderLayout.SOUTH);
        updateInventoryDisplay();
    }

    private JPanel createInventorySlot(final int theSlotIndex) {
        JPanel slot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                if (myLogic != null && myLogic.getInventory() != null) {
                    Inventory<Consumable> inventory = myLogic.getInventory();
                    List<Consumable> items = inventory.getItems();

                    if (theSlotIndex < items.size()) {
                        Consumable item = items.get(theSlotIndex);
                        drawItem(g, item);
                    }
                }
            }
        };

        slot.setPreferredSize(new Dimension(SLOT_SIZE, SLOT_SIZE));
        slot.setBackground(SLOT_BACKGROUND);
        slot.setBorder(BorderFactory.createLineBorder(SLOT_BORDER, 1));

        // Add click functionality for both combat and exploration
        slot.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent theEvent) {
                if (myLogic != null && myLogic.getInventory() != null) {
                    List<Consumable> items = myLogic.getInventory().getItems();
                    if (theSlotIndex < items.size()) {
                        // Provide visual feedback
                        slot.setBackground(Color.YELLOW);
                        Timer timer = new Timer(150, evt -> {
                            slot.setBackground(SLOT_BACKGROUND);
                            slot.repaint();
                        });
                        timer.setRepeats(false);
                        timer.start();

                        // Use the item
                        useInventoryItem(theSlotIndex);
                    } else {
                        System.out.println("No item in slot " + (theSlotIndex + 1));
                    }
                }
            }

            @Override
            public void mouseEntered(MouseEvent theEvent) {
                if (myLogic != null && myLogic.getInventory() != null) {
                    List<Consumable> items = myLogic.getInventory().getItems();
                    if (theSlotIndex < items.size()) {
                        slot.setBorder(BorderFactory.createLineBorder(SLOT_SELECTED, 2));

                        // Show tooltip with item information
                        Consumable item = items.get(theSlotIndex);
                        String tooltip = getItemTooltip(item);
                        slot.setToolTipText(tooltip);
                    }
                }
            }

            @Override
            public void mouseExited(MouseEvent theEvent) {
                slot.setBorder(BorderFactory.createLineBorder(SLOT_BORDER, 1));
                slot.setToolTipText(null);
            }
        });

        return slot;
    }

    /**
     * Creates a tooltip text for the given item
     */
    private String getItemTooltip(Consumable theItem) {
        String itemType = theItem.getClass().getSimpleName();
        switch (itemType) {
            case "HealthPotion":
            case "Potion":
                if (myLogic.isInCombat()) {
                    return "Health Potion - Click to heal during your turn";
                } else {
                    return "Health Potion - Click to heal (restores 30 HP)";
                }
            case "Bomb":
                if (myLogic.isInCombat()) {
                    return "Bomb - Click to deal 50 damage to enemy";
                } else {
                    return "Bomb - Can only be used in combat";
                }
            default:
                return itemType + " - Click to use";
        }
    }

    private void drawItem(Graphics g, Consumable theItem) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        String itemType = theItem.getClass().getSimpleName();
        Color itemColor = getItemColor(itemType);

        // Draw item representation (simple colored circle/rectangle)
        g2d.setColor(itemColor);
        g2d.fillOval(4, 4, SLOT_SIZE - 8, SLOT_SIZE - 8);

        // Draw item border
        g2d.setColor(itemColor.brighter());
        g2d.drawOval(4, 4, SLOT_SIZE - 8, SLOT_SIZE - 8);

        // Draw item abbreviation
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 8));
        FontMetrics fm = g2d.getFontMetrics();
        String abbrev = getItemAbbreviation(itemType);
        int textWidth = fm.stringWidth(abbrev);
        int textHeight = fm.getHeight();
        int textX = (SLOT_SIZE - textWidth) / 2;
        int textY = (SLOT_SIZE + textHeight / 2) / 2;

        // Draw text with outline for visibility
        g2d.setColor(Color.BLACK);
        g2d.drawString(abbrev, textX + 1, textY + 1);
        g2d.setColor(Color.WHITE);
        g2d.drawString(abbrev, textX, textY);

        g2d.dispose();
    }

    private Color getItemColor(String theItemType) {
        switch (theItemType) {
            case "HealthPotion":
            case "Potion":
                return Color.RED;
            case "SpeedPotion":
                return Color.CYAN;
            case "MysteryPotion":
                return Color.GRAY;
            case "PoisonPotion":
                return Color.GREEN;
            case "Bomb":
                return Color.BLACK;
            default:
                return Color.BLUE;
        }
    }

    private String getItemAbbreviation(String theItemType) {
        switch (theItemType) {
            case "HealthPotion":
            case "Potion":
                return "HP";
            case "SpeedPotion":
                return "SPD";
            case "MysteryPotion":
                return "MYS";
            case "PoisonPotion":
                return "P";
            case "Bomb":
                return "B";
            default:
                return "?";
        }
    }

    private void useInventoryItem(int theSlotIndex) {
        if (myLogic == null) {
            return;
        }

        Inventory<Consumable> inventory = myLogic.getInventory();
        if (inventory == null || inventory.isEmpty()) {
            System.out.println("Inventory is empty!");
            return;
        }

        List<Consumable> items = inventory.getItems();
        if (theSlotIndex >= items.size()) {
            System.out.println("No item in that slot!");
            return;
        }

        Consumable selectedItem = items.get(theSlotIndex);

        myLogic.useInventoryItem(selectedItem);
    }

    private void updateInventoryDisplay() {
        if (myInventoryGrid != null) {
            myInventoryGrid.repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics theGraphics) {
        super.paintComponent(theGraphics);

        if (myLogic == null) {
            return;
        }

        // Set larger font for main player info
        theGraphics.setFont(new Font("Arial", Font.BOLD, 12));
        theGraphics.setColor(Color.WHITE);

        int y = 20;
        theGraphics.drawString("Player Info", 10, y);
        y += 25;

        if (myLogic.getPlayer() != null) {
            // Show character name in larger text if available
            String characterName = myLogic.getSelectedCharacterName();
            if (characterName != null && !characterName.trim().isEmpty()) {
                theGraphics.setFont(new Font("Arial", Font.BOLD, 14)); // Even larger for character name
                theGraphics.setColor(Color.CYAN);
                theGraphics.drawString(characterName, 10, y);
                y += 20;
            }

            // Use larger font for main stats
            theGraphics.setFont(new Font("Arial", Font.BOLD, 12));

            // Show health
            theGraphics.setColor(Color.WHITE);
            theGraphics.drawString("Health: " + myLogic.getPlayer().getHealth() + "/" +
                    myLogic.getPlayer().getMaxHealth(), 10, y);
            y += 18;

            // Draw health bar
            drawHealthBar(theGraphics, 10, y, myLogic.getPlayer().getHealth(), myLogic.getPlayer().getMaxHealth());
            y += 20; // Extra space for the health bar

            // Show player level
            int playerLevel = myLogic.getPlayer().getLevel();
            theGraphics.drawString("Level: " + playerLevel, 10, y);
            y += 18;

            // Show experience with progress to next level
            int currentExp = myLogic.getPlayer().getExperience();
            int expNeededForNextLevel = playerLevel * 100; // Using the same formula as in Player.checkLevelUp()
            int expToNext = expNeededForNextLevel - currentExp;

            if (expToNext > 0) {
                theGraphics.drawString("EXP: " + currentExp + "/" + expNeededForNextLevel, 10, y);
                y += 18;
                theGraphics.setFont(new Font("Arial", Font.PLAIN, 10)); // Smaller for the progress text
                theGraphics.setColor(Color.LIGHT_GRAY);
                theGraphics.drawString("(" + expToNext + " to next level)", 10, y);
                y += 15;
            } else {
                theGraphics.drawString("EXP: " + currentExp + " (Ready to level!)", 10, y);
                y += 18;
            }

            y += 5; // Add some spacing before additional stats

            // Show additional player statistics
            theGraphics.setFont(new Font("Arial", Font.BOLD, 12));
            theGraphics.setColor(Color.WHITE);

            // Attack Speed
            theGraphics.drawString("Attack Speed: " + myLogic.getPlayer().getAttackSpeed(), 10, y);
            y += 18;

            // Move Speed
            theGraphics.drawString("Move Speed: " + myLogic.getPlayer().getMoveSpeed(), 10, y);
            y += 18;

            // Vision Range
            theGraphics.drawString("Vision: " + myLogic.getPlayer().getVisionRange(), 10, y);
            y += 18;

            y += 10; // Add some spacing

            // Show inventory usage instructions (smaller text)
            theGraphics.setFont(new Font("Arial", Font.PLAIN, 10));
            if (myLogic.isInCombat()) {
                theGraphics.setColor(Color.YELLOW);
                theGraphics.drawString("Click items to use in combat", 10, y);
            } else {
                theGraphics.setColor(Color.LIGHT_GRAY);
                theGraphics.drawString("Click potions to heal", 10, y);
            }
        }

        // Show inventory count
        if (myLogic.getInventory() != null) {
            y += 15;
            theGraphics.setFont(new Font("Arial", Font.PLAIN, 10));
            theGraphics.setColor(Color.WHITE);
            theGraphics.drawString("Items: " + myLogic.getInventory().getSize() + "/" + myLogic.getInventory().getCapacity(), 10, y);
        }
    }

    /**
     * Draws a visual health bar
     */
    private void drawHealthBar(Graphics theGraphics, int theX, int theY, int theCurrentHealth, int theMaxHealth) {
        int barWidth = 120; // Width of the health bar
        int barHeight = 8;  // Height of the health bar

        // Draw background (empty health)
        theGraphics.setColor(Color.DARK_GRAY);
        theGraphics.fillRect(theX, theY, barWidth, barHeight);

        // Draw current health
        if (theMaxHealth > 0) {
            int healthWidth = (int) ((double) theCurrentHealth / theMaxHealth * barWidth);

            // Choose color based on health percentage
            double healthPercent = (double) theCurrentHealth / theMaxHealth;
            if (healthPercent > 0.6) {
                theGraphics.setColor(Color.GREEN);
            } else if (healthPercent > 0.3) {
                theGraphics.setColor(Color.YELLOW);
            } else {
                theGraphics.setColor(Color.RED);
            }

            theGraphics.fillRect(theX, theY, healthWidth, barHeight);
        }

        // Draw border
        theGraphics.setColor(Color.WHITE);
        theGraphics.drawRect(theX, theY, barWidth, barHeight);
    }

    @Override
    public void propertyChange(PropertyChangeEvent theEvent) {
        if ("inventoryChanged".equals(theEvent.getPropertyName())) {
            SwingUtilities.invokeLater(this::updateInventoryDisplay);
        }
    }

    @Override
    public void removeNotify() {
        super.removeNotify();
        if (myLogic != null) {
            myLogic.removePropertyChangeListener("inventoryChanged", this);
        }
    }
}