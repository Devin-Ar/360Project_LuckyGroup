package drippyspelunk.controller.core;

import drippyspelunk.controller.audio.*;
import drippyspelunk.controller.states.*;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic;
import drippyspelunk.controller.config.ConfigManager;
import drippyspelunk.view.character.CharacterSelectionDialog;
import drippyspelunk.model.database.Character;

import javax.swing.*;

/**
 * Manages the state of the application and allows for scene changes.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.12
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
        // Show character selection dialog before creating the dungeon crawler
        Character selectedCharacter = null;

        try {
            // Get the main window for the dialog parent
            java.awt.Window mainWindow = getMainWindow();

            // Show character selection dialog
            selectedCharacter = CharacterSelectionDialog.showCharacterSelection(mainWindow);

            if (selectedCharacter == null) {
                // User cancelled selection, return to title screen
                System.out.println("Character selection cancelled. Staying on title screen.");
                return;
            }

            System.out.println("Selected character: " + selectedCharacter.getName() +
                    " (" + selectedCharacter.getCharacterClass() + ")");

        } catch (Exception e) {
            System.err.println("Error showing character selection: " + e.getMessage());
            System.out.println("Proceeding with default character.");
        }

        // Create DungeonCrawlerLogic with selected character (or null for default)
        DungeonCrawlerLogic gameLogic = new DungeonCrawlerLogic(selectedCharacter);

        transitionToState(new DungeonCrawlerState(gameLogic, myDriver.getGuiScale()));
        System.out.println("Transitioned to Dungeon Crawler.");
    }

    public void goToGameOver() {
        transitionToState(new GameOverState(this, myDriver.getGuiScale()));
        System.out.println("Transitioned to Game Over.");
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