package drippyspelunk.controller.states;

import drippyspelunk.controller.core.StateManager;
import drippyspelunk.controller.input.GameOverController;
import drippyspelunk.controller.input.IController;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic.GameEndingType;
import drippyspelunk.model.gameover.GameOverLogic;
import drippyspelunk.view.gameover.GameOverView;

import javax.swing.*;
import java.awt.*;

/**
 * State for the game over screen.
 *
 * @author Devin Arroyo
 * @version 1.1
 */
public class GameOverState implements IState {

    private GameOverLogic myLogic;
    private GameOverView myView;
    private GameOverController myController;
    private JComponent myFullPanel;
    private final GameEndingType myEndingType;
    private final StateManager myStateManager;
    private final int myGuiScale;

    public GameOverState(final StateManager theStateManager, final int theGuiScale, final GameEndingType theEndingType) {
        myStateManager = theStateManager;
        myGuiScale = theGuiScale;
        myEndingType = theEndingType;
    }

    @Override
    public void init() {
        myLogic = new GameOverLogic();
        myView = new GameOverView(640, 360, myGuiScale, myEndingType);
        myController = new GameOverController(myStateManager);

        myFullPanel = new JPanel(new BorderLayout());
        myFullPanel.add(myView, BorderLayout.CENTER);
        System.out.println("Game Over Screen Initialized with Ending Type: " + myEndingType);
    }

    @Override
    public void activate() {
        System.out.println("Game Over Screen Activated");
    }

    @Override
    public void dispose() {
        System.out.println("Disposing Game Over Screen");
        myLogic = null;
        myView = null;
        myController = null;
        myFullPanel = null;
        System.out.println("Game Over Screen Disposed");
    }

    @Override
    public void update(final long theCurrentTime) {
        if (myLogic != null) {
            myLogic.update(theCurrentTime);
        }
    }

    @Override
    public void render(final long theCurrentTime) {
        if (myView != null) {
            myView.render();
        }
    }

    @Override
    public JComponent getSceneUI() {
        return myFullPanel;
    }

    @Override
    public IController getController() {
        return myController;
    }
}