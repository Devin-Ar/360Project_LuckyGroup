package drippyspelunk.view.dungeon;

import drippyspelunk.model.dungeon.DungeonCrawlerLogic;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * The view of the dungeon crawler. Now a layered panel for drawing different elements.
 * It coordinates different visual layers, delegating game content drawing to DungeonCrawlerContentPanel.
 *
 * @author Devin Arroyo
 * @version 1.6
 */
public class DungeonScreen extends JLayeredPane implements PropertyChangeListener { // Renamed class

    private static final int WALL_OFFSCREEN_AMOUNT = 28;

    private final DungeonContentPanel myGameContentPanel;
    private final DungeonOverlayPanel myOverlayPanel;

    public DungeonScreen(DungeonCrawlerLogic theLogic, int logicalWidth, int logicalHeight, int theGuiScale) {
        theLogic.addPropertyChangeListener(this);

        setPreferredSize(new Dimension(logicalWidth, logicalHeight));
        setOpaque(true);
        setBackground(Color.DARK_GRAY.darker().darker());

        myGameContentPanel = new DungeonContentPanel(theLogic, theGuiScale, WALL_OFFSCREEN_AMOUNT);
        myGameContentPanel.setBounds(0, 0, logicalWidth, logicalHeight);
        add(myGameContentPanel, JLayeredPane.DEFAULT_LAYER);

        myOverlayPanel = new DungeonOverlayPanel(logicalWidth, logicalHeight, theGuiScale, "Drippy Spelunk");
        myOverlayPanel.setBounds(0, 0, logicalWidth, logicalHeight);
        myOverlayPanel.setVisible(false);
        add(myOverlayPanel, JLayeredPane.PALETTE_LAYER);
    }

    public void toggleOverlayVisibility() {
        myOverlayPanel.setVisible(!myOverlayPanel.isVisible());
        myOverlayPanel.repaint();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (evt.getPropertyName().equals(DungeonCrawlerLogic.CURRENT_ROOM_PROPERTY) ||
                evt.getPropertyName().equals(DungeonCrawlerLogic.GAME_TICK_PROPERTY) ||
                evt.getPropertyName().equals(DungeonCrawlerLogic.PLAYER_POSITION_PROPERTY)
        ) {
            myGameContentPanel.repaint();
        }
    }

    public void render(long currentTime) {
        repaint();
    }
}