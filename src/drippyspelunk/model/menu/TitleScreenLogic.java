package drippyspelunk.model.menu;

import drippyspelunk.controller.config.ConfigManager;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.IOException;

/**
 * The Logic for title screen. Not required now, but later for a more complex title. (Loads)
 *
 * @author Devin Arroyo
 * @version 1.2
 */
public class TitleScreenLogic {

    public static final String GAME_TICK_PROPERTY = "gameTick";
    public static final String SETTINGS_APPLIED_PROPERTY = "settingsApplied";

    private final PropertyChangeSupport myPCS = new PropertyChangeSupport(this);

    public TitleScreenLogic() {

    }

    public void applyAndSaveSettings(final int theGuiScale, final boolean theUndecorated,
                                     final float theMusicVolume, final float theSfxVolume, final float theUiVolume) {
        ConfigManager config = ConfigManager.getInstance();
        try {
            config.setValue("Scene", "gui_scale", String.valueOf(theGuiScale));
            config.setValue("Scene", "undecorated", String.valueOf(theUndecorated));
            config.setValue("Audio", "music", String.valueOf(theMusicVolume));
            config.setValue("Audio", "sfx", String.valueOf(theSfxVolume));
            config.setValue("Audio", "ui", String.valueOf(theUiVolume));
            myPCS.firePropertyChange(SETTINGS_APPLIED_PROPERTY, false, true);
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }

    public void update(long theElapsedTime) {
        myPCS.firePropertyChange(GAME_TICK_PROPERTY, null, null);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        myPCS.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        myPCS.removePropertyChangeListener(listener);
    }
}