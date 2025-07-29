package drippyspelunk.controller.core;

import drippyspelunk.controller.input.IController;
import drippyspelunk.controller.states.IState;
import drippyspelunk.view.ApplicationWindow;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * The driver of the program. Acts as the manager of the application. This class is responsible for
 * initializing and managing the application window, controlling the game loop, and handling state transitions.
 * It implements the {@link Runnable} interface to run the game logic in a separate thread.
 *
 * @author Devin Arroyo
 * @version 1.6
 */
public class ProgramDriver implements Runnable {

    /**
     * A temporary variable to represent a potential GUI scale. This constant defines a scaling factor
     * for graphical user interface elements.
     */
    private static final int GUI_SCALE = 2;

    /**
     * An integer representing 1,000,000. This constant is used for converting nanoseconds to milliseconds
     * when calculating sleep times for the game loop.
     */
    private static final int ONE_MILLION = 1000000;

    /**
     * An integer representing 60 FPS.
     */
    private static final long SIXTY_PER_SECOND = 1000000000 / 60;

    /**
     * The application window of the program. Holds all visual elements.
     */
    private final ApplicationWindow myApplicationWindow;

    /**
     * The current controller of the program.
     */
    private IController myCurrentController;

    /**
     * The thread that runs the game logic.
     */
    private Thread myLogicThread;

    /**
     * A variable that represents if the game thread is running.
     */
    private volatile boolean myIsRunning = false;

    /**
     * The current state of the program.
     */
    private volatile IState myCurrentState;

    /**
     * A variable that represents if the game is paused.
     */
    private final AtomicBoolean myIsPaused = new AtomicBoolean(false);

    /**
     * A temporary variable that represents if the game window should be decorated.
     */
    boolean myIsUndecorated = false;

    /**
     * The constructor for the program driver. Creates a new application window.
     */
    public ProgramDriver() {
        myApplicationWindow = new ApplicationWindow(myIsUndecorated);
    }

    /**
     * Switches the current state to a new state.
     *
     * @param theNewState
     */
    public void updateWindowContent(final IState theNewState) {
        stop();

        if (myCurrentState != null) {
            myCurrentState.dispose();
            myCurrentState = null;
        }

        if (myCurrentController != null) {
            myApplicationWindow.removeCurrentKeyListener(myCurrentController); // Changed method call
        }

        myCurrentController = theNewState.getController();
        myApplicationWindow.updateContent(theNewState, myCurrentController); // Changed method call
        myCurrentState = theNewState;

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

            IState sceneToUpdate = myCurrentState;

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

    public boolean isPaused() { // New method to query pause state
        return myIsPaused.get();
    }
}