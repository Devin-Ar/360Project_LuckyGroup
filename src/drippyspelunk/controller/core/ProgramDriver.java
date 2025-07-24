package drippyspelunk.controller.core;

import drippyspelunk.controller.input.IController;
import drippyspelunk.controller.states.IState;
import drippyspelunk.view.ApplicationWindow;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * The driver of the program. Handles the application so things like framerate and multithreading exist.
 *
 * @author Devin Arroyo
 * @version 1.3
 */
public class ProgramDriver implements Runnable {

    private static final int GUI_SCALE = 2;
    private static final int ONE_MILLION = 1000000;
    private static final long SIXTY_PER_SECOND = 1000000000 / 60;

    private final ApplicationWindow myApplicationWindow;
    private IController myCurrentController;
    private Thread myLogicThread;
    private volatile boolean myIsRunning = false;
    private volatile IState myCurrentScene;
    private final AtomicBoolean myIsPaused = new AtomicBoolean(false);
    boolean myIsUndecorated = true; // temp variable before a config file

    // Removed a lot of comments, see Sprint 1 for details

    public ProgramDriver() {
        myApplicationWindow = new ApplicationWindow(myIsUndecorated);
    }

    public void updateWindowContent(final IState theNewScene) {
        stop();

        if (myCurrentScene != null) {
            myCurrentScene.dispose();
            myCurrentScene = null;
        }

        if (myCurrentController != null) {
            myApplicationWindow.removeCurrentKeyListener(myCurrentController); // Changed method call
        }

        myCurrentController = theNewScene.getController();
        myApplicationWindow.updateContent(theNewScene, myCurrentController); // Changed method call
        myCurrentScene = theNewScene;

        start();
    }

    public synchronized void start() {
        if (myIsRunning) return;

        myIsRunning = true;

        myLogicThread = new Thread(this, "GameLoopThread");
        myLogicThread.start();
        System.out.println("ProgramDriver started.");
    }

    public synchronized void stop() {
        if (!myIsRunning) return;

        myIsRunning = false;

        try {
            if (myLogicThread != null) {
                myLogicThread.join();
            }
        } catch (InterruptedException theException) {
            Thread.currentThread().interrupt();
            System.out.println("Game thread interrupted during stop: " + theException.getMessage());
        } finally {
            myLogicThread = null;
        }

        System.out.println("ProgramDriver stopped.");
    }

    @Override
    public void run() {

        long lastLoopTime = System.nanoTime();

        while (myIsRunning) {

            long now = System.nanoTime();
            long updateLength = now - lastLoopTime;

            lastLoopTime = now;

            IState sceneToUpdate = myCurrentScene;

            if (sceneToUpdate != null) {
                if (!myIsPaused.get()) {
                    sceneToUpdate.update(updateLength);
                }
                sceneToUpdate.render(now);
            }

            try {
                long timeSinceLastFrameStart = System.nanoTime() - now;
                long gameLoopSleepTime = (SIXTY_PER_SECOND - timeSinceLastFrameStart) / ONE_MILLION;

                if (gameLoopSleepTime > 0) {
                    Thread.sleep(gameLoopSleepTime);
                }

            } catch (InterruptedException theException) {
                Thread.currentThread().interrupt();
                System.out.println("Game loop interrupted " + theException.getMessage());

                myIsRunning = false;
            }
        }
    }

    public int getGuiScale() {
        return GUI_SCALE;
    }

    public void togglePause() {
        myIsPaused.set(!myIsPaused.get());
        System.out.println("Game Pause Toggled.");
    }
}