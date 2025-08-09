package drippyspelunk.model.dungeon;

import drippyspelunk.controller.config.RoomConfigManager;
import drippyspelunk.model.database.Character;
import drippyspelunk.model.database.DatabaseManager;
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
 * @version 1.5
 */
public class DungeonCrawlerRoomConnectionsGenerator {

    private final Random random = new Random();
    private final DatabaseManager dbManager;
    private final RoomConfigManager roomConfigManager;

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
    private static final int RANDOM_PILLAR = 14;

    // Door dimensions
    private static final int DOOR_WIDTH_HORIZONTAL = 3 * Room.TILE_SIZE;
    private static final int DOOR_HEIGHT_HORIZONTAL = Room.TILE_SIZE;
    private static final int DOOR_WIDTH_VERTICAL = Room.TILE_SIZE;
    private static final int DOOR_HEIGHT_VERTICAL = 3 * Room.TILE_SIZE;

    // Other constants
    private static final int ENEMY_WIDTH = 32;
    private static final int ENEMY_HEIGHT = 32;
    private static final int HEALTH_POTION_HEAL_AMOUNT = 25;

    // Room dimensions in tiles
    private static final int ROOM_GRID_HEIGHT = 13;
    private static final int ROOM_GRID_WIDTH = 15;

    public DungeonCrawlerRoomConnectionsGenerator() {
        this.dbManager = DatabaseManager.getInstance();
        this.roomConfigManager = RoomConfigManager.getInstance();
    }

    public Map<Integer, Room> createDungeonFromGrid(int[][] Grid) {
        Map<Integer, Room> rooms = new HashMap<>();

        for (int i = 0; i < Grid.length; i = i + 2) {
            for (int j = 0; j < Grid[i].length; j = j + 2) {

                if (Grid[i][j] >= 2) {
                    int roomID = i * Grid.length + j;
                    String roomName = String.valueOf(roomID);

                    int roomType = Grid[i][j];
                    int biome = getBiomeForRoomType(roomType);

                    RoomTemplate template = selectRoomTemplate(roomType, getDoorBounds(Grid, i, j).size());

                    Room temp_room = new Room(roomID, roomName);

                    RoomGenerator.generateBackgroundTiles(temp_room, template.getTileset(), biome);

                    List<Rectangle> doorBounds = getDoorBounds(Grid, i, j);

                    RoomGenerator.generateRoomLayout(temp_room, doorBounds, template.getLayout(), biome);

                    createAndAddDoors(temp_room, Grid, i, j);

                    spawnObjectsFromGrid(temp_room, template);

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

    private List<Rectangle> getDoorBounds(int[][] grid, int i, int j) {
        List<Rectangle> doorBounds = new ArrayList<>();
        if (i - 2 >= 0 && grid[i - 1][j] == HALLWAY) {
            doorBounds.add(new Rectangle((Room.GRID_WIDTH / 2 - 1) * Room.TILE_SIZE, 0, DOOR_WIDTH_HORIZONTAL, DOOR_HEIGHT_HORIZONTAL));
        }
        if (j + 2 < grid[i].length && grid[i][j + 1] == HALLWAY) {
            doorBounds.add(new Rectangle((Room.GRID_WIDTH - 1) * Room.TILE_SIZE, (Room.GRID_HEIGHT / 2 - 1) * Room.TILE_SIZE, DOOR_WIDTH_VERTICAL, DOOR_HEIGHT_VERTICAL));
        }
        if (i + 2 < grid.length && grid[i + 1][j] == HALLWAY) {
            doorBounds.add(new Rectangle((Room.GRID_WIDTH / 2 - 1) * Room.TILE_SIZE, (Room.GRID_HEIGHT - 1) * Room.TILE_SIZE, DOOR_WIDTH_HORIZONTAL, DOOR_HEIGHT_HORIZONTAL));
        }
        if (j - 2 >= 0 && grid[i][j - 1] == HALLWAY) {
            doorBounds.add(new Rectangle(0, (Room.GRID_HEIGHT / 2 - 1) * Room.TILE_SIZE, DOOR_WIDTH_VERTICAL, DOOR_HEIGHT_VERTICAL));
        }
        return doorBounds;
    }

    private void createAndAddDoors(Room room, int[][] grid, int i, int j) {
        if (i - 2 >= 0 && grid[i - 1][j] == HALLWAY) {
            room.addDoor((Door) GameObjectFactory.createGameObject(GameObjectFactory.TYPE_DOOR, (Room.GRID_WIDTH / 2 - 1) * Room.TILE_SIZE, 0, DOOR_WIDTH_HORIZONTAL, DOOR_HEIGHT_HORIZONTAL, (i - 2) * grid.length + j, Door.NORTH));
        }
        if (j + 2 < grid[i].length && grid[i][j + 1] == HALLWAY) {
            room.addDoor((Door) GameObjectFactory.createGameObject(GameObjectFactory.TYPE_DOOR, (Room.GRID_WIDTH - 1) * Room.TILE_SIZE, (Room.GRID_HEIGHT / 2 - 1) * Room.TILE_SIZE, DOOR_WIDTH_VERTICAL, DOOR_HEIGHT_VERTICAL, (i) * grid.length + j + 2, Door.EAST));
        }
        if (i + 2 < grid.length && grid[i + 1][j] == HALLWAY) {
            room.addDoor((Door) GameObjectFactory.createGameObject(GameObjectFactory.TYPE_DOOR, (Room.GRID_WIDTH / 2 - 1) * Room.TILE_SIZE, (Room.GRID_HEIGHT - 1) * Room.TILE_SIZE, DOOR_WIDTH_HORIZONTAL, DOOR_HEIGHT_HORIZONTAL, (i + 2) * grid.length + j, Door.SOUTH));
        }
        if (j - 2 >= 0 && grid[i][j - 1] == HALLWAY) {
            room.addDoor((Door) GameObjectFactory.createGameObject(GameObjectFactory.TYPE_DOOR, 0, (Room.GRID_HEIGHT / 2 - 1) * Room.TILE_SIZE, DOOR_WIDTH_VERTICAL, DOOR_HEIGHT_VERTICAL, (i) * grid.length + j - 2, Door.WEST));
        }
    }

    private void spawnObjectsFromGrid(final Room theRoom, final RoomTemplate theRoomTemplate) {
        int[][] spawns = theRoomTemplate.getSpawns();
        if (spawns.length == 0 || spawns[0].length == 0) {
            return;
        }

        for (int i = 0; i < spawns.length; i++) {
            for (int j = 0; j < spawns[i].length; j++) {
                int spawnType = spawns[i][j];
                int x = j * Room.TILE_SIZE;
                int y = i * Room.TILE_SIZE;

                GameObject objectToAdd = switch (spawnType) {
                    case GUARANTEED_POTION -> PotionFactory.createPotion(PotionFactory.TYPE_HEALING, x, y, Room.TILE_SIZE, Room.TILE_SIZE, HEALTH_POTION_HEAL_AMOUNT);
                    case GUARANTEED_ENEMY -> {
                        Character enemyTemplate = dbManager.getRandomEnemy();
                        yield (enemyTemplate != null) ? new Enemy(x, y, ENEMY_WIDTH, ENEMY_HEIGHT, enemyTemplate) : null;
                    }
                    case GUARANTEED_CHEST -> GameObjectFactory.createGameObject(GameObjectFactory.TYPE_CHEST, x, y, 32, 32);
                    case RANDOM_POTION -> {
                        if (random.nextInt(100) < theRoomTemplate.getPotionChance()) {
                            yield PotionFactory.createPotion(PotionFactory.TYPE_HEALING, x, y, Room.TILE_SIZE, Room.TILE_SIZE, HEALTH_POTION_HEAL_AMOUNT);
                        }
                        yield null;
                    }
                    case RANDOM_ENEMY -> {
                        if (random.nextInt(100) < theRoomTemplate.getEnemyChance()) {
                            Character randomEnemyTemplate = dbManager.getRandomEnemy();
                            yield (randomEnemyTemplate != null) ? new Enemy(x, y, ENEMY_WIDTH, ENEMY_HEIGHT, randomEnemyTemplate) : null;
                        }
                        yield null;
                    }
                    case RANDOM_CHEST -> {
                        if (random.nextInt(100) < theRoomTemplate.getChestChance()) {
                            yield GameObjectFactory.createGameObject(GameObjectFactory.TYPE_CHEST, x, y, 32, 32);
                        }
                        yield null;
                    }
                    case GUARANTEED_BOMB -> GameObjectFactory.createGameObject(GameObjectFactory.TYPE_BOMB, x, y, 32, 32);
                    case RANDOM_BOMB -> {
                        if (random.nextInt(100) < theRoomTemplate.getBombChance()) {
                            yield GameObjectFactory.createGameObject(GameObjectFactory.TYPE_BOMB, x, y, 32, 32);
                        }
                        yield null;
                    }
                    case GUARANTEED_TRAP -> GameObjectFactory.createGameObject(GameObjectFactory.TYPE_TRAP, x, y, 32, 32, random.nextInt(7) + 1);
                    case RANDOM_TRAP -> {
                        if (random.nextInt(100) < theRoomTemplate.getTrapChance()) {
                            yield GameObjectFactory.createGameObject(GameObjectFactory.TYPE_TRAP, x, y, 32, 32, random.nextInt(7) + 1);
                        }
                        yield null;
                    }
                    case GUARANTEED_BREAKABLE_WALL -> GameObjectFactory.createGameObject(GameObjectFactory.TYPE_BREAKABLE_WALL, x, y, 32, 32);
                    case RANDOM_BREAKABLE_WALL -> {
                        if (random.nextInt(100) < theRoomTemplate.getBreakableWallChance()) {
                            yield GameObjectFactory.createGameObject(GameObjectFactory.TYPE_BREAKABLE_WALL, x, y, 32, 32);
                        }
                        yield null;
                    }
                    case GUARANTEED_PILLAR -> GameObjectFactory.createGameObject(GameObjectFactory.TYPE_PILLAR, x, y, 32, 32);
                    case RANDOM_PILLAR -> {
                        if (random.nextInt(100) < theRoomTemplate.getPillarChance()) {
                            yield GameObjectFactory.createGameObject(GameObjectFactory.TYPE_PILLAR, x, y, 32, 32);
                        }
                        yield null;
                    }
                    default -> null;
                };

                if (objectToAdd != null) {
                    theRoom.addObject(objectToAdd);
                }
            }
        }
    }

    private RoomTemplate selectRoomTemplate(int roomType, int connections) {
        if (roomType == MONSTER_ROOM && connections > 2) {
            return roomConfigManager.getRoomTemplate("FOUR_PILLAR_ROOM");
        } else if (roomType == BLANK_ROOM || roomType == BLANK_ROOM_TO_PILLAR ||
                roomType == 4 || roomType == 5 || roomType == 6) {
            String[] roomNames = new String[]{"BASIC_ROOM", "FOUR_PILLAR_ROOM", "RECTANGULAR_CENTER_ROOM"};
            String randomRoom = roomNames[random.nextInt(roomNames.length)];
            return roomConfigManager.getRoomTemplate(randomRoom);
        } else {
            return roomConfigManager.getRoomTemplate("BASIC_ROOM");
        }
    }
}