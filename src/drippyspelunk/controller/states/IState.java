package drippyspelunk.controller.states;

import drippyspelunk.controller.input.IController;

import javax.swing.JComponent; // Import JComponent

/**
 * Interface for states.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public interface IState {
    void init();
    void activate();
    void deactivate();
    void dispose();
    void update(long currentTime);
    void render(long currentTime);

    IController getController();

    JComponent getSceneUI();
}