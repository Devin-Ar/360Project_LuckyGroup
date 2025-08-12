package drippyspelunk.model.dungeon.factory;

import drippyspelunk.model.dungeon.entity.GameObject;
import drippyspelunk.model.dungeon.entity.asset.*;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Character;

import java.util.Collections;

/**
 * A factory class for creating GameObject instances with enhanced database integration
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.5
 */
public class GameObjectFactory {

    public static final String TYPE_DOOR = "door";
    public static final String TYPE_ENEMY = "enemy";
    public static final String TYPE_PLAYER = "player";
    public static final String TYPE_WALL = "wall";
    public static final String TYPE_FLOOR = "floor";
    public static final String TYPE_BOMB = "bomb";
    public static final String TYPE_TRAP = "trap";
    public static final String TYPE_PILLAR = "pillar";
    public static final String TYPE_CHEST = "chest";
    public static final String TYPE_BREAKABLE_WALL = "breakable_wall";
    public static final String TYPE_EXIT = "exit";

    public static GameObject createGameObject(
            String theType,
            int theX,
            int theY,
            int theWidth,
            int theHeight,
            Object... theAdditionalParams) {

        return switch (theType.toLowerCase()) {

            case TYPE_PLAYER -> {
                if (theAdditionalParams.length == 1 && theAdditionalParams[0] instanceof Character) {
                    yield Player.createFromCharacterData(theX, theY, (Character) theAdditionalParams[0]);
                } else if (theAdditionalParams.length == 1 && theAdditionalParams[0] instanceof String) {
                    yield Player.createWithClass(theX, theY, (String) theAdditionalParams[0]);
                } else {
                    yield new Player(theX, theY);
                }
            }

            case TYPE_WALL -> {
                if (theAdditionalParams.length == 2 && theAdditionalParams[0] instanceof Integer && theAdditionalParams[1] instanceof Integer) {
                    int wallType = (int) theAdditionalParams[0];
                    int biome = (int) theAdditionalParams[1];
                    yield new Wall(theX, theY, theWidth, theHeight, wallType, biome);
                } else {
                    throw new IllegalArgumentException("Wall Spawn Failed");
                }
            }

            case TYPE_FLOOR -> {
                if (theAdditionalParams.length == 2 && theAdditionalParams[0] instanceof Integer && theAdditionalParams[1] instanceof Integer) {
                    int floorType = (int) theAdditionalParams[0];
                    int biome = (int) theAdditionalParams[1];
                    yield new Floor(theX, theY, theWidth, theHeight, floorType, biome);
                } else {
                    throw new IllegalArgumentException("Floor Spawn Failed");
                }
            }

            case TYPE_DOOR -> {
                if (theAdditionalParams.length == 2 && theAdditionalParams[0] instanceof Integer && theAdditionalParams[1] instanceof Integer) {
                    int targetRoomId = (int) theAdditionalParams[0];
                    int direction = (int) theAdditionalParams[1];
                    yield new Door(theX, theY, theWidth, theHeight, targetRoomId, direction);
                } else {
                    throw new IllegalArgumentException("Door Spawn Failed, invalid parameters.");
                }
            }

            case TYPE_PILLAR -> new Pillar(theX, theY, theWidth, theHeight);

            case TYPE_BOMB -> new Bomb(theX, theY, theWidth, theHeight);

            case TYPE_TRAP -> new Trap(theX, theY, theWidth, theHeight);

            case TYPE_CHEST -> new Chest(theX, theY, theWidth, theHeight);

            case TYPE_BREAKABLE_WALL -> new BreakableWall(theX, theY, theWidth, theHeight);

            case TYPE_EXIT -> new Exit(theX, theY, theWidth, theHeight);

            default -> throw new IllegalArgumentException("Unknown GameObject type: " + theType);
        };
    }
}