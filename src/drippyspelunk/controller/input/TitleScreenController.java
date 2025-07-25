package drippyspelunk.controller.input;

import drippyspelunk.audio.AudioManager;
import drippyspelunk.controller.core.StateManager;
import drippyspelunk.model.menu.TitleScreenLogic;
import drippyspelunk.view.TitleScreenView;

import java.awt.event.KeyEvent;

/**
 * Controls for title screen.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.1
 */
public class TitleScreenController implements IController { // Corrected: Removed KeyListener here as IController extends it
    private TitleScreenView myTitleScreenView;
    private final StateManager MyStateManager;

    public TitleScreenController(TitleScreenLogic TheLogic, TitleScreenView theView, StateManager theStateManager) {
        this.myTitleScreenView = theView;
        this.MyStateManager = theStateManager;

        myTitleScreenView.getStartGameButton().addActionListener(Start -> {
            AudioManager.playMenuSelect();
            System.out.println("Start Game Button Clicked!");
            MyStateManager.goToDungeonCrawler();
        });
        myTitleScreenView.getLoadButton().addActionListener(Load -> {
            AudioManager.playMenuSelect();
            System.out.println("Load Button Clicked!");
        });
        myTitleScreenView.getExitGameButton().addActionListener(Exit -> {
            AudioManager.playMenuSelect();
            System.out.println("Exit Game Button Clicked!\nExiting Application.");
            AudioManager.cleanup();
            System.exit(0);
        });
    }

    @Override
    public void keyTyped(KeyEvent theEvent) {
    }

    @Override
    public void keyPressed(KeyEvent theEvent) {

        int key = theEvent.getKeyCode();

        switch (key) {
            case KeyEvent.VK_ESCAPE -> {
                AudioManager.playMenuSelect();
                AudioManager.cleanup();
                System.exit(0);
            }
            default -> {
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent theEvent) {

    }

}