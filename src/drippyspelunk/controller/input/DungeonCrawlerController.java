package drippyspelunk.controller.input;

import drippyspelunk.audio.AudioManager;
import drippyspelunk.controller.core.StateManager;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic;
import drippyspelunk.view.DungeonCrawlerView;

import java.awt.event.KeyEvent;

/**
 * Controls for the dungeon crawler.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.4
 */
public class DungeonCrawlerController implements IController {

    private final DungeonCrawlerLogic myLogic;
    private final StateManager myStateManager;

    public DungeonCrawlerController(final DungeonCrawlerLogic theLogic,
                                    final DungeonCrawlerView theView,
                                    final StateManager theStateManager) {
        super();
        this.myLogic = theLogic;
        this.myStateManager = theStateManager;
    }

    @Override
    public void keyTyped(final KeyEvent theEvent) {

    }

    @Override
    public void keyPressed(final KeyEvent theEvent) {

        final int key = theEvent.getKeyCode();

        switch (key) {
            case KeyEvent.VK_A, KeyEvent.VK_LEFT -> {
                myLogic.playerMoveLeft(true);
                AudioManager.playFootstep();
            }
            case KeyEvent.VK_D, KeyEvent.VK_RIGHT -> {
                myLogic.playerMoveRight(true);
                AudioManager.playFootstep();
            }
            case KeyEvent.VK_S, KeyEvent.VK_DOWN -> {
                myLogic.playerMoveDown(true);
                AudioManager.playFootstep();
            }
            case KeyEvent.VK_W, KeyEvent.VK_UP -> {
                myLogic.playerMoveUp(true);
                AudioManager.playFootstep();
            }
            case KeyEvent.VK_P -> {
                AudioManager.playMenuSelect();
                myStateManager.toggleGamePause();
            }
            case KeyEvent.VK_ESCAPE -> {
                AudioManager.playMenuSelect();
                myStateManager.goToTitleScreen();
            }
            default -> {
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
            }
        }
    }
}