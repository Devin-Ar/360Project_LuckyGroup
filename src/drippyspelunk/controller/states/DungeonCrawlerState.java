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
 * @version 1.4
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
    private final StateManager myStateManager;
    private DungeonScreenPanel myFullPanel;
    private final int myGuiScale;

    public DungeonCrawlerState(DungeonCrawlerLogic theLogic, int theGuiScale) {
        myLogic = theLogic;
        myStateManager = StateManager.getInstance();
        myGuiScale = theGuiScale;
    }

    @Override
    public void init() {
        System.out.println("Initializing Dungeon Crawler Logic");

        myController = new DungeonCrawlerController(myLogic, null, myStateManager);

        myFullPanel = new DungeonScreenPanel(
                myLogic,
                myController,
                myGuiScale,
                myLogic.getScreenWidth() * myGuiScale,
                myLogic.getScreenHeight() * myGuiScale,
                MINI_MAP_WIDTH * myGuiScale,
                MINI_MAP_HEIGHT * myGuiScale,
                PLAYER_INFORMATION_WIDTH * myGuiScale,
                PLAYER_INFORMATION_HEIGHT * myGuiScale,
                CONTROL_PANEL_WIDTH * myGuiScale,
                CONTROL_PANEL_HEIGHT * myGuiScale);

        myController.setMyView(myFullPanel);

        myLogic.addPropertyChangeListener(myFullPanel);
        myLogic.addPropertyChangeListener(myController);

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
        if (myLogic != null && myFullPanel != null) {
            myLogic.removePropertyChangeListener(myFullPanel);
        }
        if (myLogic != null && myController != null) {
            myLogic.removePropertyChangeListener(myController);
        }
        myLogic = null;
        myController = null;
        myFullPanel = null;
        System.out.println("Dungeon Crawler Disposed");
    }

    @Override
    public void update(long theCurrentTime) {
        if (myLogic != null) {
            myLogic.update(theCurrentTime);
        }
    }

    @Override
    public void render(long theCurrentTime) {
        if (myFullPanel != null) {
            myFullPanel.render(theCurrentTime);
        }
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