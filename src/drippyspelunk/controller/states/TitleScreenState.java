package drippyspelunk.controller.states;


import drippyspelunk.audio.*;
import drippyspelunk.controller.core.StateManager;
import drippyspelunk.controller.input.IController;
import drippyspelunk.controller.input.TitleScreenController;
import drippyspelunk.model.menu.TitleScreenLogic;
import drippyspelunk.view.TitleScreenView;

import javax.swing.*;
import java.awt.*;

/**
 * State of title screen. Allows future changes.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class TitleScreenState implements IState {

    private TitleScreenLogic myLogic;
    private TitleScreenView myView;
    private TitleScreenController myController;
    private StateManager gameStateManager;
    private JPanel myFullPanel;

    public TitleScreenState(StateManager theStateManager, int theGuiScale) {
        this.myLogic = new TitleScreenLogic();
        this.myView = new TitleScreenView(this.myLogic, 640 * theGuiScale, 360 * theGuiScale);
        this.gameStateManager = theStateManager;
        this.myController = new TitleScreenController(this.myLogic, this.myView, this.gameStateManager);
        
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
        AudioManager.playMusicForState(GameState.TITLE_SCREEN);
    }

    @Override
    public void deactivate() {
        System.out.println("Title Screen Deactivated");
    }

    @Override
    public void dispose() {
        System.out.println("Disposing Title Screen");
        myLogic.removePropertyChangeListener(myView);
        myLogic = null;
        myView = null;
        myController = null;
        gameStateManager = null;
        myFullPanel = null;
        System.out.println("Title Screen Disposed");
    }

    @Override
    public void update(long theCurrentTime) {
    }

    @Override
    public void render(long theCurrentTime) {
        myView.render(theCurrentTime);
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