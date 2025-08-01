
package drippyspelunk.view.dungeon;

import drippyspelunk.model.dungeon.DungeonCrawlerLogic;
import drippyspelunk.view.combat.CombatOverlay;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * A panel that composes the various view components for the Dungeon Screen,
 * including the main game view, minimap, player information, and controls.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.1
 */
public class DungeonScreenPanel extends JPanel implements PropertyChangeListener {

    private final DungeonScreen myDungeonScreen;
    private CombatOverlay myCombatOverlay;
    private DungeonCrawlerLogic myLogic;

    public DungeonScreenPanel(DungeonCrawlerLogic theLogic,
                              int theGuiScale,
                              int theGameViewLogicalWidth,
                              int theGameViewLogicalHeight,
                              int miniMapPanelWidth,
                              int miniMapPanelHeight,
                              int playerInformationPanelWidth,
                              int playerInformationPanelHeight,
                              int controlsPanelWidth,
                              int controlsPanelHeight) {

        super(new BorderLayout());

        myLogic = theLogic;
        theLogic.addPropertyChangeListener(this);

        myDungeonScreen = new DungeonScreen(theLogic, theGameViewLogicalWidth, theGameViewLogicalHeight, theGuiScale);

        // Create and add combat overlay to the dungeon screen
        myCombatOverlay = new CombatOverlay(theLogic, theGuiScale);
        myCombatOverlay.setBounds(0, 0, theGameViewLogicalWidth, theGameViewLogicalHeight);
        myCombatOverlay.setVisible(false);
        myDungeonScreen.add(myCombatOverlay, JLayeredPane.MODAL_LAYER);

        add(myDungeonScreen, BorderLayout.CENTER);

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(new MiniMapPanel(miniMapPanelWidth, miniMapPanelHeight), BorderLayout.NORTH);
        leftPanel.add(new PlayerInformationPanel(playerInformationPanelWidth, playerInformationPanelHeight), BorderLayout.CENTER);
        add(leftPanel, BorderLayout.WEST);

        add(new PlayerControlsPanel(controlsPanelWidth, controlsPanelHeight), BorderLayout.EAST);
    }

    public DungeonScreen getDungeonScreen() {
        return myDungeonScreen;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (evt.getPropertyName().equals(DungeonCrawlerLogic.CURRENT_ROOM_PROPERTY) ||
                evt.getPropertyName().equals(DungeonCrawlerLogic.GAME_TICK_PROPERTY) ||
                evt.getPropertyName().equals(DungeonCrawlerLogic.PLAYER_POSITION_PROPERTY)
        ) {
            myDungeonScreen.repaint();
        }

        // Handle combat state changes
        if (DungeonCrawlerLogic.COMBAT_STATE_CHANGED_PROPERTY.equals(evt.getPropertyName())) {
            boolean inCombat = (Boolean) evt.getNewValue();
            if (myCombatOverlay != null) {
                myCombatOverlay.setVisible(inCombat);
                myDungeonScreen.repaint();
            }
        }
    }

    public void render(long currentTime) {
        repaint();
    }
}