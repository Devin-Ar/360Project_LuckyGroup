package drippyspelunk.view.title;

import drippyspelunk.model.menu.SettingsData;
import drippyspelunk.model.menu.TitleScreenLogic;
import drippyspelunk.view.GUIConstants;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * A panel that uses a CardLayout to show different panels.
 *
 * @author Devin Arroyo
 * @version 1.2
 */
public class TitleExpandedMenu extends JPanel {

    public enum PanelType {
        EMPTY,
        NEW_GAME,
        LOAD_GAME,
        SETTINGS,
        CREDITS,
        CLOSE_APPLICATION
    }

    private static final String EMPTY = "EMPTY";
    private static final String NEW_GAME = "NEW_GAME";
    private static final String LOAD_GAME = "LOAD_GAME";
    private static final String SETTINGS = "SETTINGS";
    private static final String CREDITS = "CREDITS";
    private static final String CLOSE_APPLICATION = "CLOSE_APPLICATION";

    private static final int STYLED_BUTTON_FONT_SIZE = 14;
    private static final int STYLED_BUTTON_WIDTH = 160;
    private static final int STYLED_BUTTON_HEIGHT = 40;

    private final CardLayout myCardLayout;
    private final SettingsPanel mySettingsPanel;
    private final int myGuiScale;

    private final JButton myNewGameStartButton;
    private final JButton mySettingsApplyButton;
    private final JButton myCloseAppYesButton;
    private final JButton myCloseAppNoButton;

    public TitleExpandedMenu(final int theLogicalWidth,
                             final int theLogicalHeight,
                             final int theGuiScale,
                             final SettingsData theInitialSettings,
                             final TitleScreenLogic theLogic) {

        myGuiScale = theGuiScale;
        myCardLayout = new CardLayout();
        setLayout(myCardLayout);
        setBackground(GUIConstants.BACKGROUND_COLOR);
        setPreferredSize(new Dimension(theLogicalWidth, theLogicalHeight));
        setMaximumSize(new Dimension(theLogicalWidth, theLogicalHeight));

        myNewGameStartButton = createStyledButton("Start New Game");
        mySettingsApplyButton = createStyledButton("Apply");
        myCloseAppYesButton = createStyledButton("Yes");
        myCloseAppNoButton = createStyledButton("No");

        EmptyPanel myEmptyPanel = new EmptyPanel(theGuiScale);
        add(myEmptyPanel, EMPTY);
        add(new NewGamePanel(theGuiScale, theLogic, myNewGameStartButton), NEW_GAME);
        add(new LoadGamePanel(theGuiScale), LOAD_GAME);
        mySettingsPanel = new SettingsPanel(theInitialSettings, mySettingsApplyButton);
        add(mySettingsPanel, SETTINGS);
        add(new CreditsPanel(theGuiScale), CREDITS);
        add(new CloseApplicationPanel(theGuiScale, myCloseAppYesButton, myCloseAppNoButton), CLOSE_APPLICATION);

        getExpandedMenuPanel(PanelType.EMPTY);
    }

    private JButton createStyledButton(final String theText) {
        final JButton button = new JButton(theText);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setForeground(Color.BLACK);
        button.setBackground(Color.WHITE);
        button.setFocusPainted(false);

        button.setFont(new Font("SansSerif", Font.BOLD, STYLED_BUTTON_FONT_SIZE * myGuiScale));
        final Dimension buttonSize = new Dimension(STYLED_BUTTON_WIDTH * myGuiScale, STYLED_BUTTON_HEIGHT * myGuiScale);
        button.setPreferredSize(buttonSize);
        button.setMaximumSize(buttonSize);

        return button;
    }

    public void setActionListener(final ActionListener theListener) {
        myNewGameStartButton.addActionListener(theListener);
        mySettingsApplyButton.addActionListener(theListener);
        myCloseAppYesButton.addActionListener(theListener);
        myCloseAppNoButton.addActionListener(theListener);
    }

    public void removeActionListener(final ActionListener theListener) {
        myNewGameStartButton.removeActionListener(theListener);
        mySettingsApplyButton.removeActionListener(theListener);
        myCloseAppYesButton.removeActionListener(theListener);
        myCloseAppNoButton.removeActionListener(theListener);
    }

    public void getExpandedMenuPanel(final PanelType thePanelType) {
        myCardLayout.show(this, thePanelType.name());
    }

    public SettingsPanel getSettingsPanel() {
        return mySettingsPanel;
    }
}