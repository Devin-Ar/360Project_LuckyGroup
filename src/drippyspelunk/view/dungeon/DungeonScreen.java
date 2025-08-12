package drippyspelunk.view.dungeon;

import drippyspelunk.model.dungeon.DungeonCrawlerLogic;

import javax.swing.*;
import java.awt.*;

/**
 * The view of the dungeon crawler. Now a layered panel for drawing different elements.
 * It coordinates different visual layers, delegating game content drawing to DungeonCrawlerContentPanel.
 *
 * @author Devin Arroyo
 * @version 1.11
 */
public class DungeonScreen extends JLayeredPane {

    private static final int WALL_OFFSCREEN_AMOUNT = 28;

    private final DungeonContentPanel myGameContentPanel;
    private final DungeonOverlayPanel myOverlayPanel;
    private final CombatOverlay myCombatOverlay;

    public DungeonScreen(final DungeonCrawlerLogic theLogic, final int theLogicalWidth, final int theLogicalHeight, final int theGuiScale) {
        final int scaledWidth = theLogicalWidth * theGuiScale;
        final int scaledHeight = theLogicalHeight * theGuiScale;

        setPreferredSize(new Dimension(scaledWidth, scaledHeight));
        setOpaque(true);
        setBackground(Color.PINK.darker());

        myGameContentPanel = new DungeonContentPanel(theLogic, theGuiScale, WALL_OFFSCREEN_AMOUNT);
        myGameContentPanel.setBounds(0, 0, scaledWidth, scaledHeight);
        add(myGameContentPanel, JLayeredPane.DEFAULT_LAYER);

        myCombatOverlay = new CombatOverlay(theGuiScale);
        myCombatOverlay.setBounds(0, 0, scaledWidth, scaledHeight);
        myCombatOverlay.setVisible(false);
        add(myCombatOverlay, JLayeredPane.PALETTE_LAYER);

        myOverlayPanel = new DungeonOverlayPanel(theLogicalWidth, theLogicalHeight, theGuiScale);
        myOverlayPanel.setBounds(0, 0, scaledWidth, scaledHeight);
        myOverlayPanel.setVisible(false);
        add(myOverlayPanel, JLayeredPane.MODAL_LAYER);
    }

    public void toggleOverlayVisibility() {
        myOverlayPanel.setVisible(!myOverlayPanel.isVisible());
    }

    public DungeonContentPanel getDungeonContentPanel() {
        return myGameContentPanel;
    }

    public DungeonOverlayPanel getOverlayPanel() {
        return myOverlayPanel;
    }

    public CombatOverlay getCombatOverlay() {
        return myCombatOverlay;
    }
}