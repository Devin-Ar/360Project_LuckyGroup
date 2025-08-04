package drippyspelunk.view.dungeon;

import drippyspelunk.model.dungeon.DungeonCrawlerLogic;

import javax.swing.*;
import java.awt.*;

/**
 * The view of the dungeon crawler. Now a layered panel for drawing different elements.
 * It coordinates different visual layers, delegating game content drawing to DungeonCrawlerContentPanel.
 *
 * @author Devin Arroyo
 * @version 1.7
 */
public class DungeonScreen extends JLayeredPane { // Renamed class

    private static final int WALL_OFFSCREEN_AMOUNT = 28;

    private final DungeonOverlayPanel myOverlayPanel;

    public DungeonScreen(DungeonCrawlerLogic theLogic, int theLogicalWidth, int theLogicalHeight, int theGuiScale) {

        setPreferredSize(new Dimension(theLogicalWidth, theLogicalHeight));
        setOpaque(true);
        setBackground(Color.DARK_GRAY.darker().darker());

        DungeonContentPanel gameContentPanel = new DungeonContentPanel(theLogic, theGuiScale, WALL_OFFSCREEN_AMOUNT);
        gameContentPanel.setBounds(0, 0, theLogicalWidth, theLogicalHeight);
        add(gameContentPanel, JLayeredPane.DEFAULT_LAYER);

        myOverlayPanel = new DungeonOverlayPanel(theLogicalWidth, theLogicalHeight);
        myOverlayPanel.setBounds(0, 0, theLogicalWidth, theLogicalHeight);
        myOverlayPanel.setVisible(false);
        add(myOverlayPanel, JLayeredPane.PALETTE_LAYER);
    }

    public void toggleOverlayVisibility() {
        myOverlayPanel.setVisible(!myOverlayPanel.isVisible());
        myOverlayPanel.repaint();
    }
}