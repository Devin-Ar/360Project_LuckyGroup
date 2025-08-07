package drippyspelunk.view.title;

import drippyspelunk.view.GUIConstants;

import javax.swing.*;
import java.awt.*;

/**
 * A panel for the new game.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
class NewGamePanel extends JPanel {

    private static final int TITLE_FONT_SIZE = 16;
    private static final int INSET_SIZE = 5;

    NewGamePanel(final int theGuiScale, final JButton theNewGameStartButton) {
        setBackground(Color.BLUE.darker());
        setLayout(new GridBagLayout());
        final GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(INSET_SIZE * theGuiScale, 0, INSET_SIZE * theGuiScale, 0);
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.gridx = 0;

        final JLabel titleLabel = new JLabel("New Game");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font(GUIConstants.FONT_NAME, Font.BOLD, TITLE_FONT_SIZE * theGuiScale));
        gbc.gridy = 0;
        add(titleLabel, gbc);

        gbc.gridy++;
        theNewGameStartButton.setActionCommand("Start New Game");
        add(theNewGameStartButton, gbc);
    }
}