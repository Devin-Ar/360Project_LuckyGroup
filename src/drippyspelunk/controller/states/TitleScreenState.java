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
 * @version 1.4
 */
public class TitleScreenState implements IState {

    private TitleScreenLogic myLogic;
    private TitleScreenView myView;
    private TitleScreenController myController;
    private StateManager myStateManager;
    private JPanel myFullPanel;

    public TitleScreenState(final StateManager theStateManager, final int theGuiScale) {
        myLogic = new TitleScreenLogic();
        myStateManager = theStateManager;
        myView = new TitleScreenView(myLogic, 640 * theGuiScale, 360 * theGuiScale, theGuiScale);
        myController = new TitleScreenController(theStateManager, myLogic, myView);
        myView.setActionListener(myController);

        myLogic.addPropertyChangeListener(myController);


        myFullPanel = new JPanel(new BorderLayout());
        myFullPanel.add(myView, BorderLayout.CENTER);
    }

    @Override
    public void init() {
        System.out.println("Title Screen Initialized");
    }

    @Override
    public void activate() {
        System.out.println("Title Screen Activated");
    }

    @Override
    public void dispose() {
        System.out.println("Disposing Title Screen");
        myLogic.removePropertyChangeListener(myController);
        myLogic = null;
        myView = null;
        myController = null;
        myStateManager = null;
        myFullPanel = null;
        System.out.println("Title Screen Disposed");
    }

    @Override
    public void update(final long theCurrentTime) {
    }

    @Override
    public void render(final long theCurrentTime) {
        myView.render(theCurrentTime);    }

    @Override
    public IController getController() {
        return myController;
    }

    @Override
    public JComponent getSceneUI() {
        return myFullPanel;
    }
}