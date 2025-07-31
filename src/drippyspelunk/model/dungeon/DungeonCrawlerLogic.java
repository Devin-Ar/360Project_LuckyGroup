package drippyspelunk.model.dungeon;

import drippyspelunk.controller.core.StateManager;
import drippyspelunk.model.dungeon.entity.*;
import drippyspelunk.model.dungeon.entity.asset.Door;
import drippyspelunk.model.dungeon.entity.asset.Trap;
import drippyspelunk.model.dungeon.entity.asset.Wall;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;
import drippyspelunk.model.dungeon.factory.GameObjectFactory;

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
 * Logic for the Dungeon Crawler.
 *
 * @author Devin Arroyo
 * @author Mark Malyshev
 * @author David Norman
 * @version 1.7
 */
public class DungeonCrawlerLogic {

    public static final String PLAYER_POSITION_PROPERTY = "playerPosition";
    public static final String CURRENT_ROOM_PROPERTY = "myCurrentRoom";
    public static final String GAME_TICK_PROPERTY = "gameTick";
    public static final String PLAYER_MOVED_PROPERTY = "playerMoved";
    public static final String PLAYER_STOPPED_PROPERTY = "playerStopped";
    public static final int LOGICAL_GAME_WIDTH = 480;
    public static final int LOGICAL_GAME_HEIGHT = 360;

    private boolean myInCombat = false;
    private boolean myPlayerIsCurrentlyMoving = false;

    private final PropertyChangeSupport myPCS;

    private Player myPlayer;

    private Map<Integer, Room> myRooms;
    private Room myCurrentRoom;
    private long myTickCounter;

    public DungeonCrawlerLogic() {
        myPCS = new PropertyChangeSupport(this);
        myRooms = new HashMap<>();
    }

    public void init() {
        DungeonCrawlerRoomConnectionsGenerator generator = new DungeonCrawlerRoomConnectionsGenerator();
        DungeonCrawlerLabyrinthGenerator DT = new DungeonCrawlerLabyrinthGenerator();

        //This information will later be defined by the hardness setting
        int grid_size_i = 20;
        int grid_size_j = 20;

        int starting_pos_x = 2;
        int starting_pos_y = 2;  //must be both even
        int ending_pos_x = 2;
        int ending_pos_y = 18;   //must be both even
        double room_percent = .4;  // between 1 and 0.01
        int traps = 3;
        int potions = 4;
        int bombs = 3;
        int monsters = 7;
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
        DT.populateRooms(traps, potions, bombs, monsters, Grid);
        // starting position relabeled
        Grid[ending_pos_x][ending_pos_y] = 10;
        // Ending Position
        Grid[starting_pos_x][starting_pos_y] = 9;

        DT.asciiGrid(Grid);

        myRooms = generator.createDungeonFromGrid(Grid);

        setCurrentRoom(myRooms.get(42)); //42 is a magic umber, since we are starting at point 2,2

        myPlayer = (Player) GameObjectFactory.createGameObject(
                GameObjectFactory.TYPE_PLAYER,
                myCurrentRoom.getSpawnPoint().x,
                myCurrentRoom.getSpawnPoint().y,
                0,
                0);
        myTickCounter = 0;


    }

    public void update(long theElapsedTime) {
        myTickCounter++;

        int oldPlayerX = myPlayer.getX();
        int oldPlayerY = myPlayer.getY();

        myPlayer.update();

        if(myCurrentRoom.getEnemies() != null){
            // Iterate through each enemy in the list
            for (Enemy enemy : myCurrentRoom.getEnemies()) {
                // Call the update2 method on each individual enemy object
                enemy.update2(myPlayer.getX(), myPlayer.getY());
            }
        }
        handlePlayerCollision();
        checkDoorTransition();

        boolean playerActuallyMoved = (myPlayer.getX() != oldPlayerX || myPlayer.getY() != oldPlayerY);

        if (playerActuallyMoved && !myPlayerIsCurrentlyMoving) {
            myPlayerIsCurrentlyMoving = true;
            myPCS.firePropertyChange(PLAYER_MOVED_PROPERTY, null, null);
        } else if (!playerActuallyMoved && myPlayerIsCurrentlyMoving) {
            myPlayerIsCurrentlyMoving = false;
            myPCS.firePropertyChange(PLAYER_STOPPED_PROPERTY, null, null);
        }

        myPCS.firePropertyChange(PLAYER_POSITION_PROPERTY, null, myPlayer.getBounds());
        myPCS.firePropertyChange(GAME_TICK_PROPERTY, null, myTickCounter);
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
                if (playerBounds.intersects(obj.getBounds()) && !myInCombat) {
                    myInCombat = true;
                    System.out.println("Touched Mr. " + ((Enemy) obj).getName());
                    SwingUtilities.invokeLater(() ->
                            StateManager.getInstance().goToCombatScreen()
                    );
                    return;
                }
            } else if (obj instanceof Trap) {
                if (playerBounds.intersects(obj.getBounds())) {
                    // Lower Health? Lower Visibility? Trap the Player for some amount of time? Lower their Speed?
                    // All of these but randomized together?
                    obj.update();
                    System.out.println("Touched a Trap");
                    // Disarm the trap never to be used again.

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
        if (myPlayer != null) {
            myPlayer.setMovingLeft(pressed);
        }
    }

    public void playerMoveRight(boolean pressed) {
        if (myPlayer != null) {
            myPlayer.setMovingRight(pressed);
        }
    }

    public void playerMoveUp(boolean pressed) {
        if (myPlayer != null) {
            myPlayer.setMovingUp(pressed);
        }
    }

    public void playerMoveDown(boolean pressed) {
        if (myPlayer != null) {
            myPlayer.setMovingDown(pressed);
        }
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        myPCS.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        myPCS.removePropertyChangeListener(listener);
    }
}