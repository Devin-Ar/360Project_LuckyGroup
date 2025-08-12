package drippyspelunk.controller.core;

import drippyspelunk.controller.audio.*;
import drippyspelunk.controller.config.RoomConfigManager;
import drippyspelunk.controller.input.IController;
import drippyspelunk.controller.sprite.SpriteManager;
import drippyspelunk.controller.states.*;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic;
import drippyspelunk.controller.config.ConfigManager;
import drippyspelunk.view.character.CharacterSelectionDialog;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Character;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic.GameEndingType;

import javax.swing.*;

/**
 * Manages the state of the application and allows for scene changes.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.14
 */
public class StateManager {

    private IState myCurrentScene;
    private ProgramDriver myDriver;
    private static StateManager myInstance;

    private StateManager() {
        ConfigManager.initialize();
        System.out.println("(In StateManager.java) ConfigManager Initialized");

        AudioManager.initialize();
        System.out.println("(In StateManager.java) AudioManager Initialized");

        SpriteManager.initialize();
        System.out.println("(In StateManager.java) SpriteManager Initialized");

        RoomConfigManager.initialize();
        System.out.println("(In StateManager.java) RoomConfigManager Initialized");
    }

    public static synchronized StateManager getInstance() {
        if (myInstance == null) {
            myInstance = new StateManager();
        }
        return myInstance;
    }

    // Since the constructor is Singleton we need a way to get info.
    public void setGameEngine(final ProgramDriver theDriver) {
        myDriver = theDriver;
    }

    private void transitionToState(final IState theNewState) {

        if (myCurrentScene != null) {
            IController oldController = myCurrentScene.getController();

            myCurrentScene.dispose();

            if (oldController != null) {
                oldController.cleanup();
                System.out.println(myCurrentScene.getClass().getSimpleName() + " deactivated and disposed.");
            }
        }

        AudioManager.stopAllLoopingSFX();

        GameState targetMusicState = null;
        if (theNewState instanceof TitleScreenState) {
            targetMusicState = GameState.TITLE_SCREEN;
        } else if (theNewState instanceof DungeonCrawlerState) {
            targetMusicState = GameState.GAMEPLAY;
        } else if (theNewState instanceof GameOverState) {
            targetMusicState = GameState.GAME_OVER;
        }

        if (targetMusicState != null) {
            AudioManager.playMusicForState(targetMusicState);
        } else {
            AudioManager.stopMusic();
        }

        // Starts the new state. I think this is essential for saving game progress.
        theNewState.init();
        theNewState.activate();

        // Let the Driver handle the stuff
        if (myDriver != null) {
            SwingUtilities.invokeLater(() -> {
                myDriver.updateWindowContent(theNewState,
                        theNewState.getController(),
                        ConfigManager.getInstance().getBoolean("Scene", "undecorated", false));
            });
        }

        // Update StateManager's internal reference *after* driver has accepted the new scene
        myCurrentScene = theNewState;

        System.out.println(theNewState.getClass().getSimpleName() + " transitioned.");
    }

    public void reinitializeTitleScreen() {
        ConfigManager.initialize();

        AudioManager.stopMusic();
        AudioManager.playMusicForState(GameState.TITLE_SCREEN);

        goToTitleScreen();
    }


    // The following methods use transitionToScene, but will likely need reworking

    // The state of the title screen doesn't really matter so this will do.
    public void goToTitleScreen() {
        transitionToState(new TitleScreenState(this, myDriver.getGuiScale()));
        System.out.println("Transitioned to Title Screen.");
    }

    // This is not made with the ability to load existing states.
    public void goToDungeonCrawler() {
        if (myCurrentScene instanceof DungeonCrawlerState) {
            return;
        }

        final java.awt.Window parent = getMainWindow();
        final Character selectedCharacter = CharacterSelectionDialog.showCharacterSelection(parent);
        DungeonCrawlerLogic gameLogic = new DungeonCrawlerLogic(selectedCharacter);

        transitionToState(new DungeonCrawlerState(gameLogic, myDriver.getGuiScale()));
        System.out.println("Transitioned to Dungeon Crawler.");
    }

    public void goToGameOver(final GameEndingType theEndingType) {
        transitionToState(new GameOverState(this, myDriver.getGuiScale(), theEndingType));
        System.out.println("Transitioned to Game Over with Ending Type: " + theEndingType);
    }

    public void pauseGame() {
        if (myDriver != null && !myDriver.isPaused()) {
            myDriver.togglePause();
            AudioManager.playMusicForState(GameState.PAUSE_MENU);
            System.out.println("Game Paused");
        }
    }

    public void unpauseGame() {
        if (myDriver != null && myDriver.isPaused()) {
            myDriver.togglePause();

            GameState stateAfterUnpause = null;
            if (myCurrentScene instanceof DungeonCrawlerState) {
                stateAfterUnpause = GameState.GAMEPLAY;
            } else if (myCurrentScene instanceof TitleScreenState) {
                stateAfterUnpause = GameState.TITLE_SCREEN;
            }

            if (stateAfterUnpause != null) {
                AudioManager.playMusicForState(stateAfterUnpause);
            } else {
                AudioManager.stopMusic();
            }
            System.out.println("Game Unpaused");
        }
    }

    public boolean isGamePaused() {
        return myDriver != null && myDriver.isPaused();
    }

    /**
     * Helper method to get the main application window for dialog parents
     */
    private java.awt.Window getMainWindow() {
        if (myDriver != null) {
            // Try to get the window from the driver's current state
            if (myCurrentScene != null && myCurrentScene.getSceneUI() != null) {
                return javax.swing.SwingUtilities.getWindowAncestor(myCurrentScene.getSceneUI());
            }
        }

        // Fallback: find any active window
        java.awt.Window[] windows = java.awt.Window.getWindows();
        for (java.awt.Window window : windows) {
            if (window.isDisplayable() && window.isVisible()) {
                return window;
            }
        }

        return null; // Will show dialog without parent
    }
}