package drippyspelunk.view.title;

import drippyspelunk.model.dungeon.entity.dungeoncharacter.Character;
import drippyspelunk.model.menu.TitleScreenLogic;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * A panel for the new game.
 *
 * @author David Norman
 * @version 1.1
 */
public class NewGamePanel extends JPanel {

    private static final int TITLE_FONT_SIZE = 16;
    private static final int INPUT_FONT_SIZE = 12;
    private final int myGuiScale;
    private final TitleScreenLogic myLogic;
    private final JTextField myNameField;
    private final JPanel myCharacterPanel;

    private Character mySelectedCharacter;

    NewGamePanel(final int theGuiScale, final TitleScreenLogic theLogic, final JButton theStartGameButton) {
        myGuiScale = theGuiScale;
        myLogic = theLogic;

        setBackground(new Color(60, 60, 60));
        setLayout(new BorderLayout(0, 10));

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(new Color(45, 45, 45));
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("CHOOSE YOUR CHARACTER", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, TITLE_FONT_SIZE * myGuiScale));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel namePanel = new JPanel();
        namePanel.setOpaque(false);
        namePanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        JLabel nameLabel = new JLabel("Player Name: ");
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, INPUT_FONT_SIZE * myGuiScale));
        myNameField = new JTextField(15);
        myNameField.setFont(new Font("SansSerif", Font.PLAIN, INPUT_FONT_SIZE * myGuiScale));
        // Set the default name here
        myNameField.setText("Nyoron");
        namePanel.add(nameLabel);
        namePanel.add(myNameField);

        topPanel.add(titleLabel);
        topPanel.add(Box.createVerticalStrut(10));
        topPanel.add(namePanel);

        add(topPanel, BorderLayout.NORTH);

        myCharacterPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        myCharacterPanel.setBackground(new Color(60, 60, 60));
        myCharacterPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        List<Character> availableCharacters = myLogic.getAvailableCharacters();

        for (Character character : availableCharacters) {
            JPanel charCard = createCharacterCard(character);
            myCharacterPanel.add(charCard);
        }

        add(myCharacterPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(new Color(45, 45, 45));
        theStartGameButton.setActionCommand("Start New Game");
        theStartGameButton.setFont(new Font("SansSerif", Font.BOLD, INPUT_FONT_SIZE * myGuiScale));
        buttonPanel.add(theStartGameButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createCharacterCard(Character character) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(80, 80, 80));
        card.setBorder(BorderFactory.createRaisedBevelBorder());
        card.setPreferredSize(new Dimension(200 * myGuiScale, 80 * myGuiScale));

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(new Color(80, 80, 80));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10 * myGuiScale, 0, 10 * myGuiScale, 0));

        JLabel nameLabel = new JLabel(character.getMyName(), SwingConstants.CENTER);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 18 * myGuiScale));
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(nameLabel);
        card.add(headerPanel, BorderLayout.CENTER);

        JButton selectButton = new JButton("SELECT");
        selectButton.setFont(new Font("SansSerif", Font.BOLD, 12 * myGuiScale));
        selectButton.setBackground(new Color(100, 150, 100));
        selectButton.setForeground(Color.WHITE);
        selectButton.setActionCommand("Select " + character.getMyName());

        selectButton.addActionListener(e -> {
            mySelectedCharacter = character;
            myLogic.setSelectedCharacter(character);
            updateColors();
        });

        card.add(selectButton, BorderLayout.SOUTH);

        card.putClientProperty("character", character);
        card.putClientProperty("selectButton", selectButton);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent evt) {
                card.setBackground(new Color(100, 100, 100));
            }
            @Override
            public void mouseExited(MouseEvent evt) {
                if (card.getClientProperty("character") == mySelectedCharacter) {
                    card.setBackground(new Color(120, 120, 120)); // Keep selected card highlighted
                } else {
                    card.setBackground(new Color(80, 80, 80));
                }
            }
        });

        return card;
    }

    private void updateColors() {
        for (Component comp : myCharacterPanel.getComponents()) {
            if (comp instanceof JPanel card) {
                Character character = (Character) card.getClientProperty("character");
                JButton button = (JButton) card.getClientProperty("selectButton");

                if (character != null && button != null) {
                    if (character.equals(mySelectedCharacter)) {
                        button.setBackground(new Color(150, 200, 150));
                        card.setBackground(new Color(120, 120, 120));
                    } else {
                        button.setBackground(new Color(100, 150, 100));
                        card.setBackground(new Color(80, 80, 80));
                    }
                }
            }
        }
        myCharacterPanel.revalidate();
    }

    public String getPlayerName() {
        return myNameField.getText().trim();
    }
}