package drippyspelunk.controller.core;

import drippyspelunk.controller.audio.*;
import drippyspelunk.controller.states.*;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic;

/**
 * Manages the state of the application and allows for scene changes.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.4
 */
public class StateManager {

    private int myGuiScale;
    private IState myCurrentScene;
    private ProgramDriver myDriver;
    private static StateManager myInstance;

    private StateManager() {
        // Private constructor. Singleton just like Tetris.
    }

    public static synchronized StateManager getInstance() {

        // Only one StateManager allowed.
        if (myInstance == null) {
            myInstance = new StateManager();
        }

        return myInstance;
    }

    // Since the constructor is Singleton we need a way to get info.
    public void setGameEngine(final ProgramDriver theDriver) {
        myDriver = theDriver;
        myGuiScale = theDriver.getGuiScale();
    }

    private void transitionToState(final IState theNewState) {

        // Starts the new state. I think this is essential for saving game progress.
        theNewState.init();
        theNewState.activate();

        // Let the Driver handle the stuff
        if (myDriver != null) {
            myDriver.updateWindowContent(theNewState);
        }

        // Update StateManager's internal reference *after* driver has accepted the new scene
        myCurrentScene = theNewState;

        System.out.println(theNewState.getClass().getSimpleName() + " transitioned.");
    }

    // The following methods use transitionToScene, but will likely need reworking

    // The state of the title screen doesn't really matter so this will do.
    public void goToTitleScreen() {
        transitionToState(new TitleScreenState(this, myGuiScale));
        System.out.println("Transitioned to Title Screen.");
    }

    // This is not made with the ability to load existing states.
    public void goToDungeonCrawler() {
        DungeonCrawlerLogic gameLogic = new DungeonCrawlerLogic();

        transitionToState(new DungeonCrawlerState(gameLogic, myGuiScale));
        System.out.println("Transitioned to Dungeon Crawler.");
    }

    public void toggleGamePause() {
        if (myDriver != null) {
            myDriver.togglePause();
            // Handles audio during pause
            if(myCurrentScene instanceof DungeonCrawlerState) {
                AudioManager.playMusicForState(GameState.PAUSE_MENU);
            }
        }
    }
    public boolean isGamePaused() { // New method to get pause state
        return myDriver != null && myDriver.isPaused();
    }
    public void goToCombatScreen() { // New method to send to combat screen
        transitionToState(new CombatPhaseState(myGuiScale));
        System.out.println("Transitioned to Combat Screen.");
    }
}