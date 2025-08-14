package drippyspelunk.model.menu;

import drippyspelunk.controller.config.ConfigManager;
import drippyspelunk.controller.database.DatabaseManager;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Character;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.IOException;
import java.util.List;

/**
 * The logic for the title screen.
 *
 * @author Devin Arroyo
 * @version 1.3
 */
public class TitleScreenLogic {

    public static final String GAME_TICK_PROPERTY = "gameTick";
    public static final String SETTINGS_APPLIED_PROPERTY = "settingsApplied";

    private final PropertyChangeSupport myPCS = new PropertyChangeSupport(this);
    private SettingsData myCurrentSettings;
    private Character mySelectedCharacter;

    public TitleScreenLogic() {
        loadCurrentSettings();
    }

    public void applyAndSaveSettings(final SettingsData theNewSettings) {
        try {
            ConfigManager.getInstance().setValue("Scene", "gui_scale", String.valueOf(theNewSettings.getGuiScale()));
            ConfigManager.getInstance().setValue("Scene", "undecorated", String.valueOf(theNewSettings.isUndecorated()));
            ConfigManager.getInstance().setValue("Audio", "music", String.valueOf(theNewSettings.getMusicVolume()));
            ConfigManager.getInstance().setValue("Audio", "sfx", String.valueOf(theNewSettings.getSfxVolume()));
            ConfigManager.getInstance().setValue("Audio", "ui", String.valueOf(theNewSettings.getUiVolume()));
            ConfigManager.getInstance().setValue("Scene", "difficulty", String.valueOf(theNewSettings.getDifficulty()));

            final SettingsData oldSettings = myCurrentSettings;
            myCurrentSettings = theNewSettings;
            myPCS.firePropertyChange(SETTINGS_APPLIED_PROPERTY, oldSettings, myCurrentSettings);

        } catch (final IOException exception) {
            System.err.println("Failed to save settings " + exception.getMessage());
        }
    }

    public SettingsData getCurrentSettings() {
        return myCurrentSettings;
    }

    public void loadCurrentSettings() {
        final ConfigManager config = ConfigManager.getInstance();
        myCurrentSettings = new SettingsData(
                config.getInt("Scene", "gui_scale", 1),
                config.getBoolean("Scene", "undecorated", false),
                config.getFloat("Audio", "music", 0.8f),
                config.getFloat("Audio", "sfx", 0.8f),
                config.getFloat("Audio", "ui", 0.8f),
                config.getInt("Scene", "difficulty", 1)
        );
    }

    public List<Character> getAvailableCharacters() {
        DatabaseManager dbManager = DatabaseManager.getMyInstance();
        return dbManager.getCharactersByType(Character.CharacterType.PLAYER);
    }

    public void setSelectedCharacter(Character theCharacter) {
        mySelectedCharacter = theCharacter;
    }

    public Character getSelectedCharacter() {
        return mySelectedCharacter;
    }

    public void addPropertyChangeListener(final PropertyChangeListener theListener) {
        myPCS.addPropertyChangeListener(theListener);
    }

    public void removePropertyChangeListener(final PropertyChangeListener theListener) {
        myPCS.removePropertyChangeListener(theListener);
    }
}