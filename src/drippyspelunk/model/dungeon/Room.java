package drippyspelunk.model.dungeon;

import drippyspelunk.model.dungeon.entity.GameObject;
import drippyspelunk.model.dungeon.entity.asset.ActiveBomb;
import drippyspelunk.model.dungeon.entity.asset.Consumable;
import drippyspelunk.model.dungeon.entity.asset.Door;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * A class representing a room.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 2.1
 */
public class Room {
    public static final int TILE_SIZE = 32;
    public static final int GRID_WIDTH = 15;
    public static final int GRID_HEIGHT = 13;

    private final int myRoomID;
    private final String myRoomName;
    private final List<GameObject> myGameObjects;
    private final List<GameObject> myFloorObjects;
    private final List<Door> myDoors;
    private final List<ActiveBomb> myActiveBombs; // NEW: List for active bombs
    private final Random myRandom = new Random();

    public Room(int theRoomID, String theRoomName) {
        myRoomID = theRoomID;
        myRoomName = theRoomName;
        myGameObjects = new ArrayList<>();
        myFloorObjects = new ArrayList<>();
        myDoors = new ArrayList<>();
        myActiveBombs = new ArrayList<>(); // NEW: Initialize the bomb list
    }

    public int getRoomID() {
        return myRoomID;
    }

    public String getRoomName() {
        return myRoomName;
    }
    
    public void addObject(GameObject theObject) {
        myGameObjects.add(theObject);
        if (theObject instanceof ActiveBomb) {
            myActiveBombs.add((ActiveBomb) theObject);
        }
    }
    
    public void addFloorObject(GameObject theFloorObject) {
        myFloorObjects.add(theFloorObject);
    }
    
    public void addDoor(Door theDoor) {
        myGameObjects.add(theDoor);
        myDoors.add(theDoor);
    }
    
    public List<GameObject> getGameObjects() {
        return Collections.unmodifiableList(myGameObjects);
    }

    public List<GameObject> getFloorObjects() {
        return Collections.unmodifiableList(myFloorObjects);
    }

    public List<Door> getDoors() {
        return Collections.unmodifiableList(myDoors);
    }
    
    public List<Enemy> getEnemies() {
        List<Enemy> enemies = new ArrayList<>();
        for (GameObject obj : myGameObjects) {
            if (obj instanceof Enemy) {
                enemies.add((Enemy) obj);
            }
        }
        return Collections.unmodifiableList(enemies);
    }
    
    public List<GameObject> getObjectsInRoom() {
        List<GameObject> objects = new ArrayList<>();
        for (GameObject obj : myGameObjects) {
            if (!(obj instanceof Enemy) && !(obj instanceof Door)) {
                objects.add(obj);
            }
        }
        return Collections.unmodifiableList(objects);
    }
    
    public void removeObject(GameObject theObject) {
        myGameObjects.remove(theObject);
        if (theObject instanceof ActiveBomb) {
            myActiveBombs.remove(theObject);
        }
    }
    
    public void removeObject(Consumable theConsumable) {
        myGameObjects.remove(theConsumable);
    }


    public Point getSpawnPoint() {
        int x, y;
        int attempts = 0;
        do {
            x = Room.TILE_SIZE + myRandom.nextInt(Room.GRID_WIDTH - 2) * Room.TILE_SIZE;
            y = Room.TILE_SIZE + myRandom.nextInt(Room.GRID_HEIGHT - 2) * Room.TILE_SIZE;
            attempts++;
        } while (isPositionOccupied(x, y, TILE_SIZE, TILE_SIZE) && attempts < 100);

        return new Point(x, y);
    }

    private boolean isPositionOccupied(int theX, int theY, int theWidth, int theHeight) {
        Rectangle newObjectBounds = new Rectangle(theX, theY, theWidth, theHeight);
        for (GameObject object : getGameObjects()) {
            if (newObjectBounds.intersects(object.getBounds())) {
                return true;
            }
        }
        return false;
    }

    public void removeObjects(final List<GameObject> theObjects) {
        if (theObjects != null) {
            myGameObjects.removeAll(theObjects);
            myActiveBombs.removeAll(theObjects);
        }
    }

    // NEW: Getter for the active bombs list
    public List<ActiveBomb> getActiveBombs() {
        return Collections.unmodifiableList(myActiveBombs);
    }
}