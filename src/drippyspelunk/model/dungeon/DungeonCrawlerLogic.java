package drippyspelunk.model.dungeon;

import drippyspelunk.model.dungeon.entity.*;
import drippyspelunk.model.dungeon.entity.asset.Consumable;
import drippyspelunk.model.dungeon.entity.asset.Door;
import drippyspelunk.model.dungeon.entity.asset.Trap;
import drippyspelunk.model.dungeon.entity.asset.Wall;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;
import drippyspelunk.model.dungeon.factory.GameObjectFactory;
import drippyspelunk.model.dungeon.combat.CombatManager;
import drippyspelunk.model.dungeon.spawning.EnemySpawner;
import drippyspelunk.view.combat.CombatAttackDialog;
import drippyspelunk.view.combat.CombatAttackDialog.AttackType;
import drippyspelunk.view.combat.CombatInventoryDialog;
import drippyspelunk.model.database.Character;
import drippyspelunk.model.database.DatabaseManager;

import javax.swing.*;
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
 * Logic for the Dungeon Crawler with integrated combat system and database character selection.
 *
 * @author Devin Arroyo
 * @author Mark Malyshev
 * @author David Norman
 * @version 1.13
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

    // Combat positioning constants - positioned under health bars
    private static final int COMBAT_PLAYER_X = 130;  // centered under player health bar
    private static final int COMBAT_PLAYER_Y = 200;   // moved down to be under health bar
    private static final int COMBAT_ENEMY_X = 310;   // moved further right to be under enemy health bar
    private static final int COMBAT_ENEMY_Y = 160;    // moved down to be visible under health bar

    private boolean myInCombat = false;
    private boolean myPlayerIsCurrentlyMoving = false;
    private Enemy myCurrentCombatEnemy = null;
    private Point myPlayerPreCombatPosition = null;
    private Point myEnemyPreCombatPosition = null;
    private Room myPreCombatRoom = null; // Store the room before combat



    // Combat system fields
    private CombatManager myCombatManager;
    private boolean myIsPlayerTurn = true;
    private boolean myIsBlocking = false;

    // Database integration fields
    private Character mySelectedPlayerCharacter;
    private EnemySpawner myEnemySpawner;
    private DatabaseManager myDatabaseManager;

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
        myCombatManager = new CombatManager();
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
            Grid = DT.generateGridPillars(Grid, starting_pos_x, starting_pos_y, pillar_amount,big_grid_size);
        } while (!(DT.innerSumGrid(Grid) <= small_grid_size_i * small_grid_size_j * room_percent_inner &&
                DT.sumGrid(Grid) <= big_grid_size * big_grid_size * room_percent));

        // starting position relabeled
        Grid[ending_pos_x+(big_grid_size-small_grid_size_i)/2][ending_pos_y+(big_grid_size-small_grid_size_j)/2] = 10;
        // Ending Position
        Grid[starting_pos_x+(big_grid_size-small_grid_size_i)/2][starting_pos_y+(big_grid_size-small_grid_size_j)/2] = 9;
        DT.asciiGrid(Grid);

        // Enhanced room generation with database enemies
        myRooms = generator.createDungeonFromGrid(Grid, traps, potions, bombs);

        // Enhance rooms with database-driven enemies
        enhanceRoomsWithDatabaseEnemies(Grid);

        setCurrentRoom(myRooms.get((starting_pos_x+10)*Grid[1].length + starting_pos_y+10)); //42 is a magic number, since we are starting at point 2,2

        // Create player with selected character
        createPlayerWithSelectedCharacter();

        myTickCounter = 0;
        this.myInventory = new Inventory<>();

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

    // need to rework this logic to make it "distance to Pillar"
    /**
     * Enhances a specific room with database enemies based on room ID (difficulty)
     */
    private void enhanceSingleRoomWithDatabaseEnemies(Room room, int roomId, int[][] Grid) {
        // Calculate room difficulty based on room ID and position
        //int gridI = (roomId)/ Grid[1].length;
        //int gridJ = roomId - gridI*Grid[1].length;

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
     * Calculates room difficulty based on room ID
     */
//    private int calculateRoomDifficulty(int roomId) {
//        // Starting room (42) is easy, difficulty increases with distance
//        int startingRoom = 42;
//        int distance = Math.abs(roomId - startingRoom);
//
//        // Convert distance to difficulty level (1-10)
//        int difficulty = Math.min(10, Math.max(1, 1 + (distance / 10)));
//
//        // Add some randomness
//        if (Math.random() < 0.3) {
//            difficulty += (Math.random() < 0.5) ? -1 : 1;
//            difficulty = Math.max(1, Math.min(10, difficulty));
//        }
//
//        return difficulty;
//    }

    /**
     * Adds a themed encounter to a room
     */
    private void addThemedEncounter(Room room, int difficulty) {
        if (myEnemySpawner == null) return;

        // Choose a random enemy class for themed encounter
        String[] availableClasses = myEnemySpawner.getAvailableEnemyClasses().toArray(new String[0]);
        if (availableClasses.length == 0) return;

        String theme = availableClasses[(int)(Math.random() * availableClasses.length)];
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
        if (!myInCombat) {
            myPlayer.update();
        }

        // Only update enemies if NOT in combat at all
        if (myCurrentRoom.getEnemies() != null && !myInCombat) {
            // Iterate through each enemy in the list
            for (Enemy enemy : myCurrentRoom.getEnemies()) {
                // Only update living enemies when not in any combat
                if (enemy.isAlive()) {
                    enemy.update2(myPlayer.getX(), myPlayer.getY());
                }
            }
        }

        if (!myInCombat) {
            handlePlayerCollision();
            checkDoorTransition();
        }

        boolean playerActuallyMoved = (myPlayer.getX() != oldPlayerX || myPlayer.getY() != oldPlayerY);

        if (playerActuallyMoved && !myPlayerIsCurrentlyMoving && !myInCombat) {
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
                if (playerBounds.intersects(obj.getBounds()) && !myInCombat && enemy.isAlive()) {
                    startCombat(enemy);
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
            }
        }
    }

    private void startCombat(Enemy theEnemy) {
        myInCombat = true;
        myCurrentCombatEnemy = theEnemy;
        myIsBlocking = false;
        myCombatManager.resetCombat(); // Reset block counter

        // Determine who goes first based on attack speed
        myIsPlayerTurn = determineFirstTurn(myPlayer, theEnemy);

        myPlayer.setMovingDown(false);
        myPlayer.setMovingUp(false);
        myPlayer.setMovingLeft(false);
        myPlayer.setMovingRight(false);

        // Store original positions and current room
        myPlayerPreCombatPosition = new Point(myPlayer.getX(), myPlayer.getY());
        myEnemyPreCombatPosition = new Point(theEnemy.getX(), theEnemy.getY());
        myPreCombatRoom = myCurrentRoom; // Store the current room

        // Move to combat positions
        myPlayer.setX(COMBAT_PLAYER_X);
        myPlayer.setY(COMBAT_PLAYER_Y);
        theEnemy.setX(COMBAT_ENEMY_X);
        theEnemy.setY(COMBAT_ENEMY_Y);

        // Enhanced combat start message with turn order info
        String combatStartMsg = "Combat started with " + theEnemy.getName();
        if (theEnemy.getLevel() > 1) {
            combatStartMsg += " (Level " + theEnemy.getLevel() + " " + theEnemy.getCharacterClass() + ")";
        }

        // Add turn order information
        String turnOrderMsg;
        if (myIsPlayerTurn) {
            turnOrderMsg = "You attack first! (Your speed: " + myPlayer.getAttackSpeed() +
                    " vs " + theEnemy.getName() + "'s speed: " + theEnemy.getAttackSpeed() + ")";
        } else {
            turnOrderMsg = theEnemy.getName() + " attacks first! (Their speed: " + theEnemy.getAttackSpeed() +
                    " vs your speed: " + myPlayer.getAttackSpeed() + ")";
        }

        combatStartMsg += "! " + turnOrderMsg;
        System.out.println(combatStartMsg);

        // Fire property change to notify UI
        myPCS.firePropertyChange(COMBAT_STATE_CHANGED_PROPERTY, false, true);
        myPCS.firePropertyChange(COMBAT_ENEMY_PROPERTY, null, theEnemy);
        myPCS.firePropertyChange("combatMessage", null, combatStartMsg);

        // If enemy goes first, start enemy turn after a brief delay
        if (!myIsPlayerTurn) {
            performEnemyTurn();
        }
    }

    public void endCombat() {
        if (!myInCombat) return;

        // If enemy was defeated, award experience
        if (myCurrentCombatEnemy != null && !myCurrentCombatEnemy.isAlive()) {
            awardExperienceForVictory(myCurrentCombatEnemy);
        }

        myInCombat = false;

        // Restore original positions
        if (myPlayerPreCombatPosition != null) {
            myPlayer.setX(myPlayerPreCombatPosition.x);
            myPlayer.setY(myPlayerPreCombatPosition.y);
        }

        if (myEnemyPreCombatPosition != null && myCurrentCombatEnemy != null && myCurrentCombatEnemy.isAlive()) {
            myCurrentCombatEnemy.setX(myEnemyPreCombatPosition.x);
            myCurrentCombatEnemy.setY(myEnemyPreCombatPosition.y);
        }

        // Restore the original room if it was stored
        if (myPreCombatRoom != null) {
            setCurrentRoom(myPreCombatRoom);
        }

        System.out.println("Combat ended");

        // Clear combat references
        myCurrentCombatEnemy = null;
        myPlayerPreCombatPosition = null;
        myEnemyPreCombatPosition = null;
        myPreCombatRoom = null;

        // Fire property change to notify UI
        myPCS.firePropertyChange(COMBAT_STATE_CHANGED_PROPERTY, true, false);
        myPCS.firePropertyChange(COMBAT_ENEMY_PROPERTY, null, null);
    }

    /**
     * Determines who attacks first based on attack speed
     *
     * @param thePlayer The player character
     * @param theEnemy  The enemy character
     * @return true if player goes first, false if enemy goes first
     */
    private boolean determineFirstTurn(Player thePlayer, Enemy theEnemy) {
        int playerSpeed = thePlayer.getAttackSpeed();
        int enemySpeed = theEnemy.getAttackSpeed();

        if (playerSpeed > enemySpeed) {
            System.out.println("Player is faster! (Speed: " + playerSpeed + " vs " + enemySpeed + ")");
            return true;
        } else if (enemySpeed > playerSpeed) {
            System.out.println("Enemy is faster! (Speed: " + enemySpeed + " vs " + playerSpeed + ")");
            return false;
        } else {
            // Equal speed - random determination with slight player advantage
            boolean playerFirst = Math.random() < 0.6; // 60% chance for player on ties
            System.out.println("Equal speed! " + (playerFirst ? "Player" : "Enemy") + " wins initiative.");
            return playerFirst;
        }
    }
    private void awardExperienceForVictory(Enemy defeatedEnemy) {
        if (myCombatManager == null) return;

        int xpGained = myCombatManager.calculateExperienceGain(defeatedEnemy);
        int oldLevel = myPlayer.getLevel();

        myPlayer.addExperience(xpGained);

        String victoryMsg = "Victory! Gained " + xpGained + " XP.";

        // Check for level up
        if (myPlayer.getLevel() > oldLevel) {
            victoryMsg += " LEVEL UP! Now level " + myPlayer.getLevel() + "!";
            myPCS.firePropertyChange(PLAYER_LEVEL_UP_PROPERTY, oldLevel, myPlayer.getLevel());
        }

        myPCS.firePropertyChange("combatMessage", null, victoryMsg);
        System.out.println(victoryMsg);
    }

    public void performAttack() {
        if (!myInCombat || myCurrentCombatEnemy == null || !myIsPlayerTurn) {
            if (!myIsPlayerTurn) {
                System.out.println("It's not your turn! Wait for " + myCurrentCombatEnemy.getName() + " to finish their attack.");
                myPCS.firePropertyChange("combatMessage", null, "Wait for your turn!");
            }
            return;
        }

        // Show attack selection dialog
        SwingUtilities.invokeLater(() -> {
            JFrame topFrame = findTopFrame();
            if (topFrame == null) return;

            CombatAttackDialog dialog = new CombatAttackDialog(topFrame, 1); // Using scale 1
            AttackType selectedAttack = dialog.showAndGetAttack();

            if (selectedAttack != null) {
                // Perform the attack
                CombatManager.CombatResult result = myCombatManager.performPlayerAttack(selectedAttack, myCurrentCombatEnemy);
                System.out.println(result.message);

                // Fire property change to update UI
                myPCS.firePropertyChange("combatMessage", null, result.message);

                // Check if enemy is defeated
                if (!myCurrentCombatEnemy.isAlive()) {
                    endCombat(); // This will award XP and handle victory
                } else {
                    // Enemy's turn
                    myIsPlayerTurn = false;
                    performEnemyTurn();
                }
            }
        });
    }

    private void performEnemyTurn() {
        if (!myInCombat || myCurrentCombatEnemy == null || myIsPlayerTurn) return;

        // Determine delay based on enemy attack speed (faster enemies act quicker)
        int baseDelay = 1500; // Base 1.5 seconds
        int enemySpeed = myCurrentCombatEnemy.getAttackSpeed();
        int adjustedDelay = Math.max(500, baseDelay - (enemySpeed * 100)); // Faster enemies = shorter delay

        // Delay enemy attack for better game feel
        new Thread(() -> {
            try {
                Thread.sleep(adjustedDelay);

                SwingUtilities.invokeLater(() -> {
                    CombatManager.CombatResult result;

                    if (myIsBlocking) {
                        boolean blocked = myCombatManager.attemptBlock();
                        if (blocked) {
                            result = myCombatManager.performBlockedEnemyAttack(myCurrentCombatEnemy, myPlayer);
                        } else {
                            result = myCombatManager.performEnemyAttack(myCurrentCombatEnemy, myPlayer);
                            result = new CombatManager.CombatResult(result.hit, result.damage,
                                    "Block failed! " + result.message);
                        }
                        myIsBlocking = false;
                    } else {
                        result = myCombatManager.performEnemyAttack(myCurrentCombatEnemy, myPlayer);
                    }

                    System.out.println(result.message);
                    myPCS.firePropertyChange("combatMessage", null, result.message);

                    // Check if player is defeated
                    if (!myPlayer.isAlive()) {
                        System.out.println("Defeat! You have been slain by " + myCurrentCombatEnemy.getName());
                        myPCS.firePropertyChange("combatMessage", null, "Defeat! You have been slain by " + myCurrentCombatEnemy.getName());
                        // Handle game over
                        endCombat();
                        myPCS.firePropertyChange(GAME_OVER_PROPERTY, null, null);
                    } else {
                        // Player's turn now
                        myIsPlayerTurn = true;
                        myPCS.firePropertyChange("combatMessage", null, "Your turn! Choose your action.");
                    }
                });
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    public void openInventory() {
        if (!myInCombat || !myIsPlayerTurn) {
            if (myInCombat && !myIsPlayerTurn) {
                System.out.println("It's not your turn! Wait for " + myCurrentCombatEnemy.getName() + " to finish their attack.");
                myPCS.firePropertyChange("combatMessage", null, "Wait for your turn!");
            }
            return;
        }

        SwingUtilities.invokeLater(() -> {
            JFrame topFrame = findTopFrame();
            if (topFrame == null) return;

            CombatInventoryDialog dialog = new CombatInventoryDialog(topFrame, myInventory, 1); // Using scale 1
            Consumable selectedItem = dialog.showAndGetSelectedItem();

            if (selectedItem != null) {
                // Use the item
                String itemType = selectedItem.getClass().getSimpleName();

                if (itemType.equals("HealthPotion") || itemType.equals("Potion")) {
                    CombatManager.CombatResult result = myCombatManager.useHealthPotion(myPlayer);
                    System.out.println(result.message);
                    myPCS.firePropertyChange("combatMessage", null, result.message);

                    // Remove item from inventory
                    myInventory.remove(selectedItem);
                    myCurrentRoom.removeObject(selectedItem);
                    // Fire inventory changed event
                    myPCS.firePropertyChange("inventoryChanged", null, myInventory);

                    // Enemy's turn
                    myIsPlayerTurn = false;
                    performEnemyTurn();
                } else if (itemType.equals("Bomb")) {
                    // Bomb deals fixed damage to enemy
                    int bombDamage = 50;
                    myCurrentCombatEnemy.takeDamage(bombDamage);
                    String message = "Bomb explodes for " + bombDamage + " damage!";

                    if (!myCurrentCombatEnemy.isAlive()) {
                        message += " " + myCurrentCombatEnemy.getName() + " is defeated!";
                    }

                    System.out.println(message);
                    myPCS.firePropertyChange("combatMessage", null, message);

                    // Remove item from inventory
                    myInventory.remove(selectedItem);
                    myCurrentRoom.removeObject(selectedItem);

                    if (!myCurrentCombatEnemy.isAlive()) {
                        endCombat(); // This will award XP
                    } else {
                        // Enemy's turn
                        myIsPlayerTurn = false;
                        performEnemyTurn();
                    }
                }
            }
        });
    }

    public void performBlock() {
        if ((!myInCombat || !myIsPlayerTurn) && (myCurrentCombatEnemy != null)) {
            if (!myIsPlayerTurn) {
                System.out.println("It's not your turn! Wait for " + myCurrentCombatEnemy.getName() + " to finish their attack.");
                myPCS.firePropertyChange("combatMessage", null, "Wait for your turn!");
            }
            return;
        }

        myIsBlocking = true;
        System.out.println("Preparing to block... (Current block chance: " + myCombatManager.getCurrentBlockChance() + "%)");
        myPCS.firePropertyChange("combatMessage", null,
                "Blocking stance! (Block chance: " + myCombatManager.getCurrentBlockChance() + "%)");

        // Enemy's turn
        myIsPlayerTurn = false;
        performEnemyTurn();
    }

    public void runFromCombat() {
        if (!myInCombat || myCurrentCombatEnemy == null) return;

        // Use the combat manager to determine if escape is successful
        boolean canEscape = myCombatManager.canRunFromCombat(myCurrentCombatEnemy);

        if (canEscape) {
            System.out.println("Successfully fled from combat!");
            myPCS.firePropertyChange("combatMessage", null, "You successfully flee from combat!");

            // Mark the enemy as "fled from" so it won't chase or initiate combat
            if (myCurrentCombatEnemy != null) {
                // Set the enemy's health to 0 to effectively "remove" it
                myCurrentCombatEnemy.setHealth(0);

                // Move the enemy far off-screen so it won't interfere
                myCurrentCombatEnemy.setX(-1000);
                myCurrentCombatEnemy.setY(-1000);

                System.out.println("Enemy " + myCurrentCombatEnemy.getName() + " has been disabled");
            }

            endCombat();
        } else {
            System.out.println("Failed to escape! " + myCurrentCombatEnemy.getName() + " blocks your path!");
            myPCS.firePropertyChange("combatMessage", null,
                    "Failed to escape! " + myCurrentCombatEnemy.getName() + " blocks your path!");

            // Failed escape counts as a turn, enemy attacks
            myIsPlayerTurn = false;
            performEnemyTurn();
        }
    }

    private JFrame findTopFrame() {
        // Find the top-level JFrame
        for (java.awt.Window window : java.awt.Window.getWindows()) {
            if (window instanceof JFrame && window.isVisible()) {
                return (JFrame) window;
            }
        }
        return null;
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
        if (myPlayer != null && !myInCombat) {
            myPlayer.setMovingLeft(pressed);
        }
    }

    public void playerMoveRight(boolean pressed) {
        if (myPlayer != null && !myInCombat) {
            myPlayer.setMovingRight(pressed);
        }
    }

    public void playerMoveUp(boolean pressed) {
        if (myPlayer != null && !myInCombat) {
            myPlayer.setMovingUp(pressed);
        }
    }

    public void playerMoveDown(boolean pressed) {
        if (myPlayer != null && !myInCombat) {
            myPlayer.setMovingDown(pressed);
        }
    }

    // Enhanced getters for combat state
    public boolean isInCombat() {
        return myInCombat;
    }

    public Enemy getCurrentCombatEnemy() {
        return myCurrentCombatEnemy;
    }

    public Player getPlayer() {
        return myPlayer;
    }

    public Inventory<Consumable> getInventory() {
        return myInventory;
    }

    /**
     * Gets the name of the selected player character from the database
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