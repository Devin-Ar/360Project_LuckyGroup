package drippyspelunk.view.dungeon;

import drippyspelunk.controller.sprite.SpriteManager;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic;
import drippyspelunk.model.dungeon.entity.GameObject;
import drippyspelunk.model.dungeon.entity.asset.*;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;

/**
 * A panel responsible for drawing the game content (dungeon, characters, items, background)
 * within the DungeonCrawlerView's layered pane.
 *
 * @author Devin Arroyo
 * @author Mark Malyshev
 * @version 1.4
 */
public class DungeonContentPanel extends JPanel implements PropertyChangeListener {

    private final DungeonCrawlerLogic myModel;
    private final int myGuiScale;
    private final int myWallOffscreenAmount;
    private int myPlayerAnimationFrame;

    private static final int PLAYER_SPRITE_WIDTH = 32;
    private static final int PLAYER_SPRITE_HEIGHT = 64;

    public DungeonContentPanel(DungeonCrawlerLogic theLogic, int theGuiScale, int theWallOffscreenAmount) {
        myModel = theLogic;
        myGuiScale = theGuiScale;
        myWallOffscreenAmount = theWallOffscreenAmount;
        setOpaque(false);
        myPlayerAnimationFrame = 0;
        myModel.addPropertyChangeListener(DungeonCrawlerLogic.PLAYER_STATE_PROPERTY, this);
        myModel.addPropertyChangeListener(DungeonCrawlerLogic.PLAYER_ANIMATION_FRAME_PROPERTY, this);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        int globalYOffset = myWallOffscreenAmount * myGuiScale;

        List<GameObject> allObjectsToDraw = myModel.getAllObjects();

        for (GameObject obj : allObjectsToDraw) {
            int renderX = obj.getX() * myGuiScale;
            int renderY = obj.getY() * myGuiScale - globalYOffset;
            int renderWidth = obj.getWidth() * myGuiScale;
            int renderHeight = obj.getHeight() * myGuiScale;

            switch (obj) {
                case Wall wall -> {
                    renderMatchingSprite(g2d, renderX, renderY, renderWidth, renderHeight, wall.getSpriteIdentifier());
                }
                case Floor floorTile -> {
                    renderMatchingSprite(g2d, renderX, renderY, renderWidth, renderHeight, floorTile.getSpriteIdentifier());
                }
                case Player player -> {
                    renderPlayerSprite(g2d, renderX, renderY, player);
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

            g2d.setColor(Color.BLACK);
            g2d.fillRect(renderX, renderY, renderWidth, renderHeight);
        }
    }

    private void renderPlayerSprite(final Graphics2D theGraphics, final int theRenderX, final int theRenderY, final Player thePlayer) {
        String spriteIdentifier;

        spriteIdentifier = switch (thePlayer.getCurrentState()) {
            case WALKING_NORTH -> "player_walking_north_" + myPlayerAnimationFrame;
            case WALKING_SOUTH -> "player_walking_south_" + myPlayerAnimationFrame;
            case WALKING_EAST -> "player_walking_east_" + myPlayerAnimationFrame;
            case WALKING_WEST -> "player_walking_west_" + myPlayerAnimationFrame;
            case drippyspelunk.model.dungeon.entity.dungeoncharacter.Player.PlayerState.STANDING_NORTH -> "player_standing_north_" + myPlayerAnimationFrame;
            case drippyspelunk.model.dungeon.entity.dungeoncharacter.Player.PlayerState.STANDING_SOUTH -> "player_standing_south_" + myPlayerAnimationFrame;
            case drippyspelunk.model.dungeon.entity.dungeoncharacter.Player.PlayerState.STANDING_EAST -> "player_standing_east_" + myPlayerAnimationFrame;
            case drippyspelunk.model.dungeon.entity.dungeoncharacter.Player.PlayerState.STANDING_WEST -> "player_standing_west_" + myPlayerAnimationFrame;
            case drippyspelunk.model.dungeon.entity.dungeoncharacter.Player.PlayerState.IDLE_1 -> "player_idle_1_" + myPlayerAnimationFrame;
            case drippyspelunk.model.dungeon.entity.dungeoncharacter.Player.PlayerState.IDLE_2 -> "player_idle_2_" + myPlayerAnimationFrame;
            default -> "player_standing_south_0";
        };

        int visualSpriteHeight = PLAYER_SPRITE_HEIGHT * myGuiScale;
        int hitboxHeight = thePlayer.getHeight() * myGuiScale;
        int verticalOffset = visualSpriteHeight - hitboxHeight;
        int adjustedRenderY = theRenderY - verticalOffset;

        renderMatchingSprite(theGraphics, theRenderX, adjustedRenderY, PLAYER_SPRITE_WIDTH * myGuiScale, visualSpriteHeight, spriteIdentifier);
    }

    private void renderMatchingSprite(final Graphics2D theGraphics,
                                      final int theRenderX,
                                      final int theRenderY,
                                      final int theRenderWidth,
                                      final int theRenderHeight,
                                      final String theSpriteIdentifier) {
        if (theSpriteIdentifier != null) {
            ImageIcon sprite = SpriteManager.getSprite(theSpriteIdentifier);
            if (sprite != null) {
                // Remove the scaling logic, the SpriteManager now provides the correct size
                sprite.paintIcon(this, theGraphics, theRenderX, theRenderY);
            } else {
                theGraphics.setColor(Color.PINK.darker());
                theGraphics.fillRect(theRenderX, theRenderY, theRenderWidth, theRenderHeight);
            }
        } else {
            theGraphics.setColor(Color.MAGENTA.darker());
            theGraphics.fillRect(theRenderX, theRenderY, theRenderWidth, theRenderHeight);
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent theEvent) {
        if (DungeonCrawlerLogic.PLAYER_ANIMATION_FRAME_PROPERTY.equals(theEvent.getPropertyName())) {
            myPlayerAnimationFrame = (Integer) theEvent.getNewValue();
        }
    }
}