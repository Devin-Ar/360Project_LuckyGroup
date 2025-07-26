package drippyspelunk.controller.input;

import drippyspelunk.controller.core.StateManager;
import drippyspelunk.model.menu.TitleScreenLogic;
import drippyspelunk.view.TitleScreenView;

import java.awt.event.KeyEvent;

/**
 * Controls for title screen.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.2
 */
public class TitleScreenController implements IController {
    private final TitleScreenView myTitleScreenView;
    private final StateManager myStateManager;

    public TitleScreenController(TitleScreenLogic theLogic, TitleScreenView theView, StateManager theStateManager) {
        myTitleScreenView = theView;
        myStateManager = theStateManager;

        myTitleScreenView.getStartGameButton().addActionListener(Start -> {
            //AudioManager.playMenuSelect();
            System.out.println("Start Game Button Clicked!");
            myStateManager.goToDungeonCrawler();
        });
        myTitleScreenView.getLoadButton().addActionListener(Load -> {
            //AudioManager.playMenuSelect();
            System.out.println("Load Button Clicked!");
        });
        myTitleScreenView.getExitGameButton().addActionListener(Exit -> {
           // AudioManager.playMenuSelect();
            System.out.println("Exit Game Button Clicked!\nExiting Application.");
            //AudioManager.cleanup();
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
                //AudioManager.playMenuSelect();
                //AudioManager.cleanup();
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