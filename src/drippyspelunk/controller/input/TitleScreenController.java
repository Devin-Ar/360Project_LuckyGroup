package drippyspelunk.controller.input;

import drippyspelunk.controller.core.StateManager;
import drippyspelunk.model.menu.TitleScreenLogic;
import drippyspelunk.view.TitleScreenView;

import java.awt.event.KeyEvent;

/**
 * Controls for title screen.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class TitleScreenController implements IController { // Corrected: Removed KeyListener here as IController extends it
    private TitleScreenView myTitleScreenView;
    private final StateManager MyStateManager;

    public TitleScreenController(TitleScreenLogic TheLogic, TitleScreenView theView, StateManager theStateManager) {
        this.myTitleScreenView = theView;
        this.MyStateManager = theStateManager;

        myTitleScreenView.getStartGameButton().addActionListener(Start -> {
            System.out.println("Start Game Button Clicked!");
            MyStateManager.goToDungeonCrawler();
        });
        myTitleScreenView.getLoadButton().addActionListener(Load -> {
            System.out.println("Load Button Clicked!");
        });
        myTitleScreenView.getExitGameButton().addActionListener(Exit -> {
            System.out.println("Exit Game Button Clicked!\nExiting Application.");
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
            case KeyEvent.VK_ESCAPE -> System.exit(0);
            default -> {
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent theEvent) {

    }

}