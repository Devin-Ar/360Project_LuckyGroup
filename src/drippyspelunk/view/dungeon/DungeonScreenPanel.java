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
 * @version 1.5
 */
public class DungeonScreenPanel extends JPanel implements PropertyChangeListener {

    private final DungeonScreen myDungeonScreen;
    private final CombatOverlay myCombatOverlay;
    private final MiniMapPanel myMiniMapPanel;

    public DungeonScreenPanel(final DungeonCrawlerLogic theLogic,
                              final int theGuiScale,
                              final int theGameViewLogicalWidth,
                              final int theGameViewLogicalHeight,
                              final int theMiniMapPanelWidth,
                              final int theMiniMapPanelHeight,
                              final int thePlayerInformationPanelWidth,
                              final int thePlayerInformationPanelHeight,
                              final int theControlsPanelWidth,
                              final int theControlsPanelHeight) {

        super(new BorderLayout());

        theLogic.addPropertyChangeListener(this);

        myDungeonScreen = new DungeonScreen(theLogic, theGameViewLogicalWidth, theGameViewLogicalHeight, theGuiScale);

        myCombatOverlay = new CombatOverlay(theLogic, theGuiScale);
        myCombatOverlay.setBounds(0, 0, theGameViewLogicalWidth, theGameViewLogicalHeight);
        myCombatOverlay.setVisible(false);
        myDungeonScreen.add(myCombatOverlay, JLayeredPane.MODAL_LAYER);

        add(myDungeonScreen, BorderLayout.CENTER);

        final JPanel leftPanel = new JPanel(new BorderLayout());

        // Create minimap with logic reference
        myMiniMapPanel = new MiniMapPanel(theMiniMapPanelWidth, theMiniMapPanelHeight, theLogic);
        leftPanel.add(myMiniMapPanel, BorderLayout.NORTH);

        // Pass the logic to PlayerInformationPanel so it can display inventory
        leftPanel.add(new PlayerInformationPanel(thePlayerInformationPanelWidth, thePlayerInformationPanelHeight, theLogic), BorderLayout.CENTER);
        add(leftPanel, BorderLayout.WEST);

        add(new PlayerControlsPanel(theControlsPanelWidth, theControlsPanelHeight), BorderLayout.EAST);
    }

    public DungeonScreen getDungeonScreen() {
        return myDungeonScreen;
    }

    /**
     * Gets the minimap panel for external grid setting
     */
    public MiniMapPanel getMiniMapPanel() {
        return myMiniMapPanel;
    }

    @Override
    public void propertyChange(final PropertyChangeEvent theEvent) {
        final String propertyName = theEvent.getPropertyName();

        if (DungeonCrawlerLogic.COMBAT_STATE_CHANGED_PROPERTY.equals(propertyName)) {
            final boolean inCombat = (Boolean) theEvent.getNewValue();
            if (myCombatOverlay != null) {
                myCombatOverlay.setVisible(inCombat);
            }
        }
    }

    public void render(final long theCurrentTime) {
        repaint();
    }
}