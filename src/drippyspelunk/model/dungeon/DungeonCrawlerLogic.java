package drippyspelunk.model.dungeon;

import drippyspelunk.model.dungeon.entity.*;
import drippyspelunk.model.dungeon.entity.asset.Bomb;
import drippyspelunk.model.dungeon.entity.asset.Consumable;
import drippyspelunk.model.dungeon.entity.asset.Door;
import drippyspelunk.model.dungeon.entity.asset.Chest;
import drippyspelunk.model.dungeon.entity.asset.Pillar;
import drippyspelunk.model.dungeon.entity.asset.Trap;
import drippyspelunk.model.dungeon.entity.asset.Wall;
import drippyspelunk.model.dungeon.entity.asset.Exit;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;
import drippyspelunk.model.dungeon.factory.GameObjectFactory;
import drippyspelunk.model.dungeon.factory.PotionFactory;
import drippyspelunk.model.database.Character;
import drippyspelunk.model.database.DatabaseManager;
import drippyspelunk.model.dungeon.entity.asset.ActiveBomb;
import drippyspelunk.model.dungeon.entity.asset.BreakableWall;

import java.awt.Point;
import java.awt.Rectangle;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Logic for the Dungeon Crawler with integrated combat system and database character selection.
 *
 * @author Devin Arroyo
 * @author Mark Malyshev
 * @author David Norman
 * @version 1.19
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
    public static final String WIN_GAME_PROPERTY = "winGame";
    public static final String PLAYER_LEVEL_UP_PROPERTY = "playerLevelUp";
    public static final String PLAYER_STATE_PROPERTY = "playerState";
    public static final String PLAYER_ANIMATION_FRAME_PROPERTY = "playerAnimationFrame";
    public static final String ENEMY_STATE_PROPERTY = "enemyState";
    public static final String ENEMY_ANIMATION_FRAME_PROPERTY = "enemyAnimationFrame";
    public static final String INVENTORY_CHANGED_PROPERTY = "inventoryChanged";
    public static final String ACTIVE_BOMB_ANIMATION_PROPERTY = "activeBombAnimation";
    public static final String PILLARS_COLLECTED_PROPERTY = "pillarsCollected";

    public static final int LOGICAL_GAME_WIDTH = 480;
    public static final int LOGICAL_GAME_HEIGHT = 360;
    private static final double DIAGONAL_SPEED_FACTOR = 0.707;

    private Character mySelectedPlayerCharacter;
    private DatabaseManager myDatabaseManager;

    private final PropertyChangeSupport myPCS;

    private Player myPlayer;
    private Inventory<Consumable> myInventory;

    private int[][] myDungeonGrid;
    private Map<Integer, Room> myRooms;
    private Room myCurrentRoom;
    private long myTickCounter;

    private CombatLogic myCombatLogic;
    private boolean myPlayerIsCurrentlyMoving = false;

    private Map<Enemy, Integer> myEnemyAnimationFrames;

    private final Random myRandom = new Random();

    private int myPillarsToCollect = 4;

    /**
     * Constructor with character selection support
     */
    public DungeonCrawlerLogic(Character selectedPlayerCharacter) {
        myPCS = new PropertyChangeSupport(this);
        myRooms = new HashMap<>();
        mySelectedPlayerCharacter = selectedPlayerCharacter;
        myEnemyAnimationFrames = new HashMap<>();

        // Initialize database components
        try {
            myDatabaseManager = DatabaseManager.getMyInstance();
            System.out.println("Database integration initialized successfully");
        } catch (Exception e) {
            System.err.println("Warning: Database integration failed: " + e.getMessage());
            myDatabaseManager = null;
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
            Grid = DT.generateGridPillars(Grid, starting_pos_x, starting_pos_y, pillar_amount,big_grid_size);
            myDungeonGrid = Grid;
        } while (!(DT.innerSumGrid(Grid) <= small_grid_size_i * small_grid_size_j * room_percent_inner &&
                DT.sumGrid(Grid) <= big_grid_size * big_grid_size * room_percent));

        // starting position relabeled
        Grid[ending_pos_x+(big_grid_size-small_grid_size_i)/2][ending_pos_y+(big_grid_size-small_grid_size_j)/2] = 10;
        // Ending Position
        Grid[starting_pos_x+(big_grid_size-small_grid_size_i)/2][starting_pos_y+(big_grid_size-small_grid_size_j)/2] = 9;
        DT.asciiGrid(Grid);

        // Enhanced room generation with database enemies
        myRooms = generator.createDungeonFromGrid(Grid);

        // Enhance rooms with database-driven enemies
        setCurrentRoom(myRooms.get((starting_pos_x+10)*Grid[1].length + starting_pos_y+10)); //42 is a magic number, since we are starting at point 2,2

        myEnemyAnimationFrames.clear();
        for (Enemy enemy : myCurrentRoom.getEnemies()) {
            myEnemyAnimationFrames.put(enemy, 0);
        }

        // Create player with selected character
        createPlayerWithSelectedCharacter();
        this.myInventory = new Inventory<>();

        // Initialize CombatLogic after player and inventory are created
        this.myCombatLogic = new CombatLogic(myPCS, myPlayer, myInventory, this);

        myTickCounter = 0;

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
            System.out.println("Created " + mySelectedPlayerCharacter.getMyName() + " (" +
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

    public void update(long theElapsedTime) {
        if (!myPlayer.isAlive()) {
            myPCS.firePropertyChange(GAME_OVER_PROPERTY, null, null);
            return;
        }

        myTickCounter++;

        if (myPlayer.isSpeedBoostActive()) {
            myPlayer.tickSpeedBoost();
        }
        if (myPlayer.isSlowed()) {
            myPlayer.tickSlow();
        }
        if (myPlayer.isVisionBoostActive()) {
            myPlayer.tickVisionBoost();
        }
        if (myPlayer.isBlinded()) {
            myPlayer.tickBlind();
        }

        List<GameObject> objectsToRemove = new ArrayList<>();
        List<ActiveBomb> bombsToRemove = new ArrayList<>();
        for (ActiveBomb bomb : new ArrayList<>(myCurrentRoom.getActiveBombs())) {
            bomb.update();
            if (bomb.getMyExploded()) {
                handleExplosion(bomb, objectsToRemove);
                bomb.tickExplosion();
                if (bomb.isFinished()) {
                    bombsToRemove.add(bomb);
                    objectsToRemove.add(bomb);
                }
            }
        }

        List<GameObject> combinedObjectsToRemove = new ArrayList<>();
        combinedObjectsToRemove.addAll(bombsToRemove);
        combinedObjectsToRemove.addAll(objectsToRemove);

        myCurrentRoom.removeObjects(combinedObjectsToRemove);

        int oldPlayerX = myPlayer.getX();
        int oldPlayerY = myPlayer.getY();

        // Only update player movement if not in combat
        if (!myCombatLogic.isInCombat()) {
            int dx = 0;
            int dy = 0;
            int speed = myPlayer.getMoveSpeed();

            // Check for diagonal movement
            boolean isDiagonal = (myPlayer.isMovingLeft() || myPlayer.isMovingRight()) &&
                    (myPlayer.isMovingUp() || myPlayer.isMovingDown());

            int effectiveSpeed = isDiagonal ? (int)(speed * DIAGONAL_SPEED_FACTOR) : speed;

            if (myPlayer.isMovingLeft()) {
                dx -= effectiveSpeed;
            }
            if (myPlayer.isMovingRight()) {
                dx += effectiveSpeed;
            }
            if (myPlayer.isMovingUp()) {
                dy -= effectiveSpeed;
            }
            if (myPlayer.isMovingDown()) {
                dy += effectiveSpeed;
            }

            moveAndCollide(myPlayer, dx, dy);
        }

        // Only update enemies if NOT in combat at all
        if (myCurrentRoom.getEnemies() != null && !myCombatLogic.isInCombat()) {
            // Iterate through each enemy in the list
            for (Enemy enemy : myCurrentRoom.getEnemies()) {
                // Only update living enemies when not in any combat
                if (enemy.isAlive()) {
                    double radianAngle = Math.atan2(myPlayer.getY() - enemy.getY(), myPlayer.getX() - enemy.getX());
                    int dx = (int) Math.floor(Math.cos(radianAngle) * enemy.getSpeed());
                    int dy = (int) Math.floor(Math.sin(radianAngle) * enemy.getSpeed());

                    moveAndCollide(enemy, dx, dy);
                    if (dx > 0) enemy.setCurrentState(Enemy.EnemyState.WALKING_EAST);
                    else if (dx < 0) enemy.setCurrentState(Enemy.EnemyState.WALKING_WEST);
                    else if (dy > 0) enemy.setCurrentState(Enemy.EnemyState.WALKING_SOUTH);
                    else if (dy < 0) enemy.setCurrentState(Enemy.EnemyState.WALKING_NORTH);
                    else enemy.setCurrentState(Enemy.EnemyState.STANDING_SOUTH);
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

        List<Enemy> enemies = getCurrentRoom().getEnemies();
        for (Enemy enemy : enemies) {
            if (myPlayer.getBounds().intersects(enemy.getBounds())) {
                myCombatLogic.startCombat(enemy);
                break;
            }
        }

        myPCS.firePropertyChange(PLAYER_POSITION_PROPERTY, null, myPlayer.getBounds());
        myPCS.firePropertyChange(GAME_TICK_PROPERTY, null, null);
    }

    private void handlePlayerCollision() {
        Rectangle playerBounds = myPlayer.getBounds();

        for (GameObject obj : myCurrentRoom.getObjectsInRoom()) {
            if (obj instanceof Enemy) {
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
                    if(myInventory.add((Consumable)obj)) {
                        System.out.println("Found a Consumable...Picked up");
                        myCurrentRoom.removeObject(obj);
                        // Fire inventory changed event
                        myPCS.firePropertyChange("inventoryChanged", null, myInventory);
                    } else{
                        System.out.println("Found a Consumable... No room in inventory!");
                    }
                    return;
                }
            } else if (obj instanceof Chest chest) {
                if (playerBounds.intersects(obj.getBounds()) && !chest.isOpen()) {
                    chest.open();
                    int numItems = myRandom.nextInt(3) + 1;
                    System.out.println("Opened a chest! Found " + numItems + " items.");
                    for (int i = 0; i < numItems; i++) {
                        Consumable randomItem = getRandomConsumable();
                        if (myInventory.add(randomItem)) {
                            System.out.println("Added " + randomItem.getClass().getSimpleName() + " to inventory.");
                        } else {
                            System.out.println("Inventory is full. Dropped a " + randomItem.getClass().getSimpleName() + ".");
                        }
                    }
                    myPCS.firePropertyChange("inventoryChanged", null, myInventory);
                    return;
                }
            } else if (obj instanceof Pillar) {
                if (playerBounds.intersects(obj.getBounds())) {
                    myCurrentRoom.removeObject(obj);
                    myPillarsToCollect--;
                    myPCS.firePropertyChange(PILLARS_COLLECTED_PROPERTY, null, myPillarsToCollect);
                    System.out.println("You collected a pillar! " + myPillarsToCollect + " remaining.");
                    return;
                }
            } else if (obj instanceof Exit) {
                if (playerBounds.intersects(obj.getBounds())) {
                    if (myPillarsToCollect == 0) {
                        System.out.println("You have collected all the pillars! You win!");
                        myPCS.firePropertyChange(WIN_GAME_PROPERTY, null, null);
                        return;
                    } else {
                        System.out.println("You need to collect all the pillars to exit! " + myPillarsToCollect + " remaining.");
                    }
                }
            }
        }
    }

    private Consumable getRandomConsumable() {
        int itemType = myRandom.nextInt(5);
        if (itemType == 4) {
            return new Bomb(0, 0, 0, 0);
        } else {
            return PotionFactory.createRandomPotion(0, 0, 0, 0);
        }
    }

    private void handleExplosion(ActiveBomb theBomb, List<GameObject> objectsToRemove) {
        Rectangle explosionBounds = theBomb.getExplosionBounds();

        if (explosionBounds.intersects(myPlayer.getBounds())) {
            myPlayer.takeDamage(myPlayer.getHealth());
            System.out.println("You were caught in the bomb blast!");
        }

        for (GameObject obj : myCurrentRoom.getObjectsInRoom()) {
            if (explosionBounds.intersects(obj.getBounds())) {
                if (obj instanceof BreakableWall || obj instanceof Trap) {
                    objectsToRemove.add(obj);
                }
            }
        }
    }

    private void moveAndCollide(GameObject theObject, int dx, int dy) {
        // Horizontal movement
        for (int i = 0; i < Math.abs(dx); i++) {
            int newX = theObject.getX() + (dx > 0 ? 1 : -1);
            Rectangle proposedBounds = new Rectangle(newX, theObject.getY(), theObject.getWidth(), theObject.getHeight());

            if (checkWallCollisionAtPosition(theObject, proposedBounds)) {
                theObject.setX(newX);
            } else {
                break; // Stop moving if a wall is hit
            }
        }

        // Vertical movement
        for (int i = 0; i < Math.abs(dy); i++) {
            int newY = theObject.getY() + (dy > 0 ? 1 : -1);
            Rectangle proposedBounds = new Rectangle(theObject.getX(), newY, theObject.getWidth(), theObject.getHeight());

            if (checkWallCollisionAtPosition(theObject, proposedBounds)) {
                theObject.setY(newY);
            } else {
                break; // Stop moving if a wall is hit
            }
        }
    }

    private boolean checkWallCollisionAtPosition(GameObject theObject, Rectangle proposedBounds) {
        for (GameObject obj : myCurrentRoom.getGameObjects()) {
            if (obj instanceof Wall || obj instanceof BreakableWall) {
                if (proposedBounds.intersects(obj.getBounds())) {
                    return false;
                }
            }
        }
        return true;
    }

    private void checkDoorTransition() {
        Rectangle playerBounds = myPlayer.getBounds();

        for (Door door : myCurrentRoom.getDoors()) {
            if (playerBounds.intersects(door.getBounds())) {

                int targetRoomId = door.getTargetRoomId();
                Room targetRoom = myRooms.get(targetRoomId);

                if (targetRoom != null) {
                    Point newPlayerPos = calculateNewPlayerPosition(door, targetRoom);
                    myPlayer.setX(newPlayerPos.x);
                    myPlayer.setY(newPlayerPos.y);

                    setCurrentRoom(targetRoom);
                    myPCS.firePropertyChange(PLAYER_DOOR_PROPERTY, null, null);
                    myEnemyAnimationFrames.clear();
                    for (Enemy enemy : myCurrentRoom.getEnemies()) {
                        myEnemyAnimationFrames.put(enemy, 0);
                    }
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

    public List<Door> getCurrentDoors() {
        if (myCurrentRoom != null) {
            return myCurrentRoom.getDoors();
        }
        return Collections.emptyList();
    }

    public void setCurrentRoom(Room newRoom) {
        Room oldRoom = myCurrentRoom;
        myCurrentRoom = newRoom;
        myPCS.firePropertyChange(CURRENT_ROOM_PROPERTY, oldRoom, newRoom);
    }

    public Room getCurrentRoom() {
        return myCurrentRoom;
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

    // New methods to expose combat functionality through the CombatLogic instance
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

    public void placeBomb() {
        Bomb bomb = myInventory.getBomb();
        if (bomb != null) {
            myInventory.remove(bomb);
            ActiveBomb activeBomb = new ActiveBomb(myPlayer.getX(), myPlayer.getY());
            myCurrentRoom.addObject(activeBomb);
            myPCS.firePropertyChange(INVENTORY_CHANGED_PROPERTY, null, myInventory);
            System.out.println("Bomb placed at (" + activeBomb.getX() + ", " + activeBomb.getY() + ")");
        } else {
            System.out.println("No bombs in inventory to place.");
        }
    }

    public void useInventoryItem(Consumable item) {
        if (myCombatLogic.isInCombat()) {
            myCombatLogic.useSpecificInventoryItem(item);
        } else {
            useItemOutsideCombat(item);
        }
    }

    public void useItemOutsideCombat(Consumable item) {
        String itemType = item.getClass().getSimpleName();

        if (itemType.equals("HealthPotion") || itemType.equals("Potion")) {
            if (myPlayer.getHealth() < myPlayer.getMaxHealth()) {
                item.applyEffect(myPlayer);
                myInventory.remove(item);
                System.out.println("Used Health Potion. Health restored.");
                myPCS.firePropertyChange(INVENTORY_CHANGED_PROPERTY, null, myInventory);
            } else {
                System.out.println("Health is already full!");
            }
        } else if (itemType.equals("SpeedPotion")) {
            item.applyEffect(myPlayer);
            myInventory.remove(item);
            System.out.println("Used Speed Potion. Player is faster for a short time.");
            myPCS.firePropertyChange(INVENTORY_CHANGED_PROPERTY, null, myInventory);
        } else if (itemType.equals("PoisonPotion")) {
            item.applyEffect(myPlayer);
            myInventory.remove(item);
            System.out.println("Used Poison Potion. You've been poisoned!");
            myPCS.firePropertyChange(INVENTORY_CHANGED_PROPERTY, null, myInventory);
        } else if (itemType.equals("MysteryPotion")) {
            item.applyEffect(myPlayer);
            myInventory.remove(item);
            System.out.println("Used Mystery Potion. Something happened... but what?");
            myPCS.firePropertyChange(INVENTORY_CHANGED_PROPERTY, null, myInventory);
        } else if (itemType.equals("VisionPotion")) {
            item.applyEffect(myPlayer);
            myInventory.remove(item);
            System.out.println("Used Mystery Potion. Player can see farther for some time.");
            myPCS.firePropertyChange(INVENTORY_CHANGED_PROPERTY, null, myInventory);
        } else if (itemType.equals("Bomb")) {
            placeBomb();
        } else {
            System.out.println("Don't know how to use this item outside of combat.");
        }
    }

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

    public int[][] getDungeonGrid() {
        return myDungeonGrid;
    }

    public String getSelectedCharacterName() {
        if (mySelectedPlayerCharacter != null) {
            return mySelectedPlayerCharacter.getMyName();
        }
        return null;
    }

    public int getEnemyAnimationFrame(Enemy theEnemy) {
        return myEnemyAnimationFrames.getOrDefault(theEnemy, 0);
    }

    public void setEnemyAnimationFrame(Enemy theEnemy, int theFrame) {
        myEnemyAnimationFrames.put(theEnemy, theFrame);
    }

    public void fireEnemyAnimationFrameChange(Enemy theEnemy, int oldFrame, int newFrame) {
        myPCS.firePropertyChange(ENEMY_ANIMATION_FRAME_PROPERTY, new EnemyAnimationFrameEvent(theEnemy, oldFrame), new EnemyAnimationFrameEvent(theEnemy, newFrame));
    }

    public List<GameObject> getAllObjects() {
        if (myCurrentRoom == null) {
            return Collections.emptyList();
        }

        List<GameObject> allObjectsToDraw = new ArrayList<>();
        allObjectsToDraw.addAll(myCurrentRoom.getFloorObjects());
        allObjectsToDraw.addAll(myCurrentRoom.getObjectsInRoom());
        allObjectsToDraw.addAll(myCurrentRoom.getEnemies());
        allObjectsToDraw.add(myPlayer);
        allObjectsToDraw.addAll(myCurrentRoom.getActiveBombs());

        return Collections.unmodifiableList(allObjectsToDraw);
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

    public record EnemyAnimationFrameEvent(Enemy enemy, int newFrame) {
    }

    public void firePropertyChange(final String thePropertyName, final Object theOldValue, final Object theNewValue) {
        myPCS.firePropertyChange(thePropertyName, theOldValue, theNewValue);
    }
}