package drippyspelunk.controller.states;

import drippyspelunk.controller.core.StateManager;
import drippyspelunk.controller.input.IController;
import drippyspelunk.controller.input.TitleScreenController;
import drippyspelunk.model.menu.TitleScreenLogic;
import drippyspelunk.view.title.TitleScreenView;

import javax.swing.*;
import java.awt.*;

/**
 * State of title screen. Allows future changes.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.5
 */
public class TitleScreenState implements IState {

    private final StateManager myStateManager;
    private final int myGuiScale;


    private TitleScreenLogic myLogic;
    private TitleScreenView myView;
    private TitleScreenController myController;
    private JPanel myFullPanel;

    public TitleScreenState(final StateManager theStateManager, final int theGuiScale) {
        myStateManager = theStateManager;
        myGuiScale = theGuiScale;
    }

    @Override
    public void init() {
        myLogic = new TitleScreenLogic();
        myView = new TitleScreenView(myLogic, 640, 360, myGuiScale);
        myController = new TitleScreenController(myStateManager, myLogic, myView);
        myView.setActionListener(myController);

        myLogic.addPropertyChangeListener(myController);


        myFullPanel = new JPanel(new BorderLayout());
        myFullPanel.add(myView, BorderLayout.CENTER);
        System.out.println("Title Screen Initialized");
    }

    @Override
    public void activate() {
        System.out.println("Title Screen Activated");
    }

    @Override
    public void dispose() {
        System.out.println("Disposing Title Screen");
        if (myLogic != null && myController != null) {
            myLogic.removePropertyChangeListener(myController);
        }
        myLogic = null;
        myView = null;
        myController = null;
        myFullPanel = null;
        System.out.println("Title Screen Disposed");
    }

    @Override
    public void update(final long theCurrentTime) {
    }

    @Override
    public void render(final long theCurrentTime) {
        if (myView != null) {
            myView.render(theCurrentTime);
        }
    }

    @Override
    public IController getController() {
        return myController;
    }

    @Override
    public JComponent getSceneUI() {
        return myFullPanel;
    }
}