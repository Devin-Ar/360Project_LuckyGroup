package drippyspelunk.model.dungeon;

import drippyspelunk.controller.config.RoomConfigManager;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Character;
import drippyspelunk.controller.database.DatabaseManager;
import drippyspelunk.model.dungeon.entity.asset.Door;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import drippyspelunk.model.dungeon.factory.GameObjectFactory;
import drippyspelunk.model.dungeon.factory.PotionFactory;
import drippyspelunk.model.dungeon.entity.GameObject;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Dungeon generator for creating rooms with connections and content.
 *
 * @author Devin Arroyo
 * @author Mark Malyshev
 * @author David Norman
 * @version 1.9
 */
public class DungeonCrawlerRoomConnectionsGenerator {

    private final Random myRandom = new Random();
    private final DatabaseManager myDBManager;
    private final RoomConfigManager myRoomConfigManager;

    // Grid values
    private static final int EMPTY_CELL = 0;
    private static final int HALLWAY = 1;
    private static final int BLANK_ROOM = 2;
    private static final int BLANK_ROOM_TO_PILLAR = 3;
    private static final int MONSTER_ROOM = 8;
    private static final int STARTING_ROOM = 9;
    private static final int ENDING_ROOM = 10;
    private static final int BREAKABLE_WALL_ROOM = 11;

    private static final int GUARANTEED_POTION = 1;
    private static final int GUARANTEED_ENEMY = 2;
    private static final int GUARANTEED_CHEST = 3;
    private static final int RANDOM_POTION = 4;
    private static final int RANDOM_ENEMY = 5;
    private static final int RANDOM_CHEST = 6;
    private static final int GUARANTEED_BOMB = 7;
    private static final int RANDOM_BOMB = 8;
    private static final int GUARANTEED_TRAP = 9;
    private static final int RANDOM_TRAP = 10;
    private static final int GUARANTEED_BREAKABLE_WALL = 11;
    private static final int RANDOM_BREAKABLE_WALL = 12;
    private static final int GUARANTEED_PILLAR = 13;
    private static final int GUARANTEED_EXIT = 14;

    // Door dimensions
    private static final int DOOR_WIDTH_HORIZONTAL = 3 * Room.TILE_SIZE;
    private static final int DOOR_HEIGHT_HORIZONTAL = Room.TILE_SIZE;
    private static final int DOOR_WIDTH_VERTICAL = Room.TILE_SIZE;
    private static final int DOOR_HEIGHT_VERTICAL = 3 * Room.TILE_SIZE;

    // Other constants
    private static final int ENEMY_WIDTH = 32;
    private static final int ENEMY_HEIGHT = 32;

    // Room dimensions in tiles
    private static final int ROOM_GRID_HEIGHT = 13;
    private static final int ROOM_GRID_WIDTH = 15;

    public DungeonCrawlerRoomConnectionsGenerator(int theDifficulty) {
        myDBManager = DatabaseManager.getMyInstance();
        myRoomConfigManager = RoomConfigManager.getInstance(theDifficulty);
    }

    public Map<Integer, Room> createDungeonFromGrid(int[][] theGrid) {
        Map<Integer, Room> rooms = new HashMap<>();

        for (int rowIndex = 0; rowIndex < theGrid.length; rowIndex = rowIndex + 2) {
            for (int columnIndex = 0; columnIndex < theGrid[rowIndex].length; columnIndex = columnIndex + 2) {

                if (theGrid[rowIndex][columnIndex] >= 2) {
                    int roomID = rowIndex * theGrid.length + columnIndex;
                    String roomTemplate = String.valueOf(roomID);

                    int roomType = theGrid[rowIndex][columnIndex];
                    int biome = getBiomeForRoomType(roomType);

                    List<Rectangle> doorBounds = getDoorBounds(theGrid, rowIndex, columnIndex);

                    RoomTemplate template = selectRoomTemplate(roomType, doorBounds.size(), theGrid, rowIndex, columnIndex);

                    Room temp_room = new Room(roomID, roomTemplate);

                    RoomGenerator.generateBackgroundTiles(temp_room, template.getTileset(), biome);

                    RoomGenerator.generateRoomLayout(temp_room, doorBounds, template.getLayout(), biome);

                    createAndAddDoors(temp_room, theGrid, rowIndex, columnIndex);

                    spawnObjectsFromGrid(temp_room, template, biome);

                    if (roomType == BREAKABLE_WALL_ROOM) {
                        temp_room.addObject(GameObjectFactory.createGameObject(GameObjectFactory.TYPE_BREAKABLE_WALL, Room.TILE_SIZE * 5, Room.TILE_SIZE * 6, 32, 32));
                    }

                    rooms.put(roomID, temp_room);
                }
            }
        }
        return rooms;
    }

    private int getBiomeForRoomType(int theRoomType) {
        return switch (theRoomType) {
            case BLANK_ROOM -> 1;
            case BLANK_ROOM_TO_PILLAR -> 2;
            case 4 -> 3;
            case 5 -> 4;
            case 6 -> 5;
            default -> 1; // Default to biome 1
        };
    }

    private List<Rectangle> getDoorBounds(int[][] theGrid, int theRowIndex, int theColumnIndex) {
        List<Rectangle> doorBounds = new ArrayList<>();
        if (theRowIndex - 2 >= 0 && theGrid[theRowIndex - 1][theColumnIndex] == HALLWAY) {
            doorBounds.add(new Rectangle((Room.GRID_WIDTH / 2 - 1) * Room.TILE_SIZE, 0, DOOR_WIDTH_HORIZONTAL, DOOR_HEIGHT_HORIZONTAL));
        }
        if (theColumnIndex + 2 < theGrid[theRowIndex].length && theGrid[theRowIndex][theColumnIndex + 1] == HALLWAY) {
            doorBounds.add(new Rectangle((Room.GRID_WIDTH - 1) * Room.TILE_SIZE, (Room.GRID_HEIGHT / 2 - 1) * Room.TILE_SIZE, DOOR_WIDTH_VERTICAL, DOOR_HEIGHT_VERTICAL));
        }
        if (theRowIndex + 2 < theGrid.length && theGrid[theRowIndex + 1][theColumnIndex] == HALLWAY) {
            doorBounds.add(new Rectangle((Room.GRID_WIDTH / 2 - 1) * Room.TILE_SIZE, (Room.GRID_HEIGHT - 1) * Room.TILE_SIZE, DOOR_WIDTH_HORIZONTAL, DOOR_HEIGHT_HORIZONTAL));
        }
        if (theColumnIndex - 2 >= 0 && theGrid[theRowIndex][theColumnIndex - 1] == HALLWAY) {
            doorBounds.add(new Rectangle(0, (Room.GRID_HEIGHT / 2 - 1) * Room.TILE_SIZE, DOOR_WIDTH_VERTICAL, DOOR_HEIGHT_VERTICAL));
        }
        return doorBounds;
    }

    private void createAndAddDoors(Room room, int[][] theGrid, int theRowIndex, int theColumnIndex) {
        if (theRowIndex - 2 >= 0 && theGrid[theRowIndex - 1][theColumnIndex] == HALLWAY) {
            room.addDoor((Door) GameObjectFactory.createGameObject(GameObjectFactory.TYPE_DOOR, (Room.GRID_WIDTH / 2 - 1) * Room.TILE_SIZE, 0, DOOR_WIDTH_HORIZONTAL, DOOR_HEIGHT_HORIZONTAL, (theRowIndex - 2) * theGrid.length + theColumnIndex, Door.NORTH));
        }
        if (theColumnIndex + 2 < theGrid[theRowIndex].length && theGrid[theRowIndex][theColumnIndex + 1] == HALLWAY) {
            room.addDoor((Door) GameObjectFactory.createGameObject(GameObjectFactory.TYPE_DOOR, (Room.GRID_WIDTH - 1) * Room.TILE_SIZE, (Room.GRID_HEIGHT / 2 - 1) * Room.TILE_SIZE, DOOR_WIDTH_VERTICAL, DOOR_HEIGHT_VERTICAL, (theRowIndex) * theGrid.length + theColumnIndex + 2, Door.EAST));
        }
        if (theRowIndex + 2 < theGrid.length && theGrid[theRowIndex + 1][theColumnIndex] == HALLWAY) {
            room.addDoor((Door) GameObjectFactory.createGameObject(GameObjectFactory.TYPE_DOOR, (Room.GRID_WIDTH / 2 - 1) * Room.TILE_SIZE, (Room.GRID_HEIGHT - 1) * Room.TILE_SIZE, DOOR_WIDTH_HORIZONTAL, DOOR_HEIGHT_HORIZONTAL, (theRowIndex + 2) * theGrid.length + theColumnIndex, Door.SOUTH));
        }
        if (theColumnIndex - 2 >= 0 && theGrid[theRowIndex][theColumnIndex - 1] == HALLWAY) {
            room.addDoor((Door) GameObjectFactory.createGameObject(GameObjectFactory.TYPE_DOOR, 0, (Room.GRID_HEIGHT / 2 - 1) * Room.TILE_SIZE, DOOR_WIDTH_VERTICAL, DOOR_HEIGHT_VERTICAL, (theRowIndex) * theGrid.length + theColumnIndex - 2, Door.WEST));
        }
    }

    private void spawnObjectsFromGrid(final Room theRoom, final RoomTemplate theRoomTemplate, final int theBiome) {
        int[][] spawns = theRoomTemplate.getSpawns();
        if (spawns.length == 0 || spawns[0].length == 0) {
            return;
        }

        for (int theRowIndex = 0; theRowIndex < spawns.length; theRowIndex++) {
            for (int theColumnIndex = 0; theColumnIndex < spawns[theRowIndex].length; theColumnIndex++) {
                int spawnType = spawns[theRowIndex][theColumnIndex];
                int x = theColumnIndex * Room.TILE_SIZE;
                int y = theRowIndex * Room.TILE_SIZE;

                GameObject objectToAdd = switch (spawnType) {
                    case GUARANTEED_POTION -> PotionFactory.createRandomPotion(x, y, Room.TILE_SIZE, Room.TILE_SIZE);
                    case GUARANTEED_ENEMY -> {
                        // Use biome-based enemy spawning
                        Character enemyTemplate = myDBManager.getRandomEnemyForBiome(theBiome);
                        yield (enemyTemplate != null) ? new Enemy(x, y, ENEMY_WIDTH, ENEMY_HEIGHT, enemyTemplate) : null;
                    }
                    case GUARANTEED_CHEST -> GameObjectFactory.createGameObject(GameObjectFactory.TYPE_CHEST, x, y, 32, 32);
                    case RANDOM_POTION -> {
                        if (myRandom.nextInt(100) < theRoomTemplate.getPotionChance()) {
                            yield PotionFactory.createRandomPotion(x, y, Room.TILE_SIZE, Room.TILE_SIZE);
                        }
                        yield null;
                    }
                    case RANDOM_ENEMY -> {
                        if (myRandom.nextInt(100) < theRoomTemplate.getEnemyChance()) {
                            // Use biome-based enemy spawning
                            Character randomEnemyTemplate = myDBManager.getRandomEnemyForBiome(theBiome);
                            yield (randomEnemyTemplate != null) ? new Enemy(x, y, ENEMY_WIDTH, ENEMY_HEIGHT, randomEnemyTemplate) : null;
                        }
                        yield null;
                    }
                    case RANDOM_CHEST -> {
                        if (myRandom.nextInt(100) < theRoomTemplate.getChestChance()) {
                            yield GameObjectFactory.createGameObject(GameObjectFactory.TYPE_CHEST, x, y, 32, 32);
                        }
                        yield null;
                    }
                    case GUARANTEED_BOMB -> GameObjectFactory.createGameObject(GameObjectFactory.TYPE_BOMB, x, y, 32, 32);
                    case RANDOM_BOMB -> {
                        if (myRandom.nextInt(100) < theRoomTemplate.getBombChance()) {
                            yield GameObjectFactory.createGameObject(GameObjectFactory.TYPE_BOMB, x, y, 32, 32);
                        }
                        yield null;
                    }
                    case GUARANTEED_TRAP -> GameObjectFactory.createGameObject(GameObjectFactory.TYPE_TRAP, x, y, 32, 32, myRandom.nextInt(7) + 1);
                    case RANDOM_TRAP -> {
                        if (myRandom.nextInt(100) < theRoomTemplate.getTrapChance()) {
                            yield GameObjectFactory.createGameObject(GameObjectFactory.TYPE_TRAP, x, y, 32, 32, myRandom.nextInt(7) + 1);
                        }
                        yield null;
                    }
                    case GUARANTEED_BREAKABLE_WALL -> GameObjectFactory.createGameObject(GameObjectFactory.TYPE_BREAKABLE_WALL, x, y, 32, 32);
                    case RANDOM_BREAKABLE_WALL -> {
                        if (myRandom.nextInt(100) < theRoomTemplate.getBreakableWallChance()) {
                            yield GameObjectFactory.createGameObject(GameObjectFactory.TYPE_BREAKABLE_WALL, x, y, 32, 32);
                        }
                        yield null;
                    }
                    case GUARANTEED_PILLAR -> GameObjectFactory.createGameObject(GameObjectFactory.TYPE_PILLAR, x, y, 32, 32);
                    case GUARANTEED_EXIT -> GameObjectFactory.createGameObject(GameObjectFactory.TYPE_EXIT, x, y, 32, 32);
                    default -> null;
                };

                if (objectToAdd != null) {
                    theRoom.addObject(objectToAdd);
                }
            }
        }
    }

    private RoomTemplate selectRoomTemplate(int theRoomType, int theConnections, int[][] theGrid, int theRowIndex, int theColumnIndex) {
        Random random = new Random();
        String roomTemplate;

        if (theRoomType == 9) {
            roomTemplate = "START_ROOM";
        } else if (theRoomType == 10) {
            roomTemplate = "END_ROOM";
        } else if (theRoomType >= 11 && theRoomType <= 16) {
            roomTemplate = "PILLAR_ROOM";
        } else if (theRoomType >= 2 && theRoomType <= 6) {
            boolean hasNorth = theRowIndex - 2 >= 0 && theGrid[theRowIndex - 1][theColumnIndex] == HALLWAY;
            boolean hasSouth = theRowIndex + 2 < theGrid.length && theGrid[theRowIndex + 1][theColumnIndex] == HALLWAY;
            boolean hasEast = theColumnIndex + 2 < theGrid[theRowIndex].length && theGrid[theRowIndex][theColumnIndex + 1] == HALLWAY;
            boolean hasWest = theColumnIndex - 2 >= 0 && theGrid[theRowIndex][theColumnIndex - 1] == HALLWAY;

            roomTemplate = switch (theConnections) {
                case 4 -> "CROSS_HALLWAY";
                case 3 -> {
                    if (hasNorth && hasEast && hasWest) yield "T_JUNCTION_NORTH_EAST_WEST";
                    if (hasSouth && hasEast && hasWest) yield "T_JUNCTION_SOUTH_EAST_WEST";
                    if (hasNorth && hasSouth && hasEast) yield "T_JUNCTION_NORTH_SOUTH_EAST";
                    else yield "T_JUNCTION_NORTH_SOUTH_WEST";
                }
                case 2 -> {
                    if (hasNorth && hasSouth) yield "HALLWAY_VERTICAL";
                    if (hasEast && hasWest) yield "HALLWAY_HORIZONTAL";
                    if (hasNorth && hasEast) yield "HALLWAY_CORNER_NE";
                    if (hasNorth && hasWest) yield "HALLWAY_CORNER_NW";
                    if (hasSouth && hasEast) yield "HALLWAY_CORNER_SE";
                    else yield "HALLWAY_CORNER_SW";
                }
                case 1 -> {
                    if (hasNorth) yield "DEAD_END_NORTH";
                    if (hasSouth) yield "DEAD_END_SOUTH";
                    if (hasEast) yield "DEAD_END_EAST";
                    else yield "DEAD_END_WEST";
                }
                default -> {
                    String[] randomRoomTemplates = new String[]{"BASIC_ROOM", "FOUR_PILLAR_ROOM"};
                    yield randomRoomTemplates[random.nextInt(randomRoomTemplates.length)];
                }
            };
        }
        else {
            roomTemplate = "BASIC_ROOM";
        }

        return myRoomConfigManager.getRoomTemplate(roomTemplate);
    }
}