// File: src/com/yourgame/model/TitleScreenLogic.java
package drippyspelunk.model.menu;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * The Logic for title screen. Not required now, but later for a more complex title. (Loads)
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class TitleScreenLogic {
    private final PropertyChangeSupport support;
    private String gameTitle;

    public static final String GAME_TITLE_PROPERTY = "gameTitle";

    public TitleScreenLogic() {
        this.support = new PropertyChangeSupport(this);
        this.gameTitle = "Drippy Spelunk"; // Default title
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }

    // --- Getters and Setters ---
    public String getGameTitle() {
        return gameTitle;
    }

    public void setGameTitle(String gameTitle) {
        String oldTitle = this.gameTitle;
        this.gameTitle = gameTitle;
        support.firePropertyChange(GAME_TITLE_PROPERTY, oldTitle, gameTitle);
    }
}