package drippyspelunk.view;

import drippyspelunk.controller.states.IState;
import drippyspelunk.controller.input.IController;

import javax.swing.*;
import java.awt.*;

/**
 * A separated application window. For MVC
 *
 * @author Devin Arroyo
 * @version 1.1
 */
public class ApplicationWindow {

    private final JFrame myFrame;

    public ApplicationWindow(boolean theIsUnDecorated) {
        myFrame = new JFrame("Drippy Spelunk");
        myFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        myFrame.setUndecorated(theIsUnDecorated);
        myFrame.setVisible(true);
    }

    public void updateContent(final IState theNewScene, IController theNewController) {
        SwingUtilities.invokeLater(() -> {
            myFrame.getContentPane().removeAll();

            JComponent sceneUI = theNewScene.getSceneUI();
            if (sceneUI != null) {
                myFrame.add(sceneUI, BorderLayout.CENTER);
            } else {
                System.out.println("Error: Scene " + theNewScene.getClass().getSimpleName() + " returned null for getSceneUI().");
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
}