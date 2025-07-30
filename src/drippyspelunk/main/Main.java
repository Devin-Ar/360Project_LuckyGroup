package drippyspelunk.main;

import drippyspelunk.controller.audio.AudioManager;
import drippyspelunk.controller.core.ProgramDriver;
import drippyspelunk.controller.core.StateManager;

import javax.swing.SwingUtilities;

/**
 * Main for application.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.2
 */
public class Main {
    public static void main(String[] theArgs) {
        SwingUtilities.invokeLater(() -> {
            AudioManager.initialize();

            ProgramDriver application = new ProgramDriver();

            StateManager.getInstance().setGameEngine(application);
            StateManager.getInstance().goToTitleScreen();
        });
    }
}

