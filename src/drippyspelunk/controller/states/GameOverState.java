package drippyspelunk.controller.states;

import drippyspelunk.controller.core.StateManager;
import drippyspelunk.controller.input.GameOverController;
import drippyspelunk.controller.input.IController;
import drippyspelunk.model.gameover.GameOverLogic;
import drippyspelunk.view.gameover.GameOverView;

import javax.swing.*;
import java.awt.*;

/**
 * State for the game over screen.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class GameOverState implements IState {

    private GameOverLogic myLogic;
    private GameOverView myView;
    private GameOverController myController;
    private JComponent myFullPanel;

    public GameOverState(final StateManager theStateManager, final int theGuiScale) {
        myLogic = new GameOverLogic();
        myView = new GameOverView(640 * theGuiScale, 360 * theGuiScale, theGuiScale);
        myController = new GameOverController(theStateManager);

        myFullPanel = new JPanel(new BorderLayout());
        myFullPanel.add(myView, BorderLayout.CENTER);


    }

    @Override
    public void init() {
        System.out.println("Game Over Screen Initialized");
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
        myLogic.update(theCurrentTime);
    }

    @Override
    public void render(final long theCurrentTime) {
        myView.render();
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