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
import drippyspelunk.view.combat.CombatAttackDialog;
import drippyspelunk.view.combat.CombatAttackDialog.AttackType;
import drippyspelunk.view.combat.CombatInventoryDialog;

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
 * Logic for the Dungeon Crawler with integrated combat system.
 *
 * @author Devin Arroyo
 * @author Mark Malyshev
 * @author David Norman
 * @version 1.12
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
    public static final int LOGICAL_GAME_WIDTH = 480;
    public static final int LOGICAL_GAME_HEIGHT = 360;

    // Combat positioning constants - positioned under health bars
    private static final int COMBAT_PLAYER_X = 130;  // centered under player health bar
    private static final int COMBAT_PLAYER_Y = 200;   // moved down to be under health bar
    private static final int COMBAT_ENEMY_X = 310;   // moved further right to be under Impostor health bar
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

    private final PropertyChangeSupport myPCS;

    private Player myPlayer;

    private Inventory<Consumable> myInventory;  // Can hold any Consumable

    private Map<Integer, Room> myRooms;
    private Room myCurrentRoom;
    private long myTickCounter;

    public DungeonCrawlerLogic() {
        myPCS = new PropertyChangeSupport(this);
        myRooms = new HashMap<>();
        myCombatManager = new CombatManager();
    }

    public void init() {
        DungeonCrawlerRoomConnectionsGenerator generator = new DungeonCrawlerRoomConnectionsGenerator();
        DungeonCrawlerLabyrinthGenerator DT = new DungeonCrawlerLabyrinthGenerator();

        //This information will later be defined by the Difficulty setting
        int grid_size_i = 20;
        int grid_size_j = 20;

        int starting_pos_x = 2;
        int starting_pos_y = 2;  //must be both even
        int ending_pos_x = 2;
        int ending_pos_y = 18;   //must be both even
        double room_percent = .4;  // between 1 and 0.01
        int traps = 30;
        int potions = 30;
        int bombs = 30;
        int monsters = 30;
        int pillar_amount = 4;
        int[][] Grid = new int[grid_size_i][grid_size_j];
        // Starting position
        Grid[ending_pos_x][ending_pos_y] = -2;

        // Map generated
        do { //Generates maps until a relatively empty one appears
            Grid = new int[grid_size_i][grid_size_j];
            Grid[ending_pos_x][ending_pos_y] = -2;
            Grid = DT.generateGridPillars(Grid, starting_pos_x, starting_pos_y, pillar_amount);
            //DT.printGrid(Grid);
            //System.out.println(DT.sumGrid(Grid));
        } while (!(DT.sumGrid(Grid) <= grid_size_i * grid_size_j * room_percent));


        //DT.populateRooms(traps, potions, bombs, monsters, Grid);
        // starting position relabeled
        Grid[ending_pos_x][ending_pos_y] = 10;
        // Ending Position
        Grid[starting_pos_x][starting_pos_y] = 9;

        DT.asciiGrid(Grid);

        myRooms = generator.createDungeonFromGrid(Grid, traps, potions, bombs, monsters );

        setCurrentRoom(myRooms.get(42)); //42 is a magic number, since we are starting at point 2,2

        myPlayer = (Player) GameObjectFactory.createGameObject(
                GameObjectFactory.TYPE_PLAYER,
                myCurrentRoom.getSpawnPoint().x,
                myCurrentRoom.getSpawnPoint().y,
                0,
                0);
        myTickCounter = 0;
        this.myInventory = new Inventory<>();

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
                    //potentially randomized later?
                    //obj.update();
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
        myIsPlayerTurn = true;
        myIsBlocking = false;
        myCombatManager.resetCombat(); // Reset block counter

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

        System.out.println("Starting combat with " + theEnemy.getName());

        // Fire property change to notify UI
        myPCS.firePropertyChange(COMBAT_STATE_CHANGED_PROPERTY, false, true);
        myPCS.firePropertyChange(COMBAT_ENEMY_PROPERTY, null, theEnemy);
        myPCS.firePropertyChange("combatMessage", null, "Combat started with " + theEnemy.getName() + "!");
    }

    public void endCombat() {
        if (!myInCombat) return;

        myInCombat = false;

        // Restore original positions
        if (myPlayerPreCombatPosition != null) {
            myPlayer.setX(myPlayerPreCombatPosition.x);
            myPlayer.setY(myPlayerPreCombatPosition.y);
        }

        if (myEnemyPreCombatPosition != null && myCurrentCombatEnemy != null) {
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

    public void performAttack() {
        if (!myInCombat || myCurrentCombatEnemy == null || !myIsPlayerTurn) return;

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
                    System.out.println("Victory! " + myCurrentCombatEnemy.getName() + " has been defeated!");
                    myPCS.firePropertyChange("combatMessage", null, "Victory! " + myCurrentCombatEnemy.getName() + " has been defeated!");
                    endCombat();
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

        // Delay enemy attack for better game feel
        new Thread(() -> {
            try {
                Thread.sleep(1000); // 1 second delay

                SwingUtilities.invokeLater(() -> {
                    CombatManager.CombatResult result;

                    if (myIsBlocking) {
                        boolean blocked = myCombatManager.attemptBlock();
                        if (blocked) {
                            result = new CombatManager.CombatResult(false, 0,
                                    "Blocked the attack! (Block chance now: " + myCombatManager.getCurrentBlockChance() + "%)");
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
                        myPCS.firePropertyChange(GAME_OVER_PROPERTY, null, null);
                        endCombat();
                    } else {
                        // Player's turn again
                        myIsPlayerTurn = true;
                    }
                });
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    public void openInventory() {
        if (!myInCombat || !myIsPlayerTurn) return;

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
                        endCombat();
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
        if (!myInCombat || myCurrentCombatEnemy == null || !myIsPlayerTurn) return;

        myIsBlocking = true;
        System.out.println("Preparing to block... (Current block chance: " + myCombatManager.getCurrentBlockChance() + "%)");
        myPCS.firePropertyChange("combatMessage", null,
                "Blocking stance! (Block chance: " + myCombatManager.getCurrentBlockChance() + "%)");

        // Enemy's turn
        myIsPlayerTurn = false;
        performEnemyTurn();
    }

    public void runFromCombat() {
        if (!myInCombat) return;

        System.out.println("Running from combat");
        myPCS.firePropertyChange("combatMessage", null, "You flee from combat!");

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
        // When rooms are more fleshed-out, it may be necessary to have different spawn locations.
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

    // Getters for combat state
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