package drippyspelunk.view.dungeon;

import drippyspelunk.controller.sprite.SpriteManager;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic.EnemyAnimationFrameEvent;
import drippyspelunk.model.dungeon.entity.GameObject;
import drippyspelunk.model.dungeon.entity.asset.*;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A panel responsible for drawing the game content (dungeon, characters, items, background)
 * within the DungeonCrawlerView's layered pane.
 *
 * @author Devin Arroyo
 * @author Mark Malyshev
 * @version 1.7
 */
public class DungeonContentPanel extends JPanel implements PropertyChangeListener {

    private static final int BOMB_SPRITE_SIZE = 96;
    private static final int CHARACTER_SPRITE_WIDTH = 32;
    private static final int CHARACTER_SPRITE_HEIGHT = 64;

    private final DungeonCrawlerLogic myModel;
    private final int myGuiScale;
    private final int myWallOffscreenAmount;
    private int myPlayerAnimationFrame;
    private final Map<Enemy, Integer> myEnemyAnimationFrames;

    public DungeonContentPanel(DungeonCrawlerLogic theLogic, int theGuiScale, int theWallOffscreenAmount) {
        myModel = theLogic;
        myGuiScale = theGuiScale;
        myWallOffscreenAmount = theWallOffscreenAmount;
        setOpaque(false);
        myPlayerAnimationFrame = 0;
        myEnemyAnimationFrames = new HashMap<>();
        myModel.addPropertyChangeListener(DungeonCrawlerLogic.PLAYER_STATE_PROPERTY, this);
        myModel.addPropertyChangeListener(DungeonCrawlerLogic.PLAYER_ANIMATION_FRAME_PROPERTY, this);
        myModel.addPropertyChangeListener(DungeonCrawlerLogic.ENEMY_ANIMATION_FRAME_PROPERTY, this);
        myModel.addPropertyChangeListener(DungeonCrawlerLogic.ACTIVE_BOMB_ANIMATION_PROPERTY, this);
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
                    renderEnemySprite(g2d, renderX, renderY, enemy);
                }
                case HealthPotion healthpotion -> {
                    renderMatchingSprite(g2d, renderX, renderY, renderWidth, renderHeight, "health_potion");
                }
                case PoisonPotion poisonpotion -> {
                    renderMatchingSprite(g2d, renderX, renderY, renderWidth, renderHeight, "poison_potion");
                }
                case SpeedPotion speedpotion -> {
                    renderMatchingSprite(g2d, renderX, renderY, renderWidth, renderHeight, "speed_potion");
                }
                case MysteryPotion mysterypotion -> {
                    renderMatchingSprite(g2d, renderX, renderY, renderWidth, renderHeight, "mystery_potion");
                }
                case VisionPotion visionPotion -> {
                    renderMatchingSprite(g2d, renderX, renderY, renderWidth, renderHeight, "vision_potion");
                }
                case Bomb bomb -> {
                    String spriteIdentifier = "bomb_consumable";
                    renderMatchingSprite(g2d, renderX, renderY, 32 * myGuiScale, 32 * myGuiScale, spriteIdentifier);
                }
                case ActiveBomb activeBomb -> {
                    renderActiveBombSprite(g2d, renderX, renderY, activeBomb);
                }
                case BreakableWall breakablewall -> {
                    renderMatchingSprite(g2d, renderX, renderY, renderWidth, renderHeight, "breakable_wall");
                }
                case Chest chest -> {
                    String spriteIdentifier = chest.isOpen() ? "chest_open" : "chest_closed";
                    renderMatchingSprite(g2d, renderX, renderY, renderWidth, renderHeight, spriteIdentifier);
                }
                case Trap trap -> {
                    renderMatchingSprite(g2d, renderX, renderY, renderWidth, renderHeight, "trap");
                }
                case Pillar pillar -> {
                    renderMatchingSprite(g2d, renderX, renderY, renderWidth, renderHeight, "pillar");
                }
                case Exit exit -> {
                    renderMatchingSprite(g2d, renderX, renderY, renderWidth, renderHeight, "exit");
                }
                default -> {
                    g2d.setColor(Color.MAGENTA);
                    g2d.fillRect(renderX, renderY, renderWidth, renderHeight);
                }
            }
        }
    }

    private void renderActiveBombSprite(final Graphics2D theGraphics, final int theRenderX, final int theRenderY, final ActiveBomb theActiveBomb) {
        String spriteIdentifier;
        int frame = theActiveBomb.getAnimationFrame();
        int spriteSize = BOMB_SPRITE_SIZE * myGuiScale;

        int adjustedRenderX = theRenderX - (spriteSize - (theActiveBomb.getWidth() * myGuiScale)) / 2;
        int adjustedRenderY = theRenderY - (spriteSize - (theActiveBomb.getHeight() * myGuiScale)) / 2;

        if (theActiveBomb.getMyExploded()) {
            spriteIdentifier = "bomb_explosion_" + (frame % theActiveBomb.getExplosionFrames());
        } else {
            spriteIdentifier = "bomb_ticking_" + (frame % 4);
        }

        renderMatchingSprite(theGraphics, adjustedRenderX, adjustedRenderY, spriteSize, spriteSize, spriteIdentifier);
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

        int visualSpriteHeight = CHARACTER_SPRITE_HEIGHT * myGuiScale;
        int hitboxHeight = thePlayer.getHeight() * myGuiScale;
        int verticalOffset = visualSpriteHeight - hitboxHeight;
        int adjustedRenderY = theRenderY - verticalOffset;

        renderMatchingSprite(theGraphics, theRenderX, adjustedRenderY, CHARACTER_SPRITE_WIDTH * myGuiScale, visualSpriteHeight, spriteIdentifier);
    }

    private void renderEnemySprite(final Graphics2D theGraphics, final int theRenderX, final int theRenderY, final Enemy theEnemy) {
        String spriteIdentifier;
        String enemyClass = theEnemy.getCharacterClass();

        int enemyAnimationFrame = myEnemyAnimationFrames.getOrDefault(theEnemy, 0);

        spriteIdentifier = switch (theEnemy.getCurrentState()) {
            case WALKING_NORTH -> enemyClass + "_walking_north_" + enemyAnimationFrame;
            case WALKING_SOUTH -> enemyClass + "_walking_south_" + enemyAnimationFrame;
            case WALKING_EAST -> enemyClass + "_walking_east_" + enemyAnimationFrame;
            case WALKING_WEST -> enemyClass + "_walking_west_" + enemyAnimationFrame;
            case drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy.EnemyState.STANDING_NORTH -> enemyClass + "_standing_north_" + enemyAnimationFrame;
            case drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy.EnemyState.STANDING_SOUTH -> enemyClass + "_standing_south_" + enemyAnimationFrame;
            case drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy.EnemyState.STANDING_EAST -> enemyClass + "_standing_east_" + enemyAnimationFrame;
            case drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy.EnemyState.STANDING_WEST -> enemyClass + "_standing_west_" + enemyAnimationFrame;
            default -> enemyClass + "_standing_south_0";
        };

        int visualSpriteHeight = CHARACTER_SPRITE_HEIGHT * myGuiScale;
        int hitboxHeight = theEnemy.getHeight() * myGuiScale;
        int verticalOffset = visualSpriteHeight - hitboxHeight;
        int adjustedRenderY = theRenderY - verticalOffset;

        renderMatchingSprite(theGraphics, theRenderX, adjustedRenderY, CHARACTER_SPRITE_WIDTH * myGuiScale, visualSpriteHeight, spriteIdentifier);
    }

    private void renderMatchingSprite(final Graphics2D theGraphics,
                                      final int theRenderX,
                                      final int theRenderY,
                                      final int theRenderWidth,
                                      final int theRenderHeight,
                                      final String theSpriteIdentifier) {
        if (theSpriteIdentifier != null) {
            ImageIcon spriteIcon = SpriteManager.getSprite(theSpriteIdentifier);
            if (spriteIcon != null) {
                Image spriteImage = spriteIcon.getImage();
                theGraphics.drawImage(spriteImage, theRenderX, theRenderY, theRenderWidth, theRenderHeight, this);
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
        String propertyName = theEvent.getPropertyName();

        if (DungeonCrawlerLogic.PLAYER_ANIMATION_FRAME_PROPERTY.equals(propertyName)) {
            myPlayerAnimationFrame = (Integer) theEvent.getNewValue();
        } else if (DungeonCrawlerLogic.ENEMY_ANIMATION_FRAME_PROPERTY.equals(propertyName)) {
            EnemyAnimationFrameEvent event = (EnemyAnimationFrameEvent) theEvent.getNewValue();
            myEnemyAnimationFrames.put(event.enemy(), event.newFrame());
        }
    }
}