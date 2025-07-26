// File: src/com/yourgame/model/TitleScreenLogic.java
package drippyspelunk.model.menu;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * The Logic for title screen. Not required now, but later for a more complex title. (Loads)
 *
 * @author Devin Arroyo
 * @version 1.1
 */
public class TitleScreenLogic {
    private final PropertyChangeSupport myPCS = new PropertyChangeSupport(this);
    private final String myGameTitle;

    public static final String GAME_TITLE_PROPERTY = "gameTitle";

    public TitleScreenLogic() {
        myGameTitle = "Drippy Spelunk";
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        myPCS.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        myPCS.removePropertyChangeListener(listener);
    }

    // --- Getters and Setters ---
    public String getGameTitle() {
        return myGameTitle;
    }

}