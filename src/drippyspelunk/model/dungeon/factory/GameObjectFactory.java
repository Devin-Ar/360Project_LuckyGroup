package drippyspelunk.model.dungeon.factory;

import drippyspelunk.model.dungeon.entity.GameObject;
import drippyspelunk.model.dungeon.entity.asset.*;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;
import drippyspelunk.model.database.Character;
import drippyspelunk.model.database.DatabaseManager;
import drippyspelunk.model.dungeon.spawning.EnemySpawner;

/**
 * A factory class for creating GameObject instances with enhanced database integration
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.2
 */
public class GameObjectFactory {

    public static final String TYPE_DOOR = "door";
    public static final String TYPE_ENEMY = "enemy";
    public static final String TYPE_PLAYER = "player";
    public static final String TYPE_WALL = "wall";
    public static final String TYPE_BOMB = "bomb";
    public static final String TYPE_TRAP = "trap";
    public static final String TYPE_PILLAR = "pillar";
    public static final String TYPE_CHEST = "chest";
    public static final String TYPE_BREAKABLE_WALL = "breakable_wall";

    private static EnemySpawner enemySpawner;

    static {
        // Initialize enemy spawner
        try {
            enemySpawner = new EnemySpawner();
        } catch (Exception e) {
            System.err.println("Failed to initialize EnemySpawner: " + e.getMessage());
            enemySpawner = null;
        }
    }

    public static GameObject createGameObject(String theType,
                                              int theX,
                                              int theY,
                                              int theWidth,
                                              int theHeight,
                                              Object... theAdditionalParams) {

        return switch (theType.toLowerCase()) {

            case TYPE_PLAYER -> {
                if (theAdditionalParams.length > 0 && theAdditionalParams[0] instanceof Character) {
                    // Create player from Character template
                    yield Player.createFromCharacterData(theX, theY, (Character) theAdditionalParams[0]);
                } else if (theAdditionalParams.length > 0 && theAdditionalParams[0] instanceof String) {
                    // Create player by character class name
                    yield Player.createWithClass(theX, theY, (String) theAdditionalParams[0]);
                } else {
                    // Default player
                    yield new Player(theX, theY);
                }
            }

            case TYPE_ENEMY -> {
                if (enemySpawner == null) {
                    // Fallback to old method if spawner failed to initialize
                    if (theAdditionalParams.length > 0 && theAdditionalParams[0] instanceof String) {
                        yield new Enemy(theX, theY, theWidth, theHeight, (String) theAdditionalParams[0]);
                    } else {
                        yield Enemy.createRandomEnemy(theX, theY, theWidth, theHeight);
                    }
                }

                if (theAdditionalParams.length > 0) {
                    Object param = theAdditionalParams[0];

                    if (param instanceof String) {
                        String paramStr = (String) param;

                        // Check for special spawning modes
                        if (paramStr.equals("random")) {
                            yield enemySpawner.spawnRandomEnemy(theX, theY, theWidth, theHeight);
                        } else if (paramStr.startsWith("difficulty:")) {
                            // Format: "difficulty:3" for difficulty level 3
                            try {
                                int difficulty = Integer.parseInt(paramStr.substring(11));
                                yield enemySpawner.spawnEnemyByDifficulty(theX, theY, theWidth, theHeight, difficulty);
                            } catch (NumberFormatException e) {
                                System.err.println("Invalid difficulty format: " + paramStr);
                                yield enemySpawner.spawnRandomEnemy(theX, theY, theWidth, theHeight);
                            }
                        } else if (paramStr.startsWith("class:")) {
                            // Format: "class:Orc" for Orc class enemies
                            String enemyClass = paramStr.substring(6);
                            yield enemySpawner.spawnEnemyByClass(theX, theY, theWidth, theHeight, enemyClass);
                        } else {
                            // Treat as enemy name
                            yield enemySpawner.spawnEnemyByName(theX, theY, theWidth, theHeight, paramStr);
                        }
                    } else if (param instanceof Character) {
                        // Create enemy from Character data object
                        yield new Enemy(theX, theY, theWidth, theHeight, (Character) param);
                    } else if (param instanceof Integer) {
                        // Treat integer as difficulty level
                        int difficulty = (Integer) param;
                        yield enemySpawner.spawnEnemyByDifficulty(theX, theY, theWidth, theHeight, difficulty);
                    }
                }

                // Default: spawn random enemy
                yield enemySpawner.spawnRandomEnemy(theX, theY, theWidth, theHeight);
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

            case TYPE_PILLAR -> new Pillar(theX, theY, theWidth, theHeight);

            case TYPE_BOMB -> new Bomb(theX, theY, theWidth, theHeight);

            case TYPE_TRAP -> new Trap(theX, theY, theWidth, theHeight);

            case TYPE_CHEST -> new Chest(theX, theY, theWidth, theHeight);

            case TYPE_BREAKABLE_WALL -> new BreakableWall(theX, theY, theWidth, theHeight);

            default -> throw new IllegalArgumentException("Unknown GameObject type: " + theType);
        };
    }
}