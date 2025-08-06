package drippyspelunk.view.character;

import drippyspelunk.model.database.Character;
import drippyspelunk.model.database.DatabaseManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Dialog for selecting player character class from database options.
 * Occurs right after the start game selection.
 *
 * @author David Norman
 * @version 1.0
 */
public class CharacterSelectionDialog extends JDialog {

    private Character selectedCharacter;
    private boolean selectionMade = false;
    private final List<Character> availableCharacters;

    public CharacterSelectionDialog(Window parent) {
        super(parent, "Choose Your Character", ModalityType.APPLICATION_MODAL);

        // Load available player characters from database
        DatabaseManager dbManager = DatabaseManager.getInstance();
        availableCharacters = dbManager.getCharactersByType(Character.CharacterType.PLAYER);

        if (availableCharacters.isEmpty()) {
            JOptionPane.showMessageDialog(parent,
                    "No player characters found in database!\nUsing default character.",
                    "Database Error", JOptionPane.WARNING_MESSAGE);
            dispose();
            return;
        }

        initializeComponents();
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        pack();
        setLocationRelativeTo(parent);
    }

    private void initializeComponents() {
        setLayout(new BorderLayout());

        // Title panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(45, 45, 45));
        JLabel titleLabel = new JLabel("SELECT YOUR CHARACTER CLASS");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        // Character selection panel
        JPanel characterPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        characterPanel.setBackground(new Color(60, 60, 60));
        characterPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        for (Character character : availableCharacters) {
            JPanel charCard = createCharacterCard(character);
            characterPanel.add(charCard);
        }

        add(characterPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(new Color(45, 45, 45));

        JButton randomButton = new JButton("Random Character");
        randomButton.setFont(new Font("Arial", Font.BOLD, 14));
        randomButton.addActionListener(e -> selectRandomCharacter());

        buttonPanel.add(randomButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createCharacterCard(Character character) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(80, 80, 80));
        card.setBorder(BorderFactory.createRaisedBevelBorder());
        card.setPreferredSize(new Dimension(200, 150));

        // Character name and class
        JPanel headerPanel = new JPanel(new GridLayout(2, 1));
        headerPanel.setBackground(new Color(80, 80, 80));

        JLabel nameLabel = new JLabel(character.getName(), SwingConstants.CENTER);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 16));
        nameLabel.setForeground(Color.WHITE);

        JLabel classLabel = new JLabel("(" + character.getCharacterClass() + ")", SwingConstants.CENTER);
        classLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        classLabel.setForeground(Color.LIGHT_GRAY);

        headerPanel.add(nameLabel);
        headerPanel.add(classLabel);
        card.add(headerPanel, BorderLayout.NORTH);

        // Character stats
        JPanel statsPanel = new JPanel(new GridLayout(5, 1));
        statsPanel.setBackground(new Color(80, 80, 80));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        addStatLabel(statsPanel, "Health: " + character.getBaseHP());
        addStatLabel(statsPanel, "Damage: " + character.getBaseMinDamage() + "-" + character.getBaseMaxDamage());
        addStatLabel(statsPanel, "Speed: " + character.getMoveSpeed());
        addStatLabel(statsPanel, "Hit Rate: " + (int)(character.getBaseChanceToHit() * 100) + "%");
        addStatLabel(statsPanel, "Vision: " + character.getVisionStat());

        card.add(statsPanel, BorderLayout.CENTER);

        // Select button
        JButton selectButton = new JButton("SELECT");
        selectButton.setFont(new Font("Arial", Font.BOLD, 12));
        selectButton.setBackground(new Color(100, 150, 100));
        selectButton.setForeground(Color.WHITE);
        selectButton.addActionListener(e -> selectCharacter(character));

        card.add(selectButton, BorderLayout.SOUTH);

        // Add hover effect
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                card.setBackground(new Color(100, 100, 100));
                card.repaint();
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                card.setBackground(new Color(80, 80, 80));
                card.repaint();
            }
        });

        return card;
    }

    private void addStatLabel(JPanel parent, String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.PLAIN, 11));
        label.setForeground(Color.LIGHT_GRAY);
        parent.add(label);
    }

    private void selectCharacter(Character character) {
        selectedCharacter = character;
        selectionMade = true;

        // Show confirmation
        int result = JOptionPane.showConfirmDialog(this,
                "You have chosen: " + character.getName() + "\n" +
                        "Class: " + character.getCharacterClass() + "\n" +
                        "Health: " + character.getBaseHP() + "\n" +
                        "Are you sure?",
                "Confirm Selection",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            dispose();
        }
    }

    private void selectRandomCharacter() {
        if (!availableCharacters.isEmpty()) {
            int randomIndex = (int) (Math.random() * availableCharacters.size());
            selectCharacter(availableCharacters.get(randomIndex));
        }
    }

    public Character getSelectedCharacter() {
        return selectedCharacter;
    }

    public boolean isSelectionMade() {
        return selectionMade;
    }

    /**
     * Static method to show character selection dialog and return chosen character
     */
    public static Character showCharacterSelection(Window parent) {
        CharacterSelectionDialog dialog = new CharacterSelectionDialog(parent);
        dialog.setVisible(true);

        if (dialog.isSelectionMade()) {
            return dialog.getSelectedCharacter();
        }

        // If no selection was made, return null (user cancelled or closed)
        return null;
    }
}