package drippyspelunk.view.title;

import javax.swing.*;
import java.awt.*;

/**
 * A panel for exit.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
class CloseApplicationPanel extends JPanel {

    private static final String FONT_NAME = "SansSerif";
    private static final int TITLE_FONT_SIZE = 16;
    private static final int INSET_SIZE = 5;

    CloseApplicationPanel(final int theGuiScale, final JButton theYesButton, final JButton theNoButton) {
        setBackground(Color.RED.darker());
        setLayout(new GridBagLayout());
        final GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(INSET_SIZE * theGuiScale, 0, INSET_SIZE * theGuiScale, 0);
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.gridx = 0;

        final JLabel label = new JLabel("Are you sure you want to exit?");
        label.setForeground(Color.WHITE);
        label.setFont(new Font(FONT_NAME, Font.BOLD, TITLE_FONT_SIZE * theGuiScale));
        gbc.gridy = 0;
        add(label, gbc);

        gbc.gridy++;
        add(theYesButton, gbc);

        gbc.gridy++;
        add(theNoButton, gbc);
    }
}