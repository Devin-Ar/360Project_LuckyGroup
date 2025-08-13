package drippyspelunk.view.dungeon;

import drippyspelunk.controller.input.DungeonCrawlerController;
import drippyspelunk.controller.sprite.SpriteManager;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic;
import drippyspelunk.model.dungeon.entity.asset.Bomb;
import drippyspelunk.model.dungeon.entity.asset.Consumable;
import drippyspelunk.model.dungeon.entity.asset.HealthPotion;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Player information panel that shows player stats, combat status, and inventory grid.
 * In a pure MVC pattern, this View now directly interacts with the Controller.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @author Gemini
 * @author Mark Malyshev
 * @version 2.7
 */
public class PlayerInformationPanel extends JPanel {

    private final DungeonCrawlerLogic myModel;
    private final DungeonCrawlerController myController;

    private JPanel myInventoryGrid;
    private static final int INVENTORY_COLS = 3;
    private static final int INVENTORY_ROWS = 3;
    private static final int SLOT_SIZE = 32;
    private final int myGuiScale;

    private static final Color SLOT_BACKGROUND = Color.DARK_GRAY;
    private static final Color SLOT_BORDER = Color.GRAY;
    private static final Color SLOT_SELECTED = Color.YELLOW;
    private static final int CONSUMABLE_SPRITE_SIZE = 16;


    public PlayerInformationPanel(int theWidth, int theHeight, DungeonCrawlerLogic theDungeonLogic, DungeonCrawlerController theController, int theGuiScale) {
        this.myGuiScale = theGuiScale;
        System.out.println("the GUI scale is " + this.myGuiScale);
        this.myModel = theDungeonLogic;
        this.myController = theController;
        setPreferredSize(new Dimension(theWidth, theHeight));
        setBackground(Color.ORANGE.darker());
        setLayout(new BorderLayout());

        setupInventoryGrid();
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
    }

    private JPanel createInventorySlot(final int theSlotIndex) {
        JPanel slot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                List<Consumable> items = myModel.getInventory().getItems();
                if (theSlotIndex < items.size()) {
                    Consumable item = items.get(theSlotIndex);

                    drawItem(g, item);
                }
            }
        };

        slot.setPreferredSize(new Dimension(SLOT_SIZE, SLOT_SIZE));
        slot.setBackground(SLOT_BACKGROUND);
        slot.setBorder(BorderFactory.createLineBorder(SLOT_BORDER, 1));

        slot.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent theEvent) {
                if (theSlotIndex < myModel.getInventory().getItems().size()) {
                    // Provide visual feedback
                    slot.setBackground(Color.YELLOW);
                    Timer timer = new Timer(150, evt -> {
                        slot.setBackground(SLOT_BACKGROUND);
                    });
                    timer.setRepeats(false);
                    timer.start();

                    // Delegate the user action directly to the Controller
                    myController.handleInventoryItemClick(theSlotIndex);
                } else {
                    System.out.println("No item in slot " + (theSlotIndex + 1));
                }
            }

            @Override
            public void mouseEntered(MouseEvent theEvent) {
                List<Consumable> items = myModel.getInventory().getItems();
                if (theSlotIndex < items.size()) {
                    slot.setBorder(BorderFactory.createLineBorder(SLOT_SELECTED, 2));

                    // Get tooltip from a helper method within the View.
                    Consumable item = items.get(theSlotIndex);
                    String tooltip = getItemTooltip(item);
                    slot.setToolTipText(tooltip);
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

    private void drawItem(Graphics g, Consumable theItem) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        renderConsumableSprite(g2d, 4, 4, theItem.getName());

    }


    // New helper methods to replace the PlayerInformationLogic class
    private String getItemTooltip(Consumable theItem) {
        if (theItem instanceof HealthPotion) {
            if (myModel.isInCombat()) {
                return "Health Potion - Click to heal during your turn";
            } else {
                return "Health Potion - Click to heal (restores 30 HP)";
            }
        } else if (theItem instanceof Bomb) {
            if (myModel.isInCombat()) {
                return "Bomb - Click to deal 50 damage to enemy";
            } else {
                return "Bomb - Can only be used in combat";
            }
        }
        return theItem.getClass().getSimpleName() + " - Click to use";
    }

    private Color getItemColor(Consumable theItem) {
        if (theItem instanceof HealthPotion) {
            return Color.RED;
        } else if (theItem instanceof Bomb) {
            return Color.BLACK;
        }
        return Color.BLUE; // Default color
    }

    private String getItemAbbreviation(Consumable theItem) {
        if (theItem instanceof HealthPotion) {
            return "HP";
        } else if (theItem instanceof Bomb) {
            return "B";
        }
        return "?"; // Default abbreviation
    }


    @Override
    protected void paintComponent(Graphics theGraphics) {
        super.paintComponent(theGraphics);
        if (myModel.getPlayer() == null) {
            return;
        }

        theGraphics.setFont(new Font("Arial", Font.BOLD, 12));
        theGraphics.setColor(Color.WHITE);

        int y = 20;
        theGraphics.drawString("Player Info", 10, y);
        y += 25;

        // Show character name
        String characterName = myModel.getSelectedCharacterName();
        if (characterName != null && !characterName.trim().isEmpty()) {
            theGraphics.setFont(new Font("Arial", Font.BOLD, 14));
            theGraphics.setColor(Color.CYAN);
            theGraphics.drawString(characterName, 10, y);
            y += 20;
        }

        theGraphics.setFont(new Font("Arial", Font.BOLD, 12));

        // Show health
        int currentHealth = myModel.getPlayer().getHealth();
        int maxHealth = myModel.getPlayer().getMaxHealth();
        theGraphics.setColor(Color.WHITE);
        theGraphics.drawString("Health: " + currentHealth + "/" + maxHealth, 10, y);
        y += 18;
        drawHealthBar(theGraphics, 10, y, currentHealth, maxHealth);
        y += 20;

        // Show player level
        int playerLevel = myModel.getPlayer().getLevel();
        theGraphics.drawString("Level: " + playerLevel, 10, y);
        y += 18;

        // Show experience
        int currentExp = myModel.getPlayer().getExperience();
        int expNeededForNextLevel = playerLevel * 100;
        int expToNext = expNeededForNextLevel - currentExp;

        if (expToNext > 0) {
            theGraphics.drawString("EXP: " + currentExp + "/" + expNeededForNextLevel, 10, y);
            y += 18;
            theGraphics.setFont(new Font("Arial", Font.PLAIN, 10));
            theGraphics.setColor(Color.LIGHT_GRAY);
            theGraphics.drawString("(" + expToNext + " to next level)", 10, y);
            y += 15;
        } else {
            theGraphics.drawString("EXP: " + currentExp + " (Ready to level!)", 10, y);
            y += 18;
        }

        y += 5;
        theGraphics.setFont(new Font("Arial", Font.BOLD, 12));
        theGraphics.setColor(Color.WHITE);

        // Show additional player statistics
        theGraphics.drawString("Attack Speed: " + myModel.getPlayer().getAttackSpeed(), 10, y);
        y += 18;
        theGraphics.drawString("Move Speed: " + myModel.getPlayer().getMoveSpeed(), 10, y);
        y += 18;
        theGraphics.drawString("Vision: " + myModel.getPlayer().getVisionRange(), 10, y);
        y += 18;
        y += 10;

        // Show inventory instructions
        theGraphics.setFont(new Font("Arial", Font.PLAIN, 10));
        if (myModel.isInCombat()) {
            theGraphics.setColor(Color.YELLOW);
            theGraphics.drawString("Click items to use in combat", 10, y);
        } else {
            theGraphics.setColor(Color.LIGHT_GRAY);
            theGraphics.drawString("Click potions to heal", 10, y);
        }

        // Show inventory count
        y += 15;
        theGraphics.setFont(new Font("Arial", Font.PLAIN, 10));
        theGraphics.setColor(Color.WHITE);
        theGraphics.drawString("Items: " + myModel.getInventory().getSize() + "/" + myModel.getInventory().getCapacity(), 10, y);
    }

    private void drawHealthBar(Graphics theGraphics, int theX, int theY, int theCurrentHealth, int theMaxHealth) {
        int barWidth = 120;
        int barHeight = 8;
        theGraphics.setColor(Color.DARK_GRAY);
        theGraphics.fillRect(theX, theY, barWidth, barHeight);

        if (theMaxHealth > 0) {
            int healthWidth = (int) ((double) theCurrentHealth / theMaxHealth * barWidth);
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

        theGraphics.setColor(Color.WHITE);
        theGraphics.drawRect(theX, theY, barWidth, barHeight);
    }

    private void renderMatchingSprite(final Graphics2D theGraphics,
                                      final int theRenderX,
                                      final int theRenderY,
                                      final int theRenderWidth,
                                      final int theRenderHeight,
                                      final String theSpriteIdentifier) {
        if (theSpriteIdentifier != null) {
            final ImageIcon spriteIcon = SpriteManager.getSprite(theSpriteIdentifier);
            if (spriteIcon != null) {
                final Image spriteImage = spriteIcon.getImage();
                theGraphics.drawImage(spriteImage, theRenderX, theRenderY, theRenderWidth, theRenderHeight, this);
            } else {
                theGraphics.setColor(Color.PINK.darker());
                theGraphics.fillRect(theRenderX, theRenderY, theRenderWidth, theRenderHeight);
            }
        } else {
            theGraphics.setColor(Color.MAGENTA.darker());
            theGraphics.fillRect(theRenderX, theRenderY, theRenderWidth, theRenderHeight);
        }
    }

    private void renderConsumableSprite(final Graphics2D theGraphics, final int theRenderX, final int theRenderY, final String theSpriteIdentifier) {
        renderMatchingSprite(theGraphics, theRenderX, theRenderY, CONSUMABLE_SPRITE_SIZE * myGuiScale, CONSUMABLE_SPRITE_SIZE * myGuiScale, theSpriteIdentifier);
    }

}