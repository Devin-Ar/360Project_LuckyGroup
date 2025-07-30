// File: DungeonCrawlerController.java
package drippyspelunk.controller.input;

import drippyspelunk.controller.core.StateManager;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic;
import drippyspelunk.view.dungeon.DungeonScreen; // Changed import
import drippyspelunk.view.dungeon.DungeonScreenPanel;

import java.awt.event.KeyEvent;

/**
 * Controls for the dungeon crawler.
 *
 * @author Devin Arroyo
 * @version 1.5
 */
public class DungeonCrawlerController implements IController {

    private final DungeonCrawlerLogic myLogic;
    private final StateManager myStateManager;
    private final DungeonScreenPanel myView; // Changed type

    public DungeonCrawlerController(final DungeonCrawlerLogic theLogic,
                                    final DungeonScreenPanel theView, // Changed parameter type
                                    final StateManager theStateManager) {
        super();
        this.myLogic = theLogic;
        this.myView = theView;
        this.myStateManager = theStateManager;
    }

    @Override
    public void keyTyped(final KeyEvent theEvent) {
        // Not used for this controller
    }

    @Override
    public void keyPressed(final KeyEvent theEvent) {
        final int key = theEvent.getKeyCode();

        if (myStateManager.isGamePaused()) {
            if (key == KeyEvent.VK_F) {
                myView.getDungeonScreen().toggleOverlayVisibility();
                myStateManager.toggleGamePause();
            }
        } else {

        switch (key) {
            case KeyEvent.VK_A, KeyEvent.VK_LEFT -> myLogic.playerMoveLeft(true);
            case KeyEvent.VK_D, KeyEvent.VK_RIGHT -> myLogic.playerMoveRight(true);
            case KeyEvent.VK_S, KeyEvent.VK_DOWN -> myLogic.playerMoveDown(true);
            case KeyEvent.VK_W, KeyEvent.VK_UP -> myLogic.playerMoveUp(true);
            //case KeyEvent.VK_P -> myStateManager.toggleGamePause();
            case KeyEvent.VK_ESCAPE -> myStateManager.goToTitleScreen();
            case KeyEvent.VK_F -> {
                myView.getDungeonScreen().toggleOverlayVisibility();
                myStateManager.toggleGamePause();
            }
            default -> {
                // Do nothing for unhandled keys
            }
        }

    }
        }
    @Override
    public void keyReleased(final KeyEvent theEvent) {
        final int key = theEvent.getKeyCode();

        switch (key) {
            case KeyEvent.VK_A, KeyEvent.VK_LEFT -> myLogic.playerMoveLeft(false);
            case KeyEvent.VK_D, KeyEvent.VK_RIGHT -> myLogic.playerMoveRight(false);
            case KeyEvent.VK_S, KeyEvent.VK_DOWN -> myLogic.playerMoveDown(false);
            case KeyEvent.VK_W, KeyEvent.VK_UP -> myLogic.playerMoveUp(false);
            default -> {

        if (!myStateManager.isGamePaused()) {

                    // Do nothing for unhandled keys
                }
            }
        }
    }

    public StateManager getStateManager() {
        return myStateManager;
    }
}