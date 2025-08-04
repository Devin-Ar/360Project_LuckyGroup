package drippyspelunk.controller.input;

import drippyspelunk.controller.audio.AudioEvent;
import drippyspelunk.controller.audio.AudioManager;
import drippyspelunk.controller.core.StateManager;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic;
import drippyspelunk.view.dungeon.DungeonScreenPanel;

import java.awt.event.KeyEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * Controls for the dungeon crawler.
 *
 * @author Devin Arroyo
 * @version 1.7
 */
public class DungeonCrawlerController implements IController, PropertyChangeListener {

    private final DungeonCrawlerLogic myLogic;
    private final StateManager myStateManager;
    private final DungeonScreenPanel myView;

    public DungeonCrawlerController(final DungeonCrawlerLogic theLogic,
                                    final DungeonScreenPanel theView,
                                    final StateManager theStateManager) {
        super();
        myLogic = theLogic;
        myView = theView;
        myStateManager = theStateManager;
    }

    @Override
    public void keyTyped(final KeyEvent theEvent) {

    }

    @Override
    public void keyPressed(final KeyEvent theEvent) {
        final int key = theEvent.getKeyCode();

        if (myStateManager.isGamePaused()) {
            switch (key) {
                case KeyEvent.VK_P -> {
                    AudioManager.dispatch(AudioEvent.MENU_SELECT);
                    myView.getDungeonScreen().toggleOverlayVisibility();
                    myStateManager.unpauseGame();
                }
                case KeyEvent.VK_S -> System.out.println("Save Game Key");
                case KeyEvent.VK_L -> System.out.println("Load Game Key");
                case KeyEvent.VK_ESCAPE -> {
                    AudioManager.dispatch(AudioEvent.MENU_SELECT);
                    myStateManager.unpauseGame();
                    myStateManager.goToTitleScreen();
                }
                default -> {

                }
            }
        } else {
            switch (key) {
                case KeyEvent.VK_A, KeyEvent.VK_LEFT -> myLogic.playerMoveLeft(true);
                case KeyEvent.VK_D, KeyEvent.VK_RIGHT -> myLogic.playerMoveRight(true);
                case KeyEvent.VK_S, KeyEvent.VK_DOWN -> myLogic.playerMoveDown(true);
                case KeyEvent.VK_W, KeyEvent.VK_UP -> myLogic.playerMoveUp(true);
                case KeyEvent.VK_ESCAPE -> {
                    AudioManager.dispatch(AudioEvent.MENU_SELECT);
                    myStateManager.goToTitleScreen();
                }
                case KeyEvent.VK_P -> {
                    AudioManager.dispatch(AudioEvent.MENU_SELECT);
                    myView.getDungeonScreen().toggleOverlayVisibility();
                    myStateManager.pauseGame();
                }
                default -> {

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
                // Do nothing for other key releases
            }
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (DungeonCrawlerLogic.PLAYER_MOVED_PROPERTY.equals(evt.getPropertyName())) {
            AudioManager.dispatch(AudioEvent.PLAYER_FOOTSTEP_START);
        } else if (DungeonCrawlerLogic.PLAYER_STOPPED_PROPERTY.equals(evt.getPropertyName())) {
            AudioManager.dispatch(AudioEvent.PLAYER_FOOTSTEP_STOP);
        } else if (DungeonCrawlerLogic.PLAYER_DOOR_PROPERTY.equals(evt.getPropertyName())) {
            AudioManager.dispatch(AudioEvent.PLAYER_DOOR_OPEN);
        }
    }
}