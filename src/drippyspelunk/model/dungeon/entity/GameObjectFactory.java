package drippyspelunk.model.dungeon.entity;

import drippyspelunk.model.dungeon.entity.asset.Door;
import drippyspelunk.model.dungeon.entity.asset.Wall;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;

/**
 * A factory class for creating GameObject instances
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class GameObjectFactory {

    public static final String TYPE_DOOR = "door";
    public static final String TYPE_ENEMY = "enemy";
    public static final String TYPE_PLAYER = "player";
    public static final String TYPE_WALL = "wall";

    public static GameObject createGameObject(String theType,
                                              int theX,
                                              int theY,
                                              int theWidth,
                                              int theHeight,
                                              Object... theAdditionalParams) {

        return switch (theType.toLowerCase()) {

            case TYPE_PLAYER -> new Player(theX, theY);

            case TYPE_ENEMY -> {
                if (theAdditionalParams.length > 0 && theAdditionalParams[0] instanceof String) {
                    yield new Enemy(theX, theY, theWidth, theHeight, (String) theAdditionalParams[0]);
                } else {
                    throw new IllegalArgumentException("Enemy Spawn Failed, invalid parameters.");
                }
            }

            case TYPE_WALL -> new Wall(theX, theY, theWidth, theHeight);

            case TYPE_DOOR -> {
                if (theAdditionalParams.length == 2 && theAdditionalParams[0] instanceof Integer && theAdditionalParams[1] instanceof Integer) {
                    int targetRoomId = (int) theAdditionalParams[0];
                    int direction = (int) theAdditionalParams[1];
                    yield new Door(theX, theY, theWidth, theHeight, targetRoomId, direction);
                } else {
                    throw new IllegalArgumentException("Door Spawn Failed, invalid parameters.");
                }
            }

            default -> throw new IllegalArgumentException("Unknown GameObject type: " + theType);
        };
    }
}