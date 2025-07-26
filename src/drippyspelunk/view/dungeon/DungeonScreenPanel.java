package drippyspelunk.view.dungeon;

import drippyspelunk.model.dungeon.DungeonCrawlerLogic;

import javax.swing.*;
import java.awt.*;

/**
 * A panel that composes the various view components for the Dungeon Screen,
 * including the main game view, minimap, player information, and controls.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class DungeonScreenPanel extends JPanel {

    private final DungeonScreen myDungeonScreen; // Now private to DungeonScreenPanel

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

        myDungeonScreen = new DungeonScreen(theLogic, theGameViewLogicalWidth, theGameViewLogicalHeight, theGuiScale);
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
}