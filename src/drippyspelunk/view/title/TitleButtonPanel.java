package drippyspelunk.view.title;

import drippyspelunk.controller.config.ConfigManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * A panel containing the buttons for the title screen.
 *
 * @author Devin Arroyo
 * @version 1.0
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

    private static final String SCENE_SECTION = "Scene";
    private static final String GUI_SCALE_KEY = "gui_scale";
    private static final int DEFAULT_GUI_SCALE = 1;


    public TitleButtonPanel(final ActionListener theController,
                            final int theLogicalWidth,
                            final int theLogicalHeight) {
        final ConfigManager config = ConfigManager.getInstance();
        myGuiScale = config.getInt(SCENE_SECTION, GUI_SCALE_KEY, DEFAULT_GUI_SCALE);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(theLogicalWidth, theLogicalHeight));
        setBackground(Color.PINK.darker());

        final JButton newGameButton = createStyledButton(NEW_GAME_TEXT, theController);
        final JButton loadGameButton = createStyledButton(LOAD_GAME_TEXT, theController);
        final JButton settingsButton = createStyledButton(SETTINGS_TEXT, theController);
        final JButton creditsButton = createStyledButton(CREDITS_TEXT, theController);
        final JButton closeApplicationButton = createStyledButton(CLOSE_APPLICATION_TEXT, theController);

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

    private JButton createStyledButton(final String theText, final ActionListener theController) {
        final JButton button = new JButton(theText);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setForeground(Color.BLACK);
        button.setBackground(DEFAULT_BUTTON_COLOR);
        button.setFocusPainted(false);

        button.addActionListener(theController);

        button.addActionListener(theEvent -> {
            if (myLastPressedButton != null) {
                myLastPressedButton.setBackground(DEFAULT_BUTTON_COLOR);
            }
            button.setBackground(SELECTED_BUTTON_COLOR);
            myLastPressedButton = button;
        });

        button.setFont(new Font(FONT_NAME, Font.BOLD, BASE_FONT_SIZE * myGuiScale));
        button.setPreferredSize(new Dimension(BASE_BUTTON_WIDTH * myGuiScale, BASE_BUTTON_HEIGHT * myGuiScale));
        button.setMaximumSize(new Dimension(BASE_BUTTON_WIDTH * myGuiScale, BASE_BUTTON_HEIGHT * myGuiScale));

        return button;
    }

    @Override
    protected void paintComponent(final Graphics theGraphics) {
        super.paintComponent(theGraphics);
    }
}