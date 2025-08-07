package drippyspelunk.controller.input;

import drippyspelunk.controller.core.StateManager;

import java.awt.event.KeyEvent;

/**
 * The controller for the game over screen.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class GameOverController implements IController {

    private final StateManager myStateManager;

    public GameOverController(final StateManager theStateManager) {
        myStateManager = theStateManager;
    }

    @Override
    public void keyTyped(final KeyEvent theEvent) {
        // Not used
    }

    @Override
    public void keyPressed(final KeyEvent theEvent) {
            myStateManager.goToTitleScreen();
    }

    @Override
    public void keyReleased(final KeyEvent theEvent) {
        // Not used
    }

    @Override
    public void cleanup() {

    }

}