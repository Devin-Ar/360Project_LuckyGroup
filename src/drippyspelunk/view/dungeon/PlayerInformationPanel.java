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
 * @version 2.0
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

    public PlayerInformationPanel(int theWidth, int theHeight) {
        this(theWidth, theHeight, null);
    }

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

        // Check if we're in combat or exploring
        if (myLogic.isInCombat()) {
            // In combat - use the item through combat logic
            useItemInCombat(selectedItem);
        } else {
            // Outside combat - use the item directly
            useItemOutsideCombat(selectedItem);
        }
    }

    private void useItemInCombat(Consumable item) {
        // Use the item through the combat logic
        myLogic.useInventoryItem(item);
    }

    private void useItemOutsideCombat(Consumable theItem) {
        String itemType = theItem.getClass().getSimpleName();

        if (itemType.equals("HealthPotion") || itemType.equals("Potion")) {
            // Heal the player
            int healAmount = 30; // Default heal amount
            int oldHealth = myLogic.getPlayer().getHealth();
            int maxHealth = myLogic.getPlayer().getMaxHealth();

            if (oldHealth >= maxHealth) {
                System.out.println("Health is already full!");
                return;
            }

            myLogic.getPlayer().heal(healAmount);
            int newHealth = myLogic.getPlayer().getHealth();
            int actualHeal = newHealth - oldHealth;

            System.out.println("Used health potion! Healed for " + actualHeal + " HP.");

            // Remove item from inventory
            myLogic.getInventory().remove(theItem);
            if (myLogic.getCurrentRoom() != null) {
                myLogic.getCurrentRoom().removeObject(theItem);
            }

            // Fire inventory changed event
            myLogic.addPropertyChangeListener("inventoryChanged", this);

        } else if (itemType.equals("Bomb")) {
            System.out.println("Bombs can only be used in combat!");
            return;
        } else {
            System.out.println("Don't know how to use " + itemType + " outside of combat.");
        }

        // Update the display
        updateInventoryDisplay();
    }

    private void updateInventoryDisplay() {
        if (myInventoryGrid != null) {
            myInventoryGrid.repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (myLogic == null) {
            return;
        }

        // Set larger font for main player info
        g.setFont(new Font("Arial", Font.BOLD, 12));
        g.setColor(Color.WHITE);

        int y = 20;
        g.drawString("Player Info", 10, y);
        y += 25;

        if (myLogic.getPlayer() != null) {
            // Show character name in larger text if available
            String characterName = myLogic.getSelectedCharacterName();
            if (characterName != null && !characterName.trim().isEmpty()) {
                g.setFont(new Font("Arial", Font.BOLD, 14)); // Even larger for character name
                g.setColor(Color.CYAN);
                g.drawString(characterName, 10, y);
                y += 20;
            }

            // Use larger font for main stats
            g.setFont(new Font("Arial", Font.BOLD, 12));

            // Show health
            g.setColor(Color.WHITE);
            g.drawString("Health: " + myLogic.getPlayer().getHealth() + "/" +
                    myLogic.getPlayer().getMaxHealth(), 10, y);
            y += 18;

            // Show player level
            int playerLevel = myLogic.getPlayer().getLevel();
            g.drawString("Level: " + playerLevel, 10, y);
            y += 18;

            // Show experience with progress to next level
            int currentExp = myLogic.getPlayer().getExperience();
            int expNeededForNextLevel = playerLevel * 100; // Using the same formula as in Player.checkLevelUp()
            int expToNext = expNeededForNextLevel - currentExp;

            if (expToNext > 0) {
                g.drawString("EXP: " + currentExp + "/" + expNeededForNextLevel, 10, y);
                y += 18;
                g.setFont(new Font("Arial", Font.PLAIN, 10)); // Smaller for the progress text
                g.setColor(Color.LIGHT_GRAY);
                g.drawString("(" + expToNext + " to next level)", 10, y);
                y += 15;
            } else {
                g.drawString("EXP: " + currentExp + " (Ready to level!)", 10, y);
                y += 18;
            }

            y += 5; // Add some spacing before additional stats

            // Show additional player statistics
            g.setFont(new Font("Arial", Font.BOLD, 12));
            g.setColor(Color.WHITE);

            // Attack Speed
            g.drawString("Attack Speed: " + myLogic.getPlayer().getAttackSpeed(), 10, y);
            y += 18;

            // Move Speed
            g.drawString("Move Speed: " + myLogic.getPlayer().getMoveSpeed(), 10, y);
            y += 18;

            // Vision Range
            g.drawString("Vision: " + myLogic.getPlayer().getVisionRange(), 10, y);
            y += 18;

            y += 10; // Add some spacing

            // Show inventory usage instructions (smaller text)
            g.setFont(new Font("Arial", Font.PLAIN, 10));
            if (myLogic.isInCombat()) {
                g.setColor(Color.YELLOW);
                g.drawString("Click items to use in combat", 10, y);
            } else {
                g.setColor(Color.LIGHT_GRAY);
                g.drawString("Click potions to heal", 10, y);
            }
        }

        // Show inventory count
        if (myLogic.getInventory() != null) {
            y += 15;
            g.setFont(new Font("Arial", Font.PLAIN, 10));
            g.setColor(Color.WHITE);
            g.drawString("Items: " + myLogic.getInventory().getSize() + "/" + myLogic.getInventory().getCapacity(), 10, y);
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if ("inventoryChanged".equals(evt.getPropertyName())) {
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