package drippyspelunk.controller.states;

import drippyspelunk.controller.audio.*;
import drippyspelunk.controller.core.StateManager;
import drippyspelunk.controller.input.DungeonCrawlerController;
import drippyspelunk.controller.input.IController;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic;
import drippyspelunk.view.dungeon.*;

import javax.swing.*;

/**
 * The state of a Dungeon Crawler instance. needs work.
 *
 * @author Devin Arroyo
 * @version 1.1
 */
public class DungeonCrawlerState implements IState {

    private static final int MINI_MAP_HEIGHT = 80;
    private static final int MINI_MAP_WIDTH = 80;
    private static final int PLAYER_INFORMATION_HEIGHT = 280;
    private static final int PLAYER_INFORMATION_WIDTH = 80;
    private static final int CONTROL_PANEL_HEIGHT = 360;
    private static final int CONTROL_PANEL_WIDTH = 80;


    private DungeonCrawlerLogic myLogic;
    private DungeonCrawlerController myController;
    private StateManager myStateManager;
    private DungeonScreenPanel myFullPanel;

    public DungeonCrawlerState(DungeonCrawlerLogic theLogic, int theGuiScale) {

        myLogic = theLogic;

        myFullPanel = new DungeonScreenPanel(
                myLogic,
                theGuiScale,
                myLogic.getScreenWidth() * theGuiScale,
                myLogic.getScreenHeight() * theGuiScale,
                MINI_MAP_WIDTH * theGuiScale,
                MINI_MAP_HEIGHT * theGuiScale,
                PLAYER_INFORMATION_WIDTH * theGuiScale,
                PLAYER_INFORMATION_HEIGHT * theGuiScale,
                CONTROL_PANEL_WIDTH * theGuiScale,
                CONTROL_PANEL_HEIGHT * theGuiScale);

        DungeonScreen dungeonScreenForController = myFullPanel.getDungeonScreen();

        myStateManager = StateManager.getInstance();
        myController = new DungeonCrawlerController(myLogic, dungeonScreenForController, myStateManager);

        myLogic.addPropertyChangeListener(dungeonScreenForController);
    }


    @Override
    public void init() {
        System.out.println("Initializing Dungeon Crawler Logic");
        myLogic.init();
        myFullPanel.getDungeonScreen().addNotify();
        System.out.println("Dungeon Crawler Logic Initialized");
    }


    @Override
    public void activate() {
        System.out.println("Dungeon Crawler Activated");
        AudioManager.playMusicForState(GameState.GAMEPLAY);
    }

    @Override
    public void dispose() {
        System.out.println("Disposing Dungeon Crawler ");
        myLogic.removePropertyChangeListener(myFullPanel.getDungeonScreen());
        myLogic = null;
        myController = null;
        myStateManager = null;
        myFullPanel = null;
        System.out.println("Dungeon Crawler Disposed");
    }

    @Override
    public void update(long theCurrentTime) {
        myLogic.update(theCurrentTime);
    }

    @Override
    public void render(long theCurrentTime) {
        myFullPanel.getDungeonScreen().render(theCurrentTime);
    }

    @Override
    public IController getController() {
        return myController;
    }

    @Override
    public JComponent getSceneUI() {
        return myFullPanel;
    }
}