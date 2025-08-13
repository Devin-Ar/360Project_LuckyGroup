package drippyspelunk.view.dungeon;

import drippyspelunk.controller.input.DungeonCrawlerController;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic;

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
 * @author Mark Malyshev
 * @version 1.7
 */
public class DungeonScreenPanel extends JPanel implements PropertyChangeListener {

    private final DungeonScreen myDungeonScreen;
    private final MiniMapPanel myMiniMapPanel;
    private final PlayerControlsPanel myPlayerControlsPanel;

    public DungeonScreenPanel(final DungeonCrawlerLogic theLogic,
                              final DungeonCrawlerController theController, // New parameter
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
        add(myDungeonScreen, BorderLayout.CENTER);

        final JPanel leftPanel = new JPanel(new BorderLayout());

        final int miniMapScaledWidth = theMiniMapPanelWidth * theGuiScale;
        final int miniMapScaledHeight = theMiniMapPanelHeight * theGuiScale;
        myMiniMapPanel = new MiniMapPanel(miniMapScaledWidth, miniMapScaledHeight, theLogic);
        leftPanel.add(myMiniMapPanel, BorderLayout.NORTH);

        final int playerInfoScaledWidth = thePlayerInformationPanelWidth * theGuiScale;
        final int playerInfoScaledHeight = thePlayerInformationPanelHeight * theGuiScale;
        leftPanel.add(new PlayerInformationPanel(playerInfoScaledWidth, playerInfoScaledHeight, theLogic, theController, theGuiScale), BorderLayout.CENTER);
        add(leftPanel, BorderLayout.WEST);

        final int controlsScaledWidth = theControlsPanelWidth * theGuiScale;
        final int controlsScaledHeight = theControlsPanelHeight * theGuiScale;
        myPlayerControlsPanel = new PlayerControlsPanel(controlsScaledWidth, controlsScaledHeight, theLogic, theGuiScale);
        add(myPlayerControlsPanel, BorderLayout.EAST);
    }

    public DungeonScreen getDungeonScreen() {
        return myDungeonScreen;
    }

    public PlayerControlsPanel getPlayerControlsPanel() {
        return myPlayerControlsPanel;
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
            myDungeonScreen.getCombatOverlay().setVisible(inCombat);
        }
    }

    public void render(final long theCurrentTime) {
        repaint();
    }
}