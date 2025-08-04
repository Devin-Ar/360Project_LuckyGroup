package drippyspelunk.view.combat;

import drippyspelunk.model.dungeon.entity.Inventory;
import drippyspelunk.model.dungeon.entity.asset.Consumable;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Dialog for displaying and using inventory items during combat.
 * Shows items in a horizontal layout.
 *
 * @author David Norman
 * @version 1.0
 */
public class CombatInventoryDialog extends JDialog {

    private final Inventory<Consumable> myInventory;
    private final int myGuiScale;
    private Consumable mySelectedItem = null;
    private static final int SLOT_SIZE = 64;
    private static final int SLOT_SPACING = 8;

    public CombatInventoryDialog(JFrame theParent, Inventory<Consumable> theInventory, int theGuiScale) {
        super(theParent, "Select Item to Use", true);
        this.myInventory = theInventory;
        this.myGuiScale = theGuiScale;
        initializeDialog();
    }

    private void initializeDialog() {
        setLayout(new BorderLayout());

        // Title
        JLabel titleLabel = new JLabel("Select Item to Use", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14 * myGuiScale));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10 * myGuiScale, 10 * myGuiScale, 10 * myGuiScale, 10 * myGuiScale));
        add(titleLabel, BorderLayout.NORTH);

        // Inventory panel - horizontal layout
        JPanel inventoryPanel = createHorizontalInventoryPanel();
        add(inventoryPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton closeButton = new JButton("Cancel");
        styleButton(closeButton, Color.GRAY);
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(getParent());
        setResizable(false);
    }

    private JPanel createHorizontalInventoryPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, SLOT_SPACING * myGuiScale, 10 * myGuiScale));
        panel.setBorder(BorderFactory.createEmptyBorder(10 * myGuiScale, 10 * myGuiScale, 10 * myGuiScale, 10 * myGuiScale));
        panel.setBackground(new Color(40, 40, 40));

        // Get items from inventory using reflection
        List<Consumable> items = getInventoryItems();

        // Create up to 9 slots in a horizontal line
        for (int i = 0; i < 9; i++) {
            if (i < items.size()) {
                Consumable item = items.get(i);
                JButton itemButton = createItemButton(item, i + 1);
                panel.add(itemButton);
            } else {
                // Empty slot
                JPanel emptySlot = createEmptySlot(i + 1);
                panel.add(emptySlot);
            }
        }

        return panel;
    }

    private JButton createItemButton(Consumable theItem, int theSlotNumber) {
        JButton button = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Determine item type and appearance
                String itemType = theItem.getClass().getSimpleName();
                Color itemColor;
                String itemName;

                switch (itemType) {
                    case "HealthPotion":
                    case "Potion":
                        itemColor = new Color(255, 100, 100);
                        itemName = "Health Potion";
                        break;
                    case "Bomb":
                        itemColor = new Color(100, 100, 100);
                        itemName = "Bomb";
                        break;
                    default:
                        itemColor = new Color(150, 150, 150);
                        itemName = itemType;
                        break;
                }

                // Fill background
                g2d.setColor(itemColor);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                // Draw border
                g2d.setColor(Color.WHITE);
                g2d.setStroke(new BasicStroke(2 * myGuiScale));
                g2d.drawRect(1, 1, getWidth() - 3, getHeight() - 3);

                // Draw item name (with line break if it has a space)
                g2d.setFont(new Font("Arial", Font.BOLD, 12 * myGuiScale));
                g2d.setColor(Color.WHITE);
                FontMetrics fm = g2d.getFontMetrics();

                String[] words = itemName.split(" ", 2); // max 2 lines
                if (words.length == 2) {
                    // Two lines
                    int yOffset = (getHeight() - fm.getHeight() * 2) / 2 + fm.getAscent();
                    int line1Width = fm.stringWidth(words[0]);
                    int line2Width = fm.stringWidth(words[1]);
                    g2d.drawString(words[0], (getWidth() - line1Width) / 2, yOffset);
                    g2d.drawString(words[1], (getWidth() - line2Width) / 2, yOffset + fm.getHeight());
                } else {
                    // One line
                    int textWidth = fm.stringWidth(itemName);
                    int textX = (getWidth() - textWidth) / 2;
                    int textY = (getHeight() + fm.getAscent()) / 2 - fm.getDescent();
                    g2d.drawString(itemName, textX, textY);
                }

                // Draw slot number
                g2d.setFont(new Font("Arial", Font.BOLD, 8 * myGuiScale));
                g2d.drawString(String.valueOf(theSlotNumber), 3 * myGuiScale, 12 * myGuiScale);
            }
        };

        button.setPreferredSize(new Dimension(SLOT_SIZE * myGuiScale, SLOT_SIZE * myGuiScale));
        button.setBackground(new Color(60, 60, 60));
        button.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
        button.setFocusPainted(false);

        button.addActionListener(e -> {
            mySelectedItem = theItem;
            dispose();
        });

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 2));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
            }
        });

        return button;
    }

    private JPanel createEmptySlot(int slotNumber) {
        JPanel emptySlot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;

                // Draw slot number
                g2d.setColor(Color.GRAY);
                g2d.setFont(new Font("Arial", Font.BOLD, 8 * myGuiScale));
                g2d.drawString(String.valueOf(slotNumber), 3 * myGuiScale, 12 * myGuiScale);

                // Draw "Empty" text
                g2d.setFont(new Font("Arial", Font.PLAIN, 10 * myGuiScale));
                FontMetrics fm = g2d.getFontMetrics();
                String emptyText = "Empty";
                int textX = (getWidth() - fm.stringWidth(emptyText)) / 2;
                int textY = (getHeight() + fm.getAscent()) / 2 - fm.getDescent() / 2;
                g2d.drawString(emptyText, textX, textY);
            }
        };

        emptySlot.setPreferredSize(new Dimension(SLOT_SIZE * myGuiScale, SLOT_SIZE * myGuiScale));
        emptySlot.setBackground(new Color(50, 50, 50));
        emptySlot.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));

        return emptySlot;
    }

    @SuppressWarnings("unchecked")
    private List<Consumable> getInventoryItems() {
        try {
            // Use reflection to access the private myItems field
            Field itemsField = myInventory.getClass().getDeclaredField("myItems");
            itemsField.setAccessible(true);
            return (List<Consumable>) itemsField.get(myInventory);
        } catch (Exception e) {
            System.err.println("Error accessing inventory items: " + e.getMessage());
            return List.of();
        }
    }

    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12 * myGuiScale));
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setPreferredSize(new Dimension(80 * myGuiScale, 30 * myGuiScale));
    }

    public Consumable showAndGetSelectedItem() {
        setVisible(true);
        return mySelectedItem;
    }
}