package drippyspelunk.controller.states;

import drippyspelunk.audio.*;
import drippyspelunk.controller.core.StateManager;
import drippyspelunk.controller.input.DungeonCrawlerController;
import drippyspelunk.controller.input.IController;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic;
import drippyspelunk.view.ControlsPanel;
import drippyspelunk.view.DungeonCrawlerView;

import javax.swing.*;
import java.awt.*;

/**
 * The state of a Dungeon Crawler instance. needs work.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class DungeonCrawlerState implements IState {

    private DungeonCrawlerLogic myLogic;
    private DungeonCrawlerView myView;
    private DungeonCrawlerController myController;
    private StateManager myStateManager;
    private JPanel myFullPanel;

    public DungeonCrawlerState(DungeonCrawlerLogic theLogic, int theGuiScale) {

        this.myLogic = theLogic;
        int gameViewLogicalWidth = myLogic.getScreenWidth();
        int gameViewLogicalHeight = myLogic.getScreenHeight();

        this.myView = new DungeonCrawlerView(myLogic, gameViewLogicalWidth, gameViewLogicalHeight, theGuiScale);
        this.myStateManager = StateManager.getInstance();
        this.myController = new DungeonCrawlerController(myLogic, myView, myStateManager);

        myFullPanel = new JPanel(new BorderLayout());
        myFullPanel.add(myView, BorderLayout.CENTER);

        // Re-add the left panel with an empty ControlsPanel at NORTH
        JPanel leftPanel = new JPanel(new BorderLayout());
        // This panel could eventually hold character stats or inventory
        leftPanel.add(new ControlsPanel(80 * theGuiScale, 80 * theGuiScale), BorderLayout.NORTH); // Adjust size as needed
        leftPanel.add(new ControlsPanel(80 * theGuiScale, gameViewLogicalHeight * theGuiScale - 80 * theGuiScale), BorderLayout.CENTER); // Fill remaining height
        myFullPanel.add(leftPanel, BorderLayout.WEST);

        // Re-add the right panel for other controls or minimap
        // This panel could hold a minimap, combat log, or other UI elements
        // The height of the East panel should match the logical game height for alignment
        myFullPanel.add(new ControlsPanel(80 * theGuiScale, gameViewLogicalHeight * theGuiScale), BorderLayout.EAST);

    }


    @Override
    public void init() {
        System.out.println("Initializing Dungeon Crawler Logic");
        myLogic.init();
        myView.addNotify();
        System.out.println("Dungeon Crawler Logic Initialized");
    }


    // next two for potential pauses
    @Override
    public void activate() {
        System.out.println("Dungeon Crawler Activated");
        AudioManager.playMusicForState(GameState.GAMEPLAY);
    }

    @Override
    public void deactivate() {
        System.out.println("Dungeon Crawler Deactivated");
        //Handles the Pause Menu audio
        if(AudioManager.getCurrentState() == GameState.GAMEPLAY) {
            AudioManager.playMusicForState(GameState.PAUSE_MENU);
        }
    }

    @Override
    public void dispose() {
        System.out.println("Disposing Dungeon Crawler ");
        myLogic.removePropertyChangeListener(myView);
        myLogic = null;
        myView = null;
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
        myView.render(theCurrentTime);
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