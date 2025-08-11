package drippyspelunk.controller.states;

import drippyspelunk.controller.core.StateManager;
import drippyspelunk.controller.input.DungeonCrawlerController;
import drippyspelunk.controller.input.IController;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic;
import drippyspelunk.view.dungeon.*;

import javax.swing.*;

/**
 * The state of a Dungeon Crawler instance with integrated minimap grid data.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.3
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

        DungeonScreenPanel dungeonScreenForController = myFullPanel;

        myStateManager = StateManager.getInstance();
        myController = new DungeonCrawlerController(myLogic, dungeonScreenForController, myStateManager);

        myLogic.addPropertyChangeListener(dungeonScreenForController);
        myLogic.addPropertyChangeListener(myController);
    }

    @Override
    public void init() {
        System.out.println("Initializing Dungeon Crawler Logic");
        myLogic.init();

        // Set the grid data to the minimap after logic initialization
        if (myLogic.getDungeonGrid() != null && myFullPanel.getMiniMapPanel() != null) {
            myFullPanel.getMiniMapPanel().setDungeonGrid(myLogic.getDungeonGrid());
            System.out.println("Grid data passed to minimap successfully");
        } else {
            System.out.println("Warning: Could not pass grid data to minimap");
        }

        myFullPanel.getDungeonScreen().addNotify();
        System.out.println("Dungeon Crawler Logic Initialized");
    }

    @Override
    public void activate() {
        System.out.println("Dungeon Crawler Activated");
    }

    @Override
    public void dispose() {
        System.out.println("Disposing Dungeon Crawler ");
        myLogic.removePropertyChangeListener(myFullPanel);
        myLogic.removePropertyChangeListener(myController);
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
        myFullPanel.render(theCurrentTime);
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