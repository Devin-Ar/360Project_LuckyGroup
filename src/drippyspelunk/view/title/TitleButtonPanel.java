package drippyspelunk.view.title;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * A panel containing the buttons for the title screen.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.2
 */
public class TitleButtonPanel extends JPanel {

    private final int myGuiScale;
    private JButton myLastPressedButton;

    private static final Color DEFAULT_BUTTON_COLOR = Color.WHITE;
    private static final Color SELECTED_BUTTON_COLOR = Color.YELLOW;

    private static final int BASE_FONT_SIZE = 14;
    private static final int BASE_BUTTON_WIDTH = 160;
    private static final int BASE_BUTTON_HEIGHT = 40;
    private static final int BUTTON_SPACING = 10;
    private static final int VERTICAL_PADDING = 20;

    private static final String NEW_GAME_TEXT = "New Game";
    private static final String LOAD_GAME_TEXT = "Load Game";
    private static final String SETTINGS_TEXT = "Settings";
    private static final String CREDITS_TEXT = "Credits";
    private static final String CLOSE_APPLICATION_TEXT = "Close Application";

    private static final String FONT_NAME = "SansSerif";

    private final JButton myNewGameButton;
    private final JButton myLoadGameButton;
    private final JButton mySettingsButton;
    private final JButton myCreditsButton;
    private final JButton myCloseApplicationButton;

    public TitleButtonPanel(final int theLogicalWidth,
                            final int theLogicalHeight,
                            final int theGuiScale) {

        myGuiScale = theGuiScale;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(theLogicalWidth, theLogicalHeight));
        setBackground(Color.PINK.darker());

        myNewGameButton = createStyledButton(NEW_GAME_TEXT);
        myLoadGameButton = createStyledButton(LOAD_GAME_TEXT);
        mySettingsButton = createStyledButton(SETTINGS_TEXT);
        myCreditsButton = createStyledButton(CREDITS_TEXT);
        myCloseApplicationButton = createStyledButton(CLOSE_APPLICATION_TEXT);

        myLastPressedButton = null;

        final int buttonSpacing = BUTTON_SPACING * myGuiScale;
        final int verticalPadding = VERTICAL_PADDING * myGuiScale;

        add(Box.createVerticalStrut(verticalPadding));
        add(myNewGameButton);
        add(Box.createVerticalStrut(buttonSpacing));
        add(myLoadGameButton);
        add(Box.createVerticalStrut(buttonSpacing));
        add(mySettingsButton);
        add(Box.createVerticalStrut(buttonSpacing));
        add(myCreditsButton);
        add(Box.createVerticalStrut(buttonSpacing));
        add(myCloseApplicationButton);
        add(Box.createVerticalStrut(verticalPadding));
    }

    private JButton createStyledButton(final String theText) {
        final JButton button = new JButton(theText);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setForeground(Color.BLACK);
        button.setBackground(DEFAULT_BUTTON_COLOR);
        button.setFocusPainted(false);

        button.addActionListener(theEvent -> {
            if (myLastPressedButton != null) {
                myLastPressedButton.setBackground(DEFAULT_BUTTON_COLOR);
            }
            button.setBackground(SELECTED_BUTTON_COLOR);
            myLastPressedButton = button;
        });

        button.setFont(new Font(FONT_NAME, Font.BOLD, BASE_FONT_SIZE * myGuiScale));
        final Dimension buttonSize = new Dimension(BASE_BUTTON_WIDTH * myGuiScale, BASE_BUTTON_HEIGHT * myGuiScale);
        button.setPreferredSize(buttonSize);
        button.setMaximumSize(buttonSize);

        return button;
    }

    public void setActionListener(final ActionListener theController) {
        myNewGameButton.addActionListener(theController);
        myLoadGameButton.addActionListener(theController);
        mySettingsButton.addActionListener(theController);
        myCreditsButton.addActionListener(theController);
        myCloseApplicationButton.addActionListener(theController);
    }

    public void removeActionListener(final ActionListener theListener) {
        myNewGameButton.removeActionListener(theListener);
        myLoadGameButton.removeActionListener(theListener);
        mySettingsButton.removeActionListener(theListener);
        myCreditsButton.removeActionListener(theListener);
        myCloseApplicationButton.removeActionListener(theListener);
    }
}