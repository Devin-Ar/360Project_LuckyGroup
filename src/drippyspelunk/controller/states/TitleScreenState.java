package drippyspelunk.controller.states;

import drippyspelunk.controller.audio.AudioManager;
import drippyspelunk.controller.core.StateManager;
import drippyspelunk.controller.input.IController;
import drippyspelunk.controller.input.TitleScreenController;
import drippyspelunk.model.menu.TitleScreenLogic;
import drippyspelunk.view.title.TitleScreenView;
import drippyspelunk.view.title.TitleExpandedMenu;

import javax.swing.*;
import java.awt.*;

/**
 * State of title screen. Allows future changes.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.3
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
        myController = new TitleScreenController(theStateManager, this);
        myView = new TitleScreenView(myLogic, myController, 640 * theGuiScale, 360 * theGuiScale);
        myLogic.addPropertyChangeListener(myView);

        myFullPanel = new JPanel(new BorderLayout());
        myFullPanel.add(myView, BorderLayout.CENTER);
    }

    public void showPanel(final TitleExpandedMenu.PanelType thePanelType) {
        myView.showPanel(thePanelType);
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
        myLogic.removePropertyChangeListener(myView);
        myLogic = null;
        myView = null;
        myController = null;
        myStateManager = null;
        myFullPanel = null;
        System.out.println("Title Screen Disposed");
    }

    public void applySettings() {
        final int guiScale = myView.getExpandedMenu().getGuiScaleValue();
        final boolean undecorated = myView.getExpandedMenu().getUndecoratedValue();
        final float musicVolume = myView.getExpandedMenu().getMusicSliderValue();
        final float sfxVolume = myView.getExpandedMenu().getSfxSliderValue();
        final float uiVolume = myView.getExpandedMenu().getUiSliderValue();

        myLogic.applyAndSaveSettings(guiScale, undecorated, musicVolume, sfxVolume, uiVolume);

        AudioManager.initialize();
        myStateManager.reinitializeTitleScreen();
    }

    @Override
    public void update(final long theCurrentTime) {
    }

    @Override
    public void render(final long theCurrentTime) {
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