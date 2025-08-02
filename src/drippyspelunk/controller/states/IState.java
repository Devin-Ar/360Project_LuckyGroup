package drippyspelunk.controller.states;

import drippyspelunk.controller.input.IController;

import javax.swing.JComponent; // Import JComponent

/**
 * Interface for states.
 *
 * @author Devin Arroyo
 * @version 1.1
 */
public interface IState {
    void init();

    void activate();

    void dispose();

    void update(long currentTime);

    void render(long currentTime);

    IController getController();

    JComponent getSceneUI();
}