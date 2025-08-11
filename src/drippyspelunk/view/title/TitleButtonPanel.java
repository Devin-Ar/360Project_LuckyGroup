package drippyspelunk.view.title;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * A panel containing the buttons for the title screen.
 *
 * @author Devin Arroyo
 * @version 1.1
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

    private final JButton newGameButton;
    private final JButton loadGameButton;
    private final JButton settingsButton;
    private final JButton creditsButton;
    private final JButton closeApplicationButton;

    public TitleButtonPanel(final int theLogicalWidth,
                            final int theLogicalHeight,
                            final int theGuiScale) {

        myGuiScale = theGuiScale;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(theLogicalWidth, theLogicalHeight));
        setBackground(Color.PINK.darker());

        newGameButton = createStyledButton(NEW_GAME_TEXT);
        loadGameButton = createStyledButton(LOAD_GAME_TEXT);
        settingsButton = createStyledButton(SETTINGS_TEXT);
        creditsButton = createStyledButton(CREDITS_TEXT);
        closeApplicationButton = createStyledButton(CLOSE_APPLICATION_TEXT);

        myLastPressedButton = null;

        final int buttonSpacing = BUTTON_SPACING * myGuiScale;
        final int verticalPadding = VERTICAL_PADDING * myGuiScale;

        add(Box.createVerticalStrut(verticalPadding));
        add(newGameButton);
        add(Box.createVerticalStrut(buttonSpacing));
        add(loadGameButton);
        add(Box.createVerticalStrut(buttonSpacing));
        add(settingsButton);
        add(Box.createVerticalStrut(buttonSpacing));
        add(creditsButton);
        add(Box.createVerticalStrut(buttonSpacing));
        add(closeApplicationButton);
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
        newGameButton.addActionListener(theController);
        loadGameButton.addActionListener(theController);
        settingsButton.addActionListener(theController);
        creditsButton.addActionListener(theController);
        closeApplicationButton.addActionListener(theController);
    }

    public void removeActionListener(final ActionListener theListener) {
        newGameButton.removeActionListener(theListener);
        loadGameButton.removeActionListener(theListener);
        settingsButton.removeActionListener(theListener);
        creditsButton.removeActionListener(theListener);
        closeApplicationButton.removeActionListener(theListener);
    }
}