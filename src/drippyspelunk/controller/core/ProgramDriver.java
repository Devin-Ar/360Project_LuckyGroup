package drippyspelunk.controller.core;

import drippyspelunk.controller.input.IController;
import drippyspelunk.controller.states.IState;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// For the intents of this early concept, I am using console output for error logs.

/**
 * The driver of the program. Handles the application so things like framerate and multithreading exist.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class ProgramDriver implements Runnable {

    private static final int GUI_SCALE = 2;
    private static final int ONE_MILLION = 1000000;
    private static final long SIXTY_PER_SECOND = 1000000000 / 60;

    private IController myCurrentController;
    private JFrame myFrame; //This should probably be a separate class call. MVC violation.
    private Thread myLogicThread;
    private volatile boolean myIsRunning = false;
    private volatile IState myCurrentScene;

    public ProgramDriver() {
        initWindow();
    }

    private void initWindow() {

        myFrame = new JFrame("DrippySpelunkRuntime");
        myFrame.setResizable(true);
        myFrame.setUndecorated(true);

        // This stops the extra thread when the window is closed.
        myFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent theEvent) {

                stop();

                if (myCurrentScene != null) {
                    myCurrentScene.dispose();
                }

                myFrame.dispose();
                System.exit(0);
            }
        });

        myFrame.setVisible(true);
    }

    public void updateWindowContent(final IState newScene) {

        // Stop the game thread before switching scenes to prevent updating the old scene.
        stop();

        // Dispose of the old scene AFTER the game thread has stopped using it.
        if (this.myCurrentScene != null) {
            this.myCurrentScene.dispose();
            this.myCurrentScene = null;
        }

        SwingUtilities.invokeLater(() -> {

            myFrame.getContentPane().removeAll();
            JComponent sceneUI = newScene.getSceneUI();

            // Checks that the scene being added is valid. Console error if not.
            if (sceneUI != null) {
                myFrame.add(sceneUI, BorderLayout.CENTER);
            } else {
                System.out.println("Error: Scene " + newScene.getClass().getSimpleName() + " returned null for getSceneUI().");
            }

            // Remove old controller
            if (myCurrentController != null) {
                myFrame.removeKeyListener(myCurrentController);
            }

            this.myCurrentController = newScene.getController();

            // Ensure new controller is added. Console error if not.
            if (this.myCurrentController != null) {
                myFrame.addKeyListener(this.myCurrentController);
                myFrame.setFocusable(true);
                myFrame.requestFocusInWindow();
            } else {
                System.out.println("Error: Scene " + newScene.getClass().getSimpleName() + " returned null for getController().");
            }

            // Add the new scene only if the old scene is properly eliminated.
            this.myCurrentScene = newScene;

            myFrame.revalidate();
            myFrame.pack();
            myFrame.repaint();

            // Start the game thread ONLY AFTER the new scene is fully set up. Multithreading moment.
            start();
        });
    }

    public synchronized void start() {

        // If is already running, do nothing.
        if (myIsRunning) return;

        myIsRunning = true;

        // Multithreading stuff
        myLogicThread = new Thread(this, "GameLoopThread");
        myLogicThread.start();
        System.out.println("ProgramDriver started.");
    }

    public synchronized void stop() {

        // If stopped, do nothing.
        if (!myIsRunning) return;

        myIsRunning = false;

        // This took a lot of time. Makes sure the thread stops.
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

            // Don't update null or not current scenes
            IState sceneToUpdate = myCurrentScene;

            if (sceneToUpdate != null) {
                // Update independently for frame independence
                sceneToUpdate.update(updateLength);
                sceneToUpdate.render(now);
            }

            // An attempt to prevent the game from calculating more than it needs to
            try {
                // Time spent on update/render.
                long timeSinceLastFrameStart = System.nanoTime() - now;
                // to ms.
                long gameLoopSleepTime = (SIXTY_PER_SECOND - timeSinceLastFrameStart) / ONE_MILLION;

                // Frame regulation.
                if (gameLoopSleepTime > 0) {
                    Thread.sleep(gameLoopSleepTime);
                }

                // Handles ^ if it is interrupted.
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
}