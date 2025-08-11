package drippyspelunk.controller.input;

import drippyspelunk.controller.audio.AudioEvent;
import drippyspelunk.controller.audio.AudioManager;
import drippyspelunk.controller.core.StateManager;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic;
import drippyspelunk.model.dungeon.entity.GameObject;
import drippyspelunk.model.dungeon.entity.asset.ActiveBomb;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player.PlayerState;
import drippyspelunk.view.dungeon.DungeonScreenPanel;

import java.awt.event.KeyEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Random;

import static drippyspelunk.model.dungeon.DungeonCrawlerLogic.PLAYER_ANIMATION_FRAME_PROPERTY;
import static drippyspelunk.model.dungeon.DungeonCrawlerLogic.PLAYER_STATE_PROPERTY;

/**
 * Controls for the dungeon crawler, including combat controls.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.10
 */
public class DungeonCrawlerController implements IController, PropertyChangeListener {

    private final DungeonCrawlerLogic myLogic;
    private final StateManager myStateManager;
    private final DungeonScreenPanel myView;

    private int myPlayerAnimationTickCounter = 0;
    private int myPlayerAnimationFrameIndex = 0;
    private int myEnemyAnimationTickCounter = 0;

    private static final int ANIMATION_UPDATE_RATE = 6;
    private static final int ANIMATION_FRAME_COUNT = 5;

    private int myIdleTickCounter = 0;
    private static final int IDLE_THRESHOLD = 1800;
    private final Random myRandom = new Random();

    public DungeonCrawlerController(final DungeonCrawlerLogic theLogic,
                                    final DungeonScreenPanel theView,
                                    final StateManager theStateManager) {
        super();
        myLogic = theLogic;
        myView = theView;
        myStateManager = theStateManager;
        myLogic.addPropertyChangeListener(DungeonCrawlerLogic.GAME_TICK_PROPERTY, this);
    }

    @Override
    public void keyTyped(final KeyEvent theEvent) {
        // Not used
    }

    @Override
    public void keyPressed(final KeyEvent theEvent) {
        final int key = theEvent.getKeyCode();

        if (myStateManager.isGamePaused()) {
            handlePausedInput(key);
        } else if (myLogic.isInCombat()) {
            handleCombatInput(key);
        } else {
            handleNormalInput(key);
        }
    }

    private void handlePausedInput(final int theKey) {
        switch (theKey) {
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
                // Do nothing
            }
        }
    }

    private void handleCombatInput(final int theKey) {
        switch (theKey) {
            case KeyEvent.VK_A, KeyEvent.VK_1 -> {
                AudioManager.dispatch(AudioEvent.MENU_SELECT);
                myLogic.performAttack();
            }
            case KeyEvent.VK_B, KeyEvent.VK_2 -> {
                AudioManager.dispatch(AudioEvent.MENU_SELECT);
                myLogic.performBlock();
            }
            case KeyEvent.VK_I, KeyEvent.VK_3 -> {
                AudioManager.dispatch(AudioEvent.MENU_SELECT);
                myLogic.openInventory();
            }
            case KeyEvent.VK_R, KeyEvent.VK_4 -> {
                AudioManager.dispatch(AudioEvent.MENU_SELECT);
                myLogic.runFromCombat();
            }
            case KeyEvent.VK_P -> {
                // Pause is disabled during combat
                System.out.println("Cannot pause during combat!");
            }
            default -> {
                // Do nothing
            }
        }
    }

    private void handleNormalInput(final int theKey) {
        switch (theKey) {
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
                // Do nothing
            }
        }
    }

    @Override
    public void keyReleased(final KeyEvent theEvent) {
        final int key = theEvent.getKeyCode();

        // Only process movement key releases when not in combat
        if (!myLogic.isInCombat()) {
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
    }


    private void updatePlayerAnimation() {
        Player player = myLogic.getPlayer();
        PlayerState oldState = player.getCurrentState();
        PlayerState newState = oldState;

        if (player.isMoving()) {
            myIdleTickCounter = 0;

            if (player.isMovingUp()) {
                newState = PlayerState.WALKING_NORTH;
                player.setLastDirection(Player.NORTH);
            } else if (player.isMovingDown()) {
                newState = PlayerState.WALKING_SOUTH;
                player.setLastDirection(Player.SOUTH);
            } else if (player.isMovingLeft()) {
                newState = PlayerState.WALKING_WEST;
                player.setLastDirection(Player.WEST);
            } else if (player.isMovingRight()) {
                newState = PlayerState.WALKING_EAST;
                player.setLastDirection(Player.EAST);
            }

        } else {
            myIdleTickCounter++;

            if (oldState == PlayerState.WALKING_NORTH) {
                newState = PlayerState.STANDING_NORTH;
                myPlayerAnimationFrameIndex = 0;
            } else if (oldState == PlayerState.WALKING_SOUTH) {
                newState = PlayerState.STANDING_SOUTH;
                myPlayerAnimationFrameIndex = 0;
            } else if (oldState == PlayerState.WALKING_EAST) {
                newState = PlayerState.STANDING_EAST;
                myPlayerAnimationFrameIndex = 0;
            } else if (oldState == PlayerState.WALKING_WEST) {
                newState = PlayerState.STANDING_WEST;
                myPlayerAnimationFrameIndex = 0;
            }

            if (myIdleTickCounter >= IDLE_THRESHOLD && (
                    oldState == PlayerState.STANDING_NORTH ||
                            oldState == PlayerState.STANDING_SOUTH ||
                            oldState == PlayerState.STANDING_EAST ||
                            oldState == PlayerState.STANDING_WEST)) {

                if (myRandom.nextBoolean()) {
                    newState = PlayerState.IDLE_1;
                } else {
                    newState = PlayerState.IDLE_2;
                }
                myPlayerAnimationFrameIndex = 0;
            }
        }

        if (newState != oldState || player.isMoving() ||
                newState == PlayerState.IDLE_1 ||
                newState == PlayerState.IDLE_2 ||
                newState == PlayerState.STANDING_NORTH ||
                newState == PlayerState.STANDING_SOUTH ||
                newState == PlayerState.STANDING_EAST ||
                newState == PlayerState.STANDING_WEST) {

            myPlayerAnimationTickCounter++;
            if (myPlayerAnimationTickCounter >= ANIMATION_UPDATE_RATE) {
                myPlayerAnimationTickCounter = 0;
                myPlayerAnimationFrameIndex = (myPlayerAnimationFrameIndex + 1) % ANIMATION_FRAME_COUNT;
                myLogic.firePropertyChange(PLAYER_ANIMATION_FRAME_PROPERTY,-1, myPlayerAnimationFrameIndex);
            }
        }

        if (newState != oldState) {
            player.setCurrentState(newState);
            myLogic.firePropertyChange(PLAYER_STATE_PROPERTY, oldState, newState);
        }
    }

    private void updateEnemyAnimations() {
        myEnemyAnimationTickCounter++;
        if (myEnemyAnimationTickCounter >= ANIMATION_UPDATE_RATE) {
            myEnemyAnimationTickCounter = 0;
            for (Enemy enemy : myLogic.getCurrentRoom().getEnemies()) {
                if (enemy.isAlive()) {
                    int oldFrame = myLogic.getEnemyAnimationFrame(enemy);
                    int newFrame = (oldFrame + 1) % ANIMATION_FRAME_COUNT;
                    myLogic.setEnemyAnimationFrame(enemy, newFrame);
                    myLogic.fireEnemyAnimationFrameChange(enemy, oldFrame, newFrame);
                }
            }
        }
    }

    private void updateActiveBombAnimations() {
        for (GameObject obj : myLogic.getAllObjects()) {
            if (obj instanceof ActiveBomb activeBomb) {
                activeBomb.tickAnimation();
                myLogic.firePropertyChange(DungeonCrawlerLogic.ACTIVE_BOMB_ANIMATION_PROPERTY, null, null);
            }
        }
    }

    @Override
    public void cleanup() {
        myLogic.removePropertyChangeListener(DungeonCrawlerLogic.GAME_TICK_PROPERTY, this);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        String propertyName = evt.getPropertyName();

        if (DungeonCrawlerLogic.PLAYER_MOVED_PROPERTY.equals(propertyName)) {
            AudioManager.dispatch(AudioEvent.PLAYER_FOOTSTEP_START);
        } else if (DungeonCrawlerLogic.PLAYER_STOPPED_PROPERTY.equals(propertyName)) {
            AudioManager.dispatch(AudioEvent.PLAYER_FOOTSTEP_STOP);
        } else if (DungeonCrawlerLogic.PLAYER_DOOR_PROPERTY.equals(propertyName)) {
            AudioManager.dispatch(AudioEvent.PLAYER_DOOR_OPEN);
        } else if (DungeonCrawlerLogic.GAME_OVER_PROPERTY.equals(propertyName)) {
            myStateManager.goToGameOver();
        } else if (DungeonCrawlerLogic.GAME_TICK_PROPERTY.equals(propertyName)) {
            updatePlayerAnimation();
            updateEnemyAnimations();
            updateActiveBombAnimations();
        }
    }
}