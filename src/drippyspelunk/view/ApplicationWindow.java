package drippyspelunk.view;

import drippyspelunk.controller.states.IState;
import drippyspelunk.controller.input.IController;

import javax.swing.*;
import java.awt.*;

/**
 * A separated application window. For MVC
 *
 * @author Devin Arroyo
 * @version 1.2
 */
public class ApplicationWindow {

    private final JFrame myFrame;

    public ApplicationWindow(boolean theIsUndecorated) {
        myFrame = new JFrame("Drippy Spelunk");
        myFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        myFrame.setUndecorated(theIsUndecorated);
        myFrame.setVisible(true);
        myFrame.setResizable(false);
    }

    public void updateContent(final IState theNewScene, IController theNewController, boolean theIsUndecorated) {
        SwingUtilities.invokeLater(() -> {
            setUndecorated(theIsUndecorated);

            // Now, update the content
            myFrame.getContentPane().removeAll();

            JComponent sceneUI = theNewScene.getSceneUI();
            if (sceneUI != null) {
                myFrame.add(sceneUI, BorderLayout.CENTER);
            } else {
                System.out.println("Error: Scene " + theNewScene.getClass().getSimpleName() + " returned null for getView().");
            }

            if (theNewController != null) {
                myFrame.addKeyListener(theNewController);
                myFrame.setFocusable(true);
                myFrame.requestFocusInWindow();
            } else {
                System.out.println("Error: Scene " + theNewScene.getClass().getSimpleName() + " returned null for getController().");
            }

            myFrame.revalidate();
            myFrame.pack();
            myFrame.setLocationRelativeTo(null);
            myFrame.repaint();
        });
    }

    public void removeCurrentKeyListener(IController theController) {
        if (theController != null) {
            myFrame.removeKeyListener(theController);
        }
    }

    /**
     * Toggles the application between undecorated and decorated mode.
     *
     * @param theIsUndecorated true to enable undecorated, false for decorated.
     */
    public void setUndecorated(boolean theIsUndecorated) {
        if (myFrame.isUndecorated() == theIsUndecorated) {
            return;
        }

        myFrame.dispose();
        myFrame.setUndecorated(theIsUndecorated);
        myFrame.pack();
        myFrame.setLocationRelativeTo(null);
        myFrame.setVisible(true);
        myFrame.requestFocusInWindow();
    }
}