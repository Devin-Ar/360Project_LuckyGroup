package drippyspelunk.view.dungeon;

import drippyspelunk.model.dungeon.DungeonCrawlerLogic;
import drippyspelunk.model.dungeon.entity.GameObject;
import drippyspelunk.model.dungeon.entity.asset.*;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * A panel responsible for drawing the game content (dungeon, characters, items, background)
 * within the DungeonCrawlerView's layered pane.
 *
 * @author Devin Arroyo
 * @author Mark Malyshev
 * @version 1.2
 */
public class DungeonContentPanel extends JPanel { // Class name changed

    private final DungeonCrawlerLogic myModel;
    private final int myGuiScale;
    private final int myWallOffscreenAmount;

    public DungeonContentPanel(DungeonCrawlerLogic theLogic, int theGuiScale, int theWallOffscreenAmount) {
        myModel = theLogic;
        myGuiScale = theGuiScale;
        myWallOffscreenAmount = theWallOffscreenAmount;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        int globalYOffset = myWallOffscreenAmount * myGuiScale;

        // 1. Render all floor tiles first
        List<GameObject> floorObjectsToDraw = myModel.getCurrentFloorObjects();
        g2d.setColor(Color.BLACK);
        for (GameObject obj : floorObjectsToDraw) {
            int renderX = obj.getX() * myGuiScale;
            int renderY = obj.getY() * myGuiScale - globalYOffset;
            int renderWidth = obj.getWidth() * myGuiScale;
            int renderHeight = obj.getHeight() * myGuiScale;
            g2d.fillRect(renderX, renderY, renderWidth, renderHeight);
        }

        // 2. Render all other game objects on top of the floor
        List<GameObject> gameObjectsToDraw = myModel.getCurrentGameObjects();
        for (GameObject obj : gameObjectsToDraw) {
            int renderX = obj.getX() * myGuiScale;
            int renderY = obj.getY() * myGuiScale - globalYOffset;
            int renderWidth = obj.getWidth() * myGuiScale;
            int renderHeight = obj.getHeight() * myGuiScale;

            switch (obj) {
                case Wall wall -> {
                    g2d.setColor(Color.GRAY.darker());
                    g2d.fillRect(renderX, renderY, renderWidth, renderHeight);
                }
                case Player player -> {
                    g2d.setColor(Color.BLUE);
                    g2d.fillRect(renderX, renderY, renderWidth, renderHeight);
                }
                case Enemy enemy -> {
                    g2d.setColor(Color.RED);
                    g2d.fillRect(renderX, renderY, renderWidth, renderHeight);
                }
                case HealthPotion healthpotion -> {
                    g2d.setColor(Color.PINK);
                    g2d.fillRect(renderX, renderY, renderWidth, renderHeight);
                }
                case Bomb bomb -> {
                    g2d.setColor(Color.GRAY);
                    g2d.fillRect(renderX, renderY, renderWidth, renderHeight);
                }
                case BreakableWall breakablewall -> {
                    g2d.setColor(Color.ORANGE);
                    g2d.fillRect(renderX, renderY, renderWidth, renderHeight);
                }
                case Chest chest -> {
                    g2d.setColor(Color.BLUE);
                    g2d.fillRect(renderX, renderY, renderWidth, renderHeight);
                }
                case Trap trap -> {
                    g2d.setColor(new Color(80, 80, 80, 30));
                    g2d.fillRect(renderX, renderY, renderWidth, renderHeight);
                }
                default -> {
                    g2d.setColor(Color.GREEN.darker());
                    g2d.fillRect(renderX, renderY, renderWidth, renderHeight);
                }
            }
        }

        List<Door> doorsToDraw = myModel.getCurrentDoors();
        for (Door door : doorsToDraw) {
            int renderX = door.getX() * myGuiScale;
            int renderY = door.getY() * myGuiScale - globalYOffset;
            int renderWidth = door.getWidth() * myGuiScale;
            int renderHeight = door.getHeight() * myGuiScale;

            g2d.setColor(Color.ORANGE);
            g2d.fillRect(renderX, renderY, renderWidth, renderHeight);
        }
    }
}