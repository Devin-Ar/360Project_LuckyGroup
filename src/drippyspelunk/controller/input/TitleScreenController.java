package drippyspelunk.controller.input;

import drippyspelunk.controller.audio.AudioEvent;
import drippyspelunk.controller.audio.AudioManager;
import drippyspelunk.controller.core.StateManager;
import drippyspelunk.model.menu.SettingsData;
import drippyspelunk.model.menu.TitleScreenLogic;
import drippyspelunk.view.title.TitleExpandedMenu;
import drippyspelunk.view.title.TitleScreenView;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * The controller for the title screen. This class handles user input,
 * updates the model, and reacts to model changes.
 *
 * @author Devin Arroyo
 * @version 2.5
 */
public class TitleScreenController implements IController, ActionListener, PropertyChangeListener {

    private final StateManager myStateManager;
    private final TitleScreenLogic myLogic;
    private final TitleScreenView myView;
    private TitleExpandedMenu.PanelType myCurrentPanelType;

    public TitleScreenController(final StateManager theStateManager, final TitleScreenLogic theLogic, final TitleScreenView theView) {
        myStateManager = theStateManager;
        myLogic = theLogic;
        myView = theView;
        myCurrentPanelType = TitleExpandedMenu.PanelType.EMPTY;

        myView.setActionListener(this);
    }

    @Override
    public void actionPerformed(final ActionEvent theEvent) {
        final String actionCommand = theEvent.getActionCommand();

        AudioManager.dispatch(AudioEvent.MENU_SELECT);

        switch (actionCommand) {
            case "New Game" -> myCurrentPanelType = TitleExpandedMenu.PanelType.NEW_GAME;
            case "Load Game" -> myCurrentPanelType = TitleExpandedMenu.PanelType.LOAD_GAME;
            case "Settings" -> myCurrentPanelType = TitleExpandedMenu.PanelType.SETTINGS;
            case "Credits" -> myCurrentPanelType = TitleExpandedMenu.PanelType.CREDITS;
            case "Close Application" -> myCurrentPanelType = TitleExpandedMenu.PanelType.CLOSE_APPLICATION;
            case "Back", "No" -> myCurrentPanelType = TitleExpandedMenu.PanelType.EMPTY;
            case "Apply" -> {
                applySettings();
                myCurrentPanelType = TitleExpandedMenu.PanelType.EMPTY;
            }
            case "Yes" -> System.exit(0);
            case "Start New Game" -> myStateManager.goToDungeonCrawler();
            default -> myCurrentPanelType = TitleExpandedMenu.PanelType.EMPTY;
        }

        myView.showPanel(myCurrentPanelType);
    }

    private void applySettings() {
        final SettingsData newSettings = new SettingsData(
                myView.getExpandedMenu().getSettingsPanel().getGuiScaleValue(),
                myView.getExpandedMenu().getSettingsPanel().getUndecoratedValue(),
                myView.getExpandedMenu().getSettingsPanel().getMusicSliderValue(),
                myView.getExpandedMenu().getSettingsPanel().getSfxSliderValue(),
                myView.getExpandedMenu().getSettingsPanel().getUiSliderValue()
        );
        myLogic.applyAndSaveSettings(newSettings);
        myStateManager.reinitializeTitleScreen();
    }

    /**
     * Cleans up listeners from this controller instance.
     */
    public void cleanup() {
        myView.removeActionListener(this);
    }

    @Override
    public void keyTyped(final KeyEvent theE) {
        // Not implemented for the title screen
    }

    @Override
    public void keyPressed(final KeyEvent theE) {
        if (theE.getKeyCode() == KeyEvent.VK_ESCAPE) {
            myCurrentPanelType = TitleExpandedMenu.PanelType.CLOSE_APPLICATION;
            myView.showPanel(myCurrentPanelType);
        }
    }

    @Override
    public void keyReleased(final KeyEvent theE) {
        // Not implemented for the title screen
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        String propertyName = evt.getPropertyName();
    }
}