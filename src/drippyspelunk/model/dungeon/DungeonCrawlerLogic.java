package drippyspelunk.model.dungeon;

import drippyspelunk.model.dungeon.entity.*;
import drippyspelunk.model.dungeon.entity.asset.Consumable;
import drippyspelunk.model.dungeon.entity.asset.Door;
import drippyspelunk.model.dungeon.entity.asset.Trap;
import drippyspelunk.model.dungeon.entity.asset.Wall;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;
import drippyspelunk.model.dungeon.factory.GameObjectFactory;
import drippyspelunk.model.dungeon.spawning.EnemySpawner;
import drippyspelunk.model.database.Character;
import drippyspelunk.model.database.DatabaseManager;

import java.awt.Point;
import java.awt.Rectangle;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Logic for the Dungeon Crawler with integrated database character selection.
 * Combat functionality has been moved to CombatLogic class.
 *
 * @author Devin Arroyo
 * @author Mark Malyshev
 * @author David Norman
 * @version 1.14
 */
public class DungeonCrawlerLogic {

    public static final String PLAYER_POSITION_PROPERTY = "playerPosition";
    public static final String CURRENT_ROOM_PROPERTY = "myCurrentRoom";
    public static final String GAME_TICK_PROPERTY = "gameTick";
    public static final String PLAYER_MOVED_PROPERTY = "playerMoved";
    public static final String PLAYER_STOPPED_PROPERTY = "playerStopped";
    public static final String COMBAT_STATE_CHANGED_PROPERTY = "combatStateChanged";
    public static final String PLAYER_DOOR_PROPERTY = "playerDoor";
    public static final String COMBAT_ENEMY_PROPERTY = "combatEnemy";
    public static final String GAME_OVER_PROPERTY = "gameOver";
    public static final String PLAYER_LEVEL_UP_PROPERTY = "playerLevelUp";
    public static final int LOGICAL_GAME_WIDTH = 480;
    public static final int LOGICAL_GAME_HEIGHT = 360;

    private boolean myPlayerIsCurrentlyMoving = false;

    // Database integration fields
    private Character mySelectedPlayerCharacter;
    private EnemySpawner myEnemySpawner;
    private DatabaseManager myDatabaseManager;

    // Combat logic reference
    private CombatLogic myCombatLogic;

    private final PropertyChangeSupport myPCS;

    private Player myPlayer;

    private Inventory<Consumable> myInventory;  // Can hold any Consumable

    private Map<Integer, Room> myRooms;
    private Room myCurrentRoom;
    private long myTickCounter;

    /**
     * Constructor with character selection support
     */
    public DungeonCrawlerLogic(Character selectedPlayerCharacter) {
        myPCS = new PropertyChangeSupport(this);
        myRooms = new HashMap<>();
        mySelectedPlayerCharacter = selectedPlayerCharacter;

        // Initialize database components
        try {
            myDatabaseManager = DatabaseManager.getInstance();
            myEnemySpawner = new EnemySpawner();
            System.out.println("Database integration initialized successfully");
        } catch (Exception e) {
            System.err.println("Warning: Database integration failed: " + e.getMessage());
            myDatabaseManager = null;
            myEnemySpawner = null;
        }
    }

    /**
     * Default constructor for backward compatibility
     */
    public DungeonCrawlerLogic() {
        this(null); // Call main constructor with null character
    }

    public void init() {
        DungeonCrawlerRoomConnectionsGenerator generator = new DungeonCrawlerRoomConnectionsGenerator();
        DungeonCrawlerLabyrinthGenerator DT = new DungeonCrawlerLabyrinthGenerator();

        //This information will later be defined by the Difficulty setting
        int small_grid_size_i = 20;
        int small_grid_size_j = 20;
        int big_grid_size = 40;

        int starting_pos_x = 4; // will be random
        int starting_pos_y = 4;  //must be both even
        int ending_pos_x = 16;  //will be random
        int ending_pos_y = 16;   //must be both even
        double room_percent_inner = .3;  // between 1 and 0.01
        double room_percent = .4;  // between 1 and 0.3

        int traps = 30;
        int potions = 30;
        int bombs = 30;
        int pillar_amount = 4;
        int[][] Grid = new int[small_grid_size_i][small_grid_size_j];
        // Starting position
        Grid[ending_pos_x][ending_pos_y] = -2;

        // Map generated
        do { //Generates maps until a relatively empty one appears
            Grid = new int[small_grid_size_i][small_grid_size_j];
            Grid[ending_pos_x][ending_pos_y] = -2;
            Grid = DT.generateGridPillars(Grid, starting_pos_x, starting_pos_y, pillar_amount, big_grid_size);
        } while (!(DT.innerSumGrid(Grid) <= small_grid_size_i * small_grid_size_j * room_percent_inner &&
                DT.sumGrid(Grid) <= big_grid_size * big_grid_size * room_percent));

        // starting position relabeled
        Grid[ending_pos_x + (big_grid_size - small_grid_size_i) / 2][ending_pos_y + (big_grid_size - small_grid_size_j) / 2] = 10;
        // Ending Position
        Grid[starting_pos_x + (big_grid_size - small_grid_size_i) / 2][starting_pos_y + (big_grid_size - small_grid_size_j) / 2] = 9;
        DT.asciiGrid(Grid);

        // Enhanced room generation with database enemies
        myRooms = generator.createDungeonFromGrid(Grid, traps, potions, bombs);

        // Enhance rooms with database-driven enemies
        enhanceRoomsWithDatabaseEnemies(Grid);

        setCurrentRoom(myRooms.get((starting_pos_x + 10) * Grid[1].length + starting_pos_y + 10)); //42 is a magic number, since we are starting at point 2,2

        // Create player with selected character
        createPlayerWithSelectedCharacter();

        myTickCounter = 0;
        this.myInventory = new Inventory<>();

        // Initialize combat logic after player and inventory are created
        myCombatLogic = new CombatLogic(myPCS, myPlayer, myInventory, this);

        // Print player info for debugging
        if (myPlayer != null) {
            System.out.println("Player created: " + myPlayer.toString());
        }
    }

    /**
     * Creates the player using the selected character from database
     */
    private void createPlayerWithSelectedCharacter() {
        Point spawnPoint = myCurrentRoom.getSpawnPoint();

        if (mySelectedPlayerCharacter != null) {
            myPlayer = Player.createFromCharacterData(spawnPoint.x, spawnPoint.y, mySelectedPlayerCharacter);
            System.out.println("Created " + mySelectedPlayerCharacter.getName() + " (" +
                    mySelectedPlayerCharacter.getCharacterClass() + ") with " +
                    myPlayer.getMaxHealth() + " HP and " + myPlayer.getMoveSpeed() + " speed");
        } else {
            // Fallback to default player
            myPlayer = (Player) GameObjectFactory.createGameObject(
                    GameObjectFactory.TYPE_PLAYER,
                    spawnPoint.x,
                    spawnPoint.y,
                    0,
                    0);
            System.out.println("Created default player");
        }
    }

    /**
     * Enhances generated rooms with database-driven enemies
     */
    private void enhanceRoomsWithDatabaseEnemies(int[][] Grid) {
        if (myEnemySpawner == null) {
            System.out.println("EnemySpawner not available, using default enemy generation");
            return;
        }

        System.out.println("Enhancing rooms with database enemies...");

        for (Map.Entry<Integer, Room> entry : myRooms.entrySet()) {
            Room room = entry.getValue();
            enhanceSingleRoomWithDatabaseEnemies(room, entry.getKey(), Grid);
        }

        System.out.println("Room enhancement completed");
    }

    /**
     * Enhances a specific room with database enemies based on room ID (difficulty)
     */
    private void enhanceSingleRoomWithDatabaseEnemies(Room room, int roomId, int[][] Grid) {
        // Calculate room difficulty based on room ID and position
        int numCols = Grid[0].length;
        int gridI = roomId / numCols;
        int gridJ = roomId % numCols;

        int difficulty = Grid[gridI][gridJ];

        // Add new database-driven enemies
        int maxEnemies = Math.min(4, (difficulty / 2)); // 0-4 enemies based on difficulty
        List<Enemy> newEnemies = myEnemySpawner.spawnEnemiesForRoom(
                difficulty,
                maxEnemies,
                Room.GRID_WIDTH * Room.TILE_SIZE,
                Room.GRID_HEIGHT * Room.TILE_SIZE,
                Room.TILE_SIZE * 2
        );

        // Add enemies to room
        for (Enemy enemy : newEnemies) {
            room.addObject(enemy);
        }

        // Occasionally add themed encounters for variety
        if (Math.random() < 0.15 && difficulty >= 3) { // 15% chance for themed encounter in harder rooms
            addThemedEncounter(room, difficulty);
        }

        System.out.println("Room " + roomId + " (difficulty " + difficulty + ") enhanced with " +
                newEnemies.size() + " enemies");
    }

    /**
     * Adds a themed encounter to a room
     */
    private void addThemedEncounter(Room room, int difficulty) {
        if (myEnemySpawner == null) return;

        // Choose a random enemy class for themed encounter
        String[] availableClasses = myEnemySpawner.getAvailableEnemyClasses().toArray(new String[0]);
        if (availableClasses.length == 0) return;

        String theme = availableClasses[(int) (Math.random() * availableClasses.length)];
        int encounterSize = Math.min(3, 1 + (difficulty / 4)); // 1-3 enemies

        // Find a good spot for the encounter
        int centerX = (Room.GRID_WIDTH * Room.TILE_SIZE) / 2;
        int centerY = (Room.GRID_HEIGHT * Room.TILE_SIZE) / 2;

        List<Enemy> themedEnemies = myEnemySpawner.spawnThemedEncounter(
                centerX, centerY, 32, 32, theme, encounterSize
        );

        for (Enemy enemy : themedEnemies) {
            room.addObject(enemy);
        }

        System.out.println("Added themed " + theme + " encounter with " + themedEnemies.size() + " enemies");
    }

    public void update(long theElapsedTime) {
        if (!myPlayer.isAlive()) {
            myPCS.firePropertyChange(GAME_OVER_PROPERTY, null, null);
            return;
        }

        myTickCounter++;

        int oldPlayerX = myPlayer.getX();
        int oldPlayerY = myPlayer.getY();

        // Only update player movement if not in combat
        if (!myCombatLogic.isInCombat()) {
            myPlayer.update();
        }

        // Only update enemies if NOT in combat at all
        if (myCurrentRoom.getEnemies() != null && !myCombatLogic.isInCombat()) {
            // Iterate through each enemy in the list
            for (Enemy enemy : myCurrentRoom.getEnemies()) {
                // Only update living enemies when not in any combat
                if (enemy.isAlive()) {
                    enemy.update2(myPlayer.getX(), myPlayer.getY());
                }
            }
        }

        if (!myCombatLogic.isInCombat()) {
            handlePlayerCollision();
            checkDoorTransition();
        }

        boolean playerActuallyMoved = (myPlayer.getX() != oldPlayerX || myPlayer.getY() != oldPlayerY);

        if (playerActuallyMoved && !myPlayerIsCurrentlyMoving && !myCombatLogic.isInCombat()) {
            myPlayerIsCurrentlyMoving = true;
            myPCS.firePropertyChange(PLAYER_MOVED_PROPERTY, null, null);
        } else if (!playerActuallyMoved && myPlayerIsCurrentlyMoving) {
            myPlayerIsCurrentlyMoving = false;
            myPCS.firePropertyChange(PLAYER_STOPPED_PROPERTY, null, null);
        }

        myPCS.firePropertyChange(PLAYER_POSITION_PROPERTY, null, myPlayer.getBounds());
        myPCS.firePropertyChange(GAME_TICK_PROPERTY, null, null);
    }

    private void handlePlayerCollision() {
        Rectangle playerBounds = myPlayer.getBounds();

        for (GameObject obj : myCurrentRoom.getObjectsInRoom()) {
            // Only collide with walls
            if (obj instanceof Wall) {
                if (playerBounds.intersects(obj.getBounds())) {
                    Rectangle intersection = playerBounds.intersection(obj.getBounds());

                    // Horizontal collision
                    if (intersection.width < intersection.height) {
                        if (myPlayer.getX() < obj.getX()) {
                            myPlayer.setX(myPlayer.getX() - intersection.width); // Push left
                        } else {
                            myPlayer.setX(myPlayer.getX() + intersection.width); // Push right
                        }
                    } else { // Vertical collision
                        if (myPlayer.getY() < obj.getY()) {
                            myPlayer.setY(myPlayer.getY() - intersection.height); // Push up
                        } else {
                            myPlayer.setY(myPlayer.getY() + intersection.height); // Push down
                        }
                    }
                }
            } else if (obj instanceof Enemy) {
                Enemy enemy = (Enemy) obj;
                // Only initiate combat with living enemies
                if (playerBounds.intersects(obj.getBounds()) && !myCombatLogic.isInCombat() && enemy.isAlive()) {
                    myCombatLogic.startCombat(enemy);
                    return;
                }
            } else if (obj instanceof Trap) {
                if (playerBounds.intersects(obj.getBounds())) {
                    // Lower Health trap only for now
                    myPlayer.takeDamage(20);
                    System.out.println("Touched a Trap!! Lost 20 damage");
                    // Delete the trap never to be used again.
                    myCurrentRoom.removeObject(obj);
                    return;
                }
            } else if (obj instanceof Consumable) {
                if (playerBounds.intersects(obj.getBounds())) {
                    if (myInventory.add((Consumable) obj)) {
                        System.out.println("Found a Consumable...Picked up");
                        myCurrentRoom.removeObject(obj);
                        // Fire inventory changed event
                        myPCS.firePropertyChange("inventoryChanged", null, myInventory);
                    } else {
                        System.out.println("Found a Consumable... No room in inventory!");
                    }
                    return;
                }
            }
        }
    }

    private void checkDoorTransition() {
        Rectangle playerBounds = myPlayer.getBounds();

        for (Door door : myCurrentRoom.getDoorsInRoom()) {
            if (playerBounds.intersects(door.getBounds())) {

                int targetRoomId = door.getTargetRoomId();
                Room targetRoom = myRooms.get(targetRoomId);

                if (targetRoom != null) {
                    Point newPlayerPos = calculateNewPlayerPosition(door, targetRoom);
                    myPlayer.setX(newPlayerPos.x);
                    myPlayer.setY(newPlayerPos.y);

                    setCurrentRoom(targetRoom);
                    myPCS.firePropertyChange(PLAYER_DOOR_PROPERTY, null, null);
                }
            }
        }
    }

    private Point calculateNewPlayerPosition(Door theEnteredDoor, Room theTargetRoom) {
        // Make the player appear where they should in the next room.
        int newX = myPlayer.getX();
        int newY = myPlayer.getY();

        switch (theEnteredDoor.getDirection()) {
            case Door.NORTH:
                newY = (Room.GRID_HEIGHT - 2) * Room.TILE_SIZE;
                newX = myPlayer.getX();
                break;
            case Door.SOUTH:
                newY = Room.TILE_SIZE;
                newX = myPlayer.getX();
                break;
            case Door.EAST:
                newX = Room.TILE_SIZE;
                newY = myPlayer.getY();
                break;
            case Door.WEST:
                newX = (Room.GRID_WIDTH - 2) * Room.TILE_SIZE;
                newY = myPlayer.getY();
                break;
        }
        return new Point(newX, newY);
    }

    public List<GameObject> getCurrentGameObjects() {
        if (myCurrentRoom != null) {
            List<GameObject> allObjects = new ArrayList<>(myCurrentRoom.getObjectsInRoom());
            allObjects.add(myPlayer);
            return Collections.unmodifiableList(allObjects);
        }
        return Collections.emptyList();
    }

    public void setCurrentRoom(Room newRoom) {
        Room oldRoom = myCurrentRoom;
        myCurrentRoom = newRoom;
        myPCS.firePropertyChange(CURRENT_ROOM_PROPERTY, oldRoom, newRoom);
    }

    public int getScreenWidth() {
        return LOGICAL_GAME_WIDTH;
    }

    public int getScreenHeight() {
        return LOGICAL_GAME_HEIGHT;
    }

    public void playerMoveLeft(boolean pressed) {
        if (myPlayer != null && !myCombatLogic.isInCombat()) {
            myPlayer.setMovingLeft(pressed);
        }
    }

    public void playerMoveRight(boolean pressed) {
        if (myPlayer != null && !myCombatLogic.isInCombat()) {
            myPlayer.setMovingRight(pressed);
        }
    }

    public void playerMoveUp(boolean pressed) {
        if (myPlayer != null && !myCombatLogic.isInCombat()) {
            myPlayer.setMovingUp(pressed);
        }
    }

    public void playerMoveDown(boolean pressed) {
        if (myPlayer != null && !myCombatLogic.isInCombat()) {
            myPlayer.setMovingDown(pressed);
        }
    }

    // Combat delegation methods
    public void performAttack() {
        myCombatLogic.performAttack();
    }

    public void openInventory() {
        myCombatLogic.openInventory();
    }

    public void performBlock() {
        myCombatLogic.performBlock();
    }

    public void runFromCombat() {
        myCombatLogic.runFromCombat();
    }

    /**
     * Uses a specific inventory item (called from inventory grid clicks)
     */
    public void useInventoryItem(Consumable item) {
        if (myCombatLogic != null) {
            myCombatLogic.useSpecificInventoryItem(item);
        }
    }

    // Enhanced getters for combat state
    public boolean isInCombat() {
        return myCombatLogic.isInCombat();
    }

    public Enemy getCurrentCombatEnemy() {
        return myCombatLogic.getCurrentCombatEnemy();
    }

    public Player getPlayer() {
        return myPlayer;
    }

    public Inventory<Consumable> getInventory() {
        return myInventory;
    }

    public Room getCurrentRoom() {
        return myCurrentRoom;
    }

    /**
     * Gets the name of the selected player character from the database
     *
     * @return The character name, or null if no character was selected
     */
    public String getSelectedCharacterName() {
        if (mySelectedPlayerCharacter != null) {
            return mySelectedPlayerCharacter.getName();
        }
        return null;
    }

    // Property change support methods
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        myPCS.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        myPCS.removePropertyChangeListener(listener);
    }

    public void addPropertyChangeListener(String propertyName, PropertyChangeListener listener) {
        myPCS.addPropertyChangeListener(propertyName, listener);
    }

    public void removePropertyChangeListener(String propertyName, PropertyChangeListener listener) {
        myPCS.removePropertyChangeListener(propertyName, listener);
    }
}