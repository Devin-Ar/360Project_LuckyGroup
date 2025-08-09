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
 * @version 1.4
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

    // Door dimensions
    private static final int DOOR_WIDTH_HORIZONTAL = 3 * Room.TILE_SIZE;
    private static final int DOOR_HEIGHT_HORIZONTAL = Room.TILE_SIZE;
    private static final int DOOR_WIDTH_VERTICAL = Room.TILE_SIZE;
    private static final int DOOR_HEIGHT_VERTICAL = 3 * Room.TILE_SIZE;

    // Other constants
    private static final int MAX_ENEMIES_PER_ROOM = 3;
    private static final int MAX_ITEMS_PER_ROOM = 2;
    private static final int MAX_ENEMIES_PER_BLANK_ROOM = 1;
    private static final int HEALTH_POTION_HEAL_AMOUNT = 25;
    private static final int ENEMY_WIDTH = 32;
    private static final int ENEMY_HEIGHT = 32;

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

                    RoomTemplate template = selectRoomTemplate(Grid[i][j], getDoorBounds(Grid, i, j).size());

                    Room temp_room = new Room(roomID, roomName);
                    // Generate background tiles from the template
                    RoomGenerator.generateBackgroundTiles(temp_room, template.getTileset());
                    // Generate walls based on door locations and layout from the template
                    List<Rectangle> doorBounds = getDoorBounds(Grid, i, j);
                    RoomGenerator.generateRoomLayout(temp_room, doorBounds, template.getLayout());
                    createAndAddDoors(temp_room, Grid, i, j);
                    if (Grid[i][j] == BREAKABLE_WALL_ROOM) {
                        temp_room.addObject(GameObjectFactory.createGameObject(GameObjectFactory.TYPE_BREAKABLE_WALL, Room.TILE_SIZE * 5, Room.TILE_SIZE * 6, 32, 32));
                    }

                    // Step 3: Add potions
                    spawnPotionsInRoom(temp_room);

                    // Step 4: Add traps
                    spawnTrapsInRoom(temp_room);

                    // Step 5: Add enemies
                    if (Grid[i][j] == MONSTER_ROOM) {
                        spawnEnemiesInRoom(temp_room, MAX_ENEMIES_PER_ROOM);
                    } else if (Grid[i][j] == BLANK_ROOM || Grid[i][j] == BLANK_ROOM_TO_PILLAR ||
                            Grid[i][j] == 4 || Grid[i][j] == 5 || Grid[i][j] == 6) {
                        spawnEnemiesInRoom(temp_room, MAX_ENEMIES_PER_BLANK_ROOM);
                    }

                    rooms.put(roomID, temp_room);
                }
            }
        }

        return rooms;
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

    private boolean isPositionOccupied(Room room, int x, int y, int width, int height) {
        Rectangle newObjectBounds = new Rectangle(x, y, width, height);
        for (GameObject object : room.getGameObjects()) {
            if (newObjectBounds.intersects(object.getBounds())) {
                return true;
            }
        }
        return false;
    }

    private void spawnEnemiesInRoom(Room room, int maxEnemies) {
        int enemyCount = random.nextInt(maxEnemies + 1);
        for (int i = 0; i < enemyCount; i++) {
            Character enemyTemplate = dbManager.getRandomEnemy();
            if (enemyTemplate != null) {
                int x, y;
                int attempts = 0;
                do {
                    x = Room.TILE_SIZE + random.nextInt(Room.GRID_WIDTH - 2) * Room.TILE_SIZE;
                    y = Room.TILE_SIZE + random.nextInt(Room.GRID_HEIGHT - 2) * Room.TILE_SIZE;
                    attempts++;
                } while (isPositionOccupied(room, x, y, ENEMY_WIDTH, ENEMY_HEIGHT) && attempts < 100);

                if (attempts < 100) {
                    room.addObject(new Enemy(x, y, ENEMY_WIDTH, ENEMY_HEIGHT, enemyTemplate));
                }
            }
        }
    }

    private void spawnPotionsInRoom(Room room) {
        int numPotions = random.nextInt(MAX_ITEMS_PER_ROOM + 1);
        spawnRandomItems(room, numPotions, PotionFactory.TYPE_HEALING, HEALTH_POTION_HEAL_AMOUNT);
    }

    private void spawnTrapsInRoom(Room room) {
        int numBombs = random.nextInt(MAX_ITEMS_PER_ROOM + 1);
        int numTraps = random.nextInt(MAX_ITEMS_PER_ROOM + 1);
        spawnRandomItems(room, numBombs, GameObjectFactory.TYPE_BOMB);
        spawnRandomItems(room, numTraps, GameObjectFactory.TYPE_TRAP);
    }

    private void spawnRandomItems(Room room, int count, String type, int... additionalParams) {
        for (int i = 0; i < count; i++) {
            int x, y;
            int attempts = 0;
            do {
                x = Room.TILE_SIZE + random.nextInt(Room.GRID_WIDTH - 2) * Room.TILE_SIZE;
                y = Room.TILE_SIZE + random.nextInt(Room.GRID_HEIGHT - 2) * Room.TILE_SIZE;
                attempts++;
            } while (isPositionOccupied(room, x, y, Room.TILE_SIZE, Room.TILE_SIZE) && attempts < 100);

            if (attempts < 100) {
                if (type.equals(PotionFactory.TYPE_HEALING)) {
                    room.addObject(PotionFactory.createPotion(type, x, y, Room.TILE_SIZE, Room.TILE_SIZE, additionalParams[0]));
                } else {
                    room.addObject(GameObjectFactory.createGameObject(type, x, y, Room.TILE_SIZE, Room.TILE_SIZE));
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