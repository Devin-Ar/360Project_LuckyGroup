package drippyspelunk.controller.input;

import drippyspelunk.controller.audio.AudioEvent;
import drippyspelunk.controller.audio.AudioManager;
import drippyspelunk.controller.core.StateManager;
import drippyspelunk.controller.states.TitleScreenState;
import drippyspelunk.view.title.TitleExpandedMenu;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/**
 * The controller for the title screen, handling user input via button clicks and keyboard events.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.3
 */
public class TitleScreenController implements IController, ActionListener, KeyListener {

    private final StateManager myStateManager;
    private final TitleScreenState myTitleScreenState;

    public TitleScreenController(final StateManager theStateManager,
                                 final TitleScreenState theTitleScreenState) {
        myStateManager = theStateManager;
        myTitleScreenState = theTitleScreenState;
    }

    @Override
    public void keyTyped(KeyEvent theEvent) {

    }

    @Override
    public void keyPressed(KeyEvent theEvent) {
        int key = theEvent.getKeyCode();

        if (key == KeyEvent.VK_ESCAPE) {
            myTitleScreenState.showPanel(TitleExpandedMenu.PanelType.CLOSE_APPLICATION);
        }
    }

    @Override
    public void keyReleased(KeyEvent theEvent) {

    }

    @Override
    public void actionPerformed(ActionEvent theEvent) {
        String command = theEvent.getActionCommand();
        AudioManager.dispatch(AudioEvent.MENU_SELECT);
        switch (command) {
            case "New Game" -> myTitleScreenState.showPanel(TitleExpandedMenu.PanelType.NEW_GAME);
            case "Load Game" -> myTitleScreenState.showPanel(TitleExpandedMenu.PanelType.LOAD_GAME);
            case "Settings" -> myTitleScreenState.showPanel(TitleExpandedMenu.PanelType.SETTINGS);
            case "Credits" -> myTitleScreenState.showPanel(TitleExpandedMenu.PanelType.CREDITS);
            case "Close Application" -> myTitleScreenState.showPanel(TitleExpandedMenu.PanelType.CLOSE_APPLICATION);
            case "Start Game" -> myStateManager.goToDungeonCrawler();
            case "Yes, Close" -> System.exit(0);
            case "Back to Main Menu" -> myTitleScreenState.showPanel(TitleExpandedMenu.PanelType.EMPTY);
            case "Apply Settings" -> myTitleScreenState.applySettings();
            default -> System.out.println("Unhandled action command: " + command);
        }
    }
}